# HotelNova

HotelNova is a desktop hotel management system built with Java (Swing) and PostgreSQL/Supabase. It provides modules for Rooms, Guests, Reservations (check-in/check-out), Users (roles), and CSV exports.

## Overview

- UI: Java Swing (JOptionPane)
- Business layer: `service` (validation, rules, calculations)
- Persistence: `dao` + `dao/impl` (JDBC)
- Configuration: environment variables (recommended) or `config.properties` (local-only)
- Database: `schema.sql` creates tables, enums and indexes

## Prerequisites

- Java: JDK 17
- Maven: 3.8+
- Database: PostgreSQL (local) or Supabase (hosted PostgreSQL)

## Project Structure

```text
hotelnova/
|
|-- pom.xml                         # Maven build (deps/plugins)
|-- schema.sql                      # PostgreSQL schema + seed data (admin)
|-- README.md                       # Project docs
|-- .gitignore                      # Ignores target/, logs, .env, config.properties, etc.
|-- .env.example                    # Environment template (no real secrets)
|-- .env                            # Local environment (do not commit)
|
|-- scripts/
|   |-- run.sh                      # Run tests + app (Linux/macOS) with a clean env
|   `-- run.ps1                     # Run tests + app (Windows PowerShell)
|
|-- pgn/                            # Diagrams and screenshots
|   |-- Class Diagram.png
|   |-- Use Case Diagram.png
|   `-- Captura desde 2026-04-27 11-19-40.png ...
|
|-- exports/                        # CSV exports (generated at runtime)
`-- src/
    |-- main/
    |   |-- java/com/hotelnova/      # Source code
    |   `-- resources/              # Resources (config templates)
    `-- test/
        |-- java/                   # Unit tests
        `-- resources/              # Test resources (Mockito config)
```

## Configuration (Recommended: .env)

This repo includes:

- `.env.example` (template)
- `scripts/run.sh` (Linux/macOS)
- `scripts/run.ps1` (Windows PowerShell)

### Step by step

1. Create your local `.env`:

```bash
cp .env.example .env
```

2. Edit `.env` and set:

- `HOTELNOVA_DB_URL`
- `HOTELNOVA_DB_USER`
- `HOTELNOVA_DB_PASSWORD`

### Supabase note (pooler)

On some networks, `db.<project_ref>.supabase.co` may resolve to IPv6 only. If your network does not have IPv6 connectivity, use Supabase **Connection Pooling (Transaction mode)**:

```properties
HOTELNOVA_DB_URL=jdbc:postgresql://aws-1-<region>.pooler.supabase.com:6543/postgres?sslmode=require
HOTELNOVA_DB_USER=postgres.<project_ref>
HOTELNOVA_DB_PASSWORD=YOUR_PASSWORD_HERE
```

Get the exact values from: Supabase Dashboard -> Project Settings -> Database -> Connection pooling (Transaction mode).

## Database Setup

Supabase:

1. Open Supabase SQL Editor
2. Run `schema.sql`

Local PostgreSQL:

```bash
psql -U postgres -c "CREATE DATABASE hotelnova;"
psql -U postgres -d hotelnova -f schema.sql
```

## Run

### Tests

```bash
mvn test
```

### Start the application

Linux/macOS:

```bash
bash scripts/run.sh
```

Windows PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/run.ps1
```

### Class Diagram

![Class Diagram](pgn/Class%20Diagram.png)

### Use Case Diagram

![Use Case Diagram](pgn/Use%20Case%20Diagram.png)

## Screenshots

These screenshots live under `pgn/`. Filenames contain spaces, so they are encoded with `%20`:

![Login](pgn/Captura%20desde%202026-04-27%2011-19-40.png)

![Main Menu](pgn/Captura%20desde%202026-04-27%2011-20-13.png)

![Reservations](pgn/Captura%20desde%202026-04-27%2011-21-38.png)


## Author / Coder

- Name: Stiven Moscoso
- Clan: Hamilton
- Email: stivencolombia@gmail.com
- ID: 1037390621

