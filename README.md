# ProyectoIntermodular
Proyecto intermodular, app de gestión de turnos de la comisaria de Almazora, realizado por Carlos Rosado, Juan Andres Miranda e Ivan Ribés

## Arrancar el back en tu equipo

1. Abre el proyecto como devcontainer, desde `.devcontainer/devcontainer.json`. La base se carga sola, con usuarios de prueba.
2. Ejecuta `GestionplaApplication`. No hay que configurar nada.

Cada vez que se enciende `pi-postgres`, carga lo que falte de `database/` sin borrar nada. En su registro sale `Base lista`. Las cuentas de prueba están en la cabecera de `database/desarrollo/04-datos-ficticios.sql`.

**Empezar de cero** (borra todos los datos de tu base local): `docker compose -f .devcontainer/docker-compose.yml down -v`, y vuelve a abrir el devcontainer.
