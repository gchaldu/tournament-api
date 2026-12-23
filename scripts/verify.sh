#!/usr/bin/env bash
# Verifica el entorno, el harness y el codigo, en ese orden.
cd "$(dirname "$0")/.." || exit 1

echo "1/3 Entorno"
if ! docker info >/dev/null 2>&1; then
  echo "[ERROR] Docker no esta corriendo. Abrilo y volve a ejecutar el script."
  exit 1
fi
echo "[OK] Docker esta corriendo"

echo "2/3 Harness"
required_files=(
  "AGENTS.md"
  "opencode.json"
  "docs/constitution.md"
  ".opencode/commands/spec.md"
  ".opencode/commands/design.md"
  ".opencode/commands/tasks.md"
  ".opencode/commands/apply.md"
  ".opencode/commands/verify.md"
  "sdd/templates/spec.md"
  "sdd/templates/design.md"
  "sdd/templates/tasks.md"
  "sdd/templates/progress.md"
  "sdd/templates/verification.md"
  "config/pmd/ruleset.xml"
)
for required_file in "${required_files[@]}"; do
  if [[ ! -f "$required_file" ]]; then
    echo "[ERROR] Falta $required_file"
    exit 1
  fi
done
for skill_directory in .agents/skills/*; do
  if [[ -d "$skill_directory" && ! -f "$skill_directory/SKILL.md" ]]; then
    echo "[ERROR] Falta $skill_directory/SKILL.md"
    exit 1
  fi
done
echo "[OK] El harness esta completo"

echo "3/3 Codigo"
./mvnw verify
exit $?
