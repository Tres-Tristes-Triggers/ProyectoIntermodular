# ProyectoIntermodular
Proyecto intermodular, app de gestión de turnos de la comisaria de Almazora, realizado por Carlos Rosado, Juan Andres Miranda e Ivan Ribés

## Arrancar el back en tu equipo

1. Abre Docker Desktop y, en la carpeta del repositorio, prepara la base. Solo hace falta la primera vez y cuando cambie algo en `database/`:

   ```
   docker compose -f .devcontainer/docker-compose.yml up preparar-base
   ```

   Termina con `Base lista`. Si se abre el proyecto como devcontainer, se hace solo.
2. Ejecuta `GestionplaApplication`. No hay que configurar nada.

Los demás días basta con encender el contenedor `pi-postgres`. Si el puerto 8080 está ocupado, añade la variable de entorno `SERVER_PORT=8081` en la configuración de ejecución.

**Empezar de cero** (borra todos los datos de tu base local): `docker compose -f .devcontainer/docker-compose.yml down -v` y repite el paso 1.
