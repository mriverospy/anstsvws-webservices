# db

- `migration/`: scripts versionados de Flyway.

Nomenclatura: `V<version>__<descripcion_en_snake_case>.sql`
Ejemplo: `V3__agrega_columna_ruc_a_persona.sql`

Reglas:
1. Un script ya aplicado NUNCA se modifica; se crea uno nuevo.
2. La version se incrementa de a uno y no se reutiliza.
3. Los scripts deben ser idempotentes en lo posible (`IF NOT EXISTS`).

## Conexion y ejecucion

Al iniciar el backend, Spring Boot ejecuta Flyway contra el mismo datasource de
la aplicacion. `DB_URL`, `DB_USER` y `DB_PASS` permiten configurar esa conexion.
Sin esas variables, la base del perfil `dev` es `siat-ws` y la del perfil base
es `antsv`; compruebe el perfil activo y la URL antes de arrancar.

### Flyway por Maven o CLI

El plugin Maven carga `src/main/resources/flyway.conf`. Ese archivo contiene la
conexion predeterminada del perfil `dev` (base `siat-ws`). Spring Boot no lee
`flyway.conf`: usa `application.properties`, el perfil activo y sus variables de
entorno. Si el backend usa `DB_URL`, `DB_USER` o `DB_PASS`, compruebe que la
conexion de `flyway.conf` corresponda a la misma base y usuario antes de migrar.

Desde `antsv-webservices`:

```bash
mvn flyway:info
# Despues de verificar la base y las migraciones pendientes:
mvn flyway:migrate
```

El CLI independiente puede usar el mismo archivo:

```bash
flyway -configFiles=src/main/resources/flyway.conf info
flyway -configFiles=src/main/resources/flyway.conf migrate
```

No ejecute `repair` ni cambie el historial sin revisar primero el error de Flyway.
