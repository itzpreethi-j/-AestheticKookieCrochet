# Aesthetic Kookie Crochet — corrected project package

Java 21 + JSP/Servlet + MySQL web application for Apache Tomcat 11.

## Fixes included in this package

- Added the missing `ecommerce.util.EmailService` used by both order confirmation and password-reset flows.
- Implemented Gmail SMTP delivery over STARTTLS using Java 21 APIs; no additional mail JAR is required.
- Added HTML password-reset and order-confirmation emails.
- Aligned SMTP environment-variable and JVM-property configuration names.
- App Password whitespace is removed automatically, allowing Google’s grouped display format to be pasted.
- Added setup and testing instructions in `EMAIL_SETUP_AND_TEST.md`.

## Important: configure before testing email

Set these environment variables in the Tomcat server's Eclipse Run Configuration:

- `SMTP_USERNAME` = sender Gmail address
- `SMTP_PASSWORD` = Google App Password (not the normal Gmail password)
- `MAIL_FROM_NAME` = `Aesthetic Kookie Crochet` (optional)

Or use JVM arguments:

```text
-Dsmtp.username=yourgmail@gmail.com -Dsmtp.password=your16characterapppassword
```

Restart Tomcat after configuring. See `EMAIL_SETUP_AND_TEST.md` for screenshots-independent step-by-step instructions.

## Database

Check `src/main/java/ecommerce/util/DBConnection.java` and set the MySQL username/password to match your computer. Run `database.sql` for a fresh database, or follow `DATABASE_MIGRATION.sql` if you already have the older database.

## Eclipse import

1. Extract this ZIP.
2. In Eclipse choose **File > Import > Existing Projects into Workspace**.
3. Select the extracted `AestheticKookieCrochet` folder.
4. Confirm the project uses Java 21 and your Tomcat 11 runtime.
5. Right-click the project > **Run As > Run on Server**.
6. Open `http://localhost:8080/AestheticKookieCrochet/`.

The included `.classpath` references the Tomcat runtime configured as `apache-tomcat-11.0.4`. If your Eclipse Tomcat installation has a different name, select your installed Tomcat 11 runtime in **Project > Properties > Targeted Runtimes**.

## Limitations

Email delivery requires a working internet connection and valid Gmail SMTP credentials. I can verify source compilation for the added email/configuration classes here, but cannot test a live Gmail login or your local MySQL/Tomcat installation from this environment.
