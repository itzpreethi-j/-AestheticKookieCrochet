# Aesthetic Kookie Crochet — Working Java/JSP E-commerce Project

This is a Java 21 + JSP/Servlet + Tomcat 11 e-commerce project for Aesthetic Kookie Crochet.

## Included features

- Animated handmade/crochet homepage
- Live client-side product search
- Product details and collections
- Cart and wishlist
- Registration and login
- Password reset using a one-time expiring token
- Order checkout saved to MySQL
- Order history
- Shipment records saved to MySQL
- Shipment tracking page with timeline
- Tracking link included in the order email
- Order confirmation email
- Responsive UI
- Database auto-initialization for missing tables
- Compatibility with the older `users.password` schema

## Database

The application uses:

`AestheticKookieCrochet`

on `localhost:3306` with the `root` account. Change the password in `DBConnection.java` if your MySQL root password is different.

Run `database.sql` for a fresh database. If you already created the database using an older project version, run `DATABASE_MIGRATION.sql` first. The Java `DatabaseInitializer` also checks for missing tables/columns when the application first connects.

## Test the database

After starting Tomcat:

`http://localhost:8080/AestheticKookieCrochet/testConnection.jsp`

If this page reports an error, the full JDBC stack trace is displayed so the problem can be identified instead of showing only a generic registration error.

## Email setup

Set `SMTP_USERNAME` and `SMTP_PASSWORD` in the Tomcat server Environment settings in Eclipse. Use a Google App Password, not your normal Gmail password. See `EMAIL_SETUP_AND_TEST.md` for the complete steps. The project includes Gmail SMTP delivery using Java 21 APIs and does not require an extra mail library.

## Eclipse

Import as an existing Dynamic Web Project. Use Java 21 and Tomcat 11. The MySQL Connector/J JAR is already under `src/main/webapp/WEB-INF/lib` and is listed in `.classpath`.

Default URL:

`http://localhost:8080/AestheticKookieCrochet/`
