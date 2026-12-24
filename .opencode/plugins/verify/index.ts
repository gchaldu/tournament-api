// @ts-nocheck
// Ejecuta el script de verificación cuando el agente termina un turno en el que cambió archivos.
import { spawn } from "node:child_process"
import { Plugin } from "@opencode/plugin"

const FILE_TOOLS = new Set(["edit", "write", "patch"])
const MAX_ATTEMPTS = 3

function runVerification(directory: string): Promise<{ success: boolean; output: string }> {
  const windows = process.platform === "win32"
  const command = windows ? "powershell" : "./scripts/verify.sh"
  const args = windows ? ["-ExecutionPolicy", "Bypass", "-File", "scripts\\verify.ps1"] : []

  return new Promise((resolve) => {
    const child = spawn(command, args, { cwd: directory })
    let output = ""

    child.stdout.on("data", (chunk) => {
      output += chunk.toString()
    })
    child.stderr.on("data", (chunk) => {
      output += chunk.toString()
    })
    child.once("error", (error) => {
      output += error.message
      resolve({ success: false, output })
    })
    child.once("close", (code) => {
      resolve({ success: code === 0, output })
    })
  })
}

export default Plugin.define({
  id: "verify",
  async setup(ctx) {
    const changedSessions = new Set<string>()
    const attempts = new Map<string, number>()
    const controller = new AbortController()
    const { signal } = controller

    await ctx.tool.hook("execute.after", (event) => {
      if (event.agent !== "build") return
      const { path } = event.input as { path?: string }
      if (path?.endsWith(".md")) return
      if (event.status === "completed" && FILE_TOOLS.has(event.tool)) {
        changedSessions.add(event.sessionID)
      }
    })

    void (async () => {
      for await (const event of ctx.event.subscribe({ signal })) {
        if (event.type !== "session.execution.succeeded") continue

        const sessionID = event.data.sessionID
        if (!changedSessions.has(sessionID)) continue
        changedSessions.delete(sessionID)

        const { success, output } = await runVerification(ctx.location.directory)
        if (success) {
          attempts.set(sessionID, 0)
          continue
        }

        const attempt = (attempts.get(sessionID) ?? 0) + 1
        attempts.set(sessionID, attempt)
        if (attempt > MAX_ATTEMPTS) continue

        const recentOutput = output.trimEnd().split(/\r?\n/).slice(-60).join("\n")
        await ctx.session.prompt({
          sessionID,
          text: `La verificación falló (intento ${attempt} de ${MAX_ATTEMPTS}). Corregí el error y volvé a verificar.\n\n${recentOutput}`,
        })
      }
    })()

    return () => controller.abort()
  },
})
