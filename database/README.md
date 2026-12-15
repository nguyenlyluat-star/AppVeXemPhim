# CineTicket SQLite files

- `cineticket_demo.db`: SQLite database snapshot with the initial sample catalog.
- `cineticket_schema_and_seed.sql`: schema and seed data export.

The Android app creates its own private runtime database on first launch using `CineTicketDatabase.kt`. The bundled `.db` file is for inspection/import in DB Browser for SQLite; it is not copied automatically into Android's private data folder.
