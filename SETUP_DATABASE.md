# Database setup — Aesthetic Kookie Crochet

The Java application is configured for this database:

- Database: `AestheticKookieCrochet`
- Host: `localhost`
- Port: `3306`
- User: `root`

## If the database already exists

1. Open MySQL Workbench.
2. Select/open `AestheticKookieCrochet`.
3. Run `DATABASE_MIGRATION.sql`.
4. Run:

```sql
USE AestheticKookieCrochet;
SHOW TABLES;
```

The application will also run `DatabaseInitializer` on first database access. It creates missing tables and upgrades the older `users`/`password_resets` layout used by previous versions of this project.

## If starting from an empty database

Run `database.sql` from this project. It creates all required tables:

- users
- password_resets
- orders
- order_items
- shipments
- tracking_events

## Test from the browser

Start Tomcat and open:

`http://localhost:8080/AestheticKookieCrochet/testConnection.jsp`

A successful page says `Database connected successfully` and displays the MySQL catalog.

## Eclipse checklist

- Java 21
- Apache Tomcat 11
- MySQL Connector/J in `WEB-INF/lib`
- Project source folder deployed to `WEB-INF/classes`
- MySQL Connector deployed to `WEB-INF/lib`

## Email

Configure `SMTP_USERNAME` and `SMTP_PASSWORD` in the Tomcat server Environment settings in Eclipse. Use a Google App Password, not your normal Gmail password. The same configuration is used for password reset and order/shipment emails. See `EMAIL_SETUP_AND_TEST.md`.

Do not commit a real password or App Password to a public repository.
