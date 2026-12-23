#!/bin/sh
# Prepara la base de DESARROLLO. Lo lanza pi-postgres cada vez que se enciende (.devcontainer/docker-compose.yml).
# Solo carga lo que falte: se puede ejecutar las veces que haga falta sin perder datos.
set -e
export PGHOST=127.0.0.1 PGUSER="$POSTGRES_USER" PGPASSWORD="$POSTGRES_PASSWORD" PGDATABASE="$POSTGRES_DB"

vacia() { [ "$(psql -Atqc "SELECT NOT EXISTS (SELECT 1 FROM $1)")" = t ]; }
cargar() { echo "Cargando $1"; psql -q -v ON_ERROR_STOP=1 -f "/database/$1"; }

until pg_isready -q; do sleep 1; done

if [ "$(psql -Atqc "SELECT to_regclass('public.usuario') IS NULL")" = t ]; then
    cargar 01-esquema.sql
fi
cargar 02-permisos.sql
if vacia grupo; then
    cargar 03-datos-iniciales.sql
fi
if [ -f /database/desarrollo/04-datos-ficticios.sql ] && vacia usuario; then
    cargar desarrollo/04-datos-ficticios.sql
fi
if [ -f /database/desarrollo/05-fotos.sql ]; then
    cargar desarrollo/05-fotos.sql
fi

echo "ALTER ROLE pl_app PASSWORD :'clave'" | psql -q -v ON_ERROR_STOP=1 -v clave="$PL_APP_CLAVE"
echo "Base lista"
