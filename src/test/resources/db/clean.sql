-- Vacía las tablas de cada feature antes de cada test de escenario.
-- Ejemplo: TRUNCATE TABLE equipment RESTART IDENTITY CASCADE;
TRUNCATE TABLE player, match, team, tournament RESTART IDENTITY CASCADE;
