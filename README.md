# OmniAsset

Kotlin Multiplatform application for computer equipment inventory.

## Desktop

```bash
./gradlew :app:desktopApp:run
```

If the content stays at its initial size when the window expands on Linux,
try running with the window manager hint:

```bash
_JAVA_AWT_WM_NONREPARENTING=1 ./gradlew --no-daemon :app:desktopApp:run
```

The Settings screen saves the theme, accent and catalog view on this device.
The appearance and card layout follow [EchoUI](https://github.com/XharityS/EchoUI)
and [Resonance](https://github.com/XharityS/Resonance).

In the equipment form, Tab and Shift+Tab move between controls, Enter advances
from single-line inputs or activates the focused control, and the arrow keys
choose a menu item. Ctrl+Enter (Command+Enter on macOS) saves from the form.

## Server

The Ktor server uses PostgreSQL through HikariCP. The server is the only component that connects to the database; desktop and Android clients use the HTTP API.

### Database

Create a database named `omniasset`. On an empty database, Flyway applies:

`server/src/main/resources/db/migration/V1__create_inventory_schema.sql`

If the `inventory` schema was created manually from the supplied SQL, Flyway baselines that existing schema at version 1.

### Environment

Set these variables before starting the server:

```bash
export DATABASE_JDBC_URL='jdbc:postgresql://10.1.2.114:5432/omniasset?currentSchema=inventory'
export DATABASE_USERNAME='postgres'
export DATABASE_PASSWORD='change-me'
export JWT_SECRET='replace-with-a-long-random-secret'
```

Optional pool settings:

```bash
export DATABASE_MAX_POOL_SIZE=15
export DATABASE_MIN_IDLE=5
export DATABASE_CONNECTION_TIMEOUT=5000
```

Start the server:

```bash
./gradlew :server:run
```

The health check is available at `GET /health`.

### Local Desktop testing

Use a separate PostgreSQL database with synthetic data. Set the database and JWT
variables above to local test values, then start the server and Desktop client
in separate terminals:

```bash
OMNI_LOCAL_API_PORT=18143 ./gradlew :server:run
OMNI_LOCAL_API_PORT=18143 ./gradlew :app:desktopApp:run
```

With this variable set, the server listens only on loopback and Desktop connects
only to that loopback port. An invalid port fails at startup. The variable does
not configure the Android client.

### Initial administrator

After the migration, create the first administrator in DBeaver. The password is hashed by PostgreSQL `pgcrypto`:

```sql
INSERT INTO inventory.app_users (
    username,
    password_hash,
    full_name,
    role
)
VALUES (
    'admin',
    crypt('replace-with-your-password', gen_salt('bf')),
    'Administrator',
    'admin'
);
```

### Equipment API

After login, send the returned JWT as:

```http
Authorization: Bearer <token>
```

List equipment with pagination and filters:

```http
GET /api/equipment?search=thinkpad&status=assigned&categoryId=1&locationId=2&employeeId=3&limit=50&offset=0
```

The first server stage includes the login endpoint, filtered equipment list, atomic movement and status change operations, Flyway migration, and a bounded report semaphore. Equipment movement and status changes are available only to authenticated users.
