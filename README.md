# HotelNova

HotelNova is a simple hotel management system built with Java (Swing UI) and PostgreSQL. It includes modules for:

- Rooms (Habitaciones)
- Guests (Huespedes)
- Reservations (Reservas) with check-in / check-out flow
- Users (Usuarios) with roles (ADMIN / RECEPCIONISTA)
- CSV exports (rooms and active reservations)

The project uses a classic layered structure (`controller` → `service` → `dao`) and connects to PostgreSQL via JDBC.

## System Overview

- **UI:** Java Swing (`JOptionPane`) menus and forms.
- **Business logic:** Services validate rules (availability, active status, date validation, overlapping reservations, checkout cost with IVA).
- **Persistence:** DAO implementations using JDBC and PostgreSQL native `ENUM` types.
- **Logging:** Java `Logger` to console + file (configured in `config.properties`).
- **Database:** `schema.sql` creates tables, enums, indexes, and a default admin user.

## Prerequisites

- **Java:** JDK 17 (the project is configured to compile with Java 17).
- **Maven:** 3.8+ recommended.
- **Database:** PostgreSQL ( Supabase).
  - The schema uses PostgreSQL native `ENUM` types, so a PostgreSQL-compatible database is required.

## Configuration

The application reads configuration from:

- `src/main/resources/config.properties`

Required properties:

- `db.url` (JDBC URL)
- `db.user`
- `db.password`
- `iva` (e.g., `0.19`)

Optional properties:

- `horaCheckIn` (default `15`)
- `horaCheckOut` (default `12`)
- `export.dir` (default `exports/`)
- `log.file` (default `app.log`)

Example (edit the password before running):

```properties
db.url=jdbc:postgresql://<host>:5432/postgres?sslmode=require
db.user=postgres
db.password=YOUR_PASSWORD_HERE
iva=0.19
export.dir=exports/
log.file=app.log
```

## Step-by-Step Setup (Any Machine)

Follow these steps in order. When done, you will be able to run the Swing desktop app.

### 1) Install prerequisites

1. Install **JDK 17**.
2. Install **Maven**.
3. Install **PostgreSQL** (local) OR have a hosted PostgreSQL database ready (e.g., Supabase).

Verify versions:

```bash
java -version
mvn -version
```

### 2) Get the project

If you already have the project folder, skip this step. Otherwise, download or clone it and open a terminal in the project root (where `pom.xml` is located).

### 3) Create the database and load the schema

This project ships a PostgreSQL schema at:

- `schema.sql`

Pick one of the following options.

#### Option A: Local PostgreSQL (recommended)

1. Start PostgreSQL.
2. Create a database (example: `hotelnova`).

Using `psql`:

```bash
psql -U postgres -c "CREATE DATABASE hotelnova;"
```

3. Load the schema into the database:

```bash
psql -U postgres -d hotelnova -f schema.sql
```

If you are prompted for a password, enter your PostgreSQL password.

#### Option B: Supabase / hosted PostgreSQL

1. Create (or open) your Supabase project.
2. Go to **SQL Editor** and run the contents of `schema.sql`.
3. Collect your connection parameters:
   - Host, Port, Database name
   - Username, Password
   - SSL requirement (often required for hosted DBs)

### 4) Configure the application (`config.properties`)

Open and edit:

- `src/main/resources/config.properties`

Set at least:

- `db.url`
- `db.user`
- `db.password`
- `iva`

#### Example A: Local PostgreSQL

```properties
db.url=jdbc:postgresql://localhost:5432/hotelnova
db.user=postgres
db.password=YOUR_LOCAL_DB_PASSWORD
iva=0.19
export.dir=exports/
log.file=app.log
```

#### Example B: Supabase / hosted PostgreSQL (SSL)

```properties
db.url=jdbc:postgresql://<YOUR_HOST>:5432/postgres?sslmode=require
db.user=postgres
db.password=YOUR_DB_PASSWORD
iva=0.19
export.dir=exports/
log.file=app.log
```

Notes:

- `db.driver` is present in the file, but the code loads the driver automatically. You can keep it as-is.
- `export.dir` is where CSV files are written (created automatically if missing).
- `log.file` is the local log file name.

### 5) Build and run tests

From the project root:

```bash
mvn test
```

You should see tests passing. If Maven fails to download dependencies, ensure you have internet access or a configured Maven proxy.

### 6) Run the application

The entry point is:

- `src/main/java/com/hotelnova/Main.java`

Pick one:

#### Option A: Run from an IDE (easiest)

1. Import the project as a Maven project.
2. Locate `com.hotelnova.Main`.
3. Click **Run**.

#### Option B: Run with Maven

This uses the Maven Exec plugin (Maven may download it the first time):

```bash
mvn -Dexec.mainClass=com.hotelnova.Main exec:java
```

### 7) First login

The schema creates a default admin user:

- Username: `admin`
- Password: `admin123`

After logging in, use the menu to manage rooms, guests, reservations, users, and exports.

## Troubleshooting

- **"No se pudo conectar a la base de datos" at startup**
  - Re-check `db.url`, `db.user`, `db.password` in `src/main/resources/config.properties`.
  - Confirm the database is reachable from your machine (network/Firewall).
  - For hosted DBs, ensure SSL settings are correct (e.g., `sslmode=require`).
- **Schema errors related to ENUM types**
  - Make sure you are running PostgreSQL and executed `schema.sql` fully.
- **Exports not created**
  - Check `export.dir` and file permissions in your working directory.

## Database Setup (Details)

1. Create a PostgreSQL database (or use your hosted instance).
2. Run the schema file:
   - `schema.sql`

This will create:

- PostgreSQL `ENUM` types (`estado_habitacion`, `tipo_habitacion`, `rol_usuario`, `estado_reserva`)
- Tables (`habitaciones`, `huespedes`, `usuarios`, `reservas`)
- Indexes for common queries
- A default admin user:
  - Username: `admin`

## Build and Run

### 1) Run tests

```bash
mvn test
```

### 2) Run the application

This is a Swing desktop application. The entry point is:

- `src/main/java/com/hotelnova/Main.java`

Recommended ways to run:

- From your IDE: run `com.hotelnova.Main`.
- From Maven (downloads the Exec plugin if needed):

```bash
mvn -Dexec.mainClass=com.hotelnova.Main exec:java
```

On startup the app will test the DB connection. If it fails, verify:

- `config.properties` values
- network access (if using Supabase/remote DB)
- that your database is running and reachable

## Class Diagram
![alt text](image.png)

## Use Case Diagram
![alt text](image.png)
