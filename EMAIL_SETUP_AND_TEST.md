# Gmail SMTP setup and password-reset test (Tomcat 11 / Java 21)

The project sends email using the Java 21 runtime's socket/TLS APIs. No extra JavaMail JAR is required.

## 1. Create a Google App Password

1. Sign in to the Gmail account that will send store emails.
2. Enable 2-Step Verification in Google Account Security.
3. Open https://myaccount.google.com/apppasswords.
4. Create an app password named `Aesthetic Kookie Crochet`.
5. Copy the generated 16-character password. Do not use your normal Gmail password.

Google may not show App Passwords for some managed or protected accounts.

## 2. Configure Tomcat in Eclipse

Recommended: configure environment variables for the Tomcat server:

- `SMTP_USERNAME` = the sender Gmail address
- `SMTP_PASSWORD` = the 16-character Google App Password
- `MAIL_FROM_NAME` = `Aesthetic Kookie Crochet` (optional)

In Eclipse: **Run > Run Configurations > Apache Tomcat > Environment > New**. Add each variable, click Apply, then restart Tomcat.

Alternative: add these JVM arguments in the Tomcat server's Arguments tab:

```text
-Dsmtp.username=yourgmail@gmail.com -Dsmtp.password=your16characterapppassword -Dmail.from.name="Aesthetic Kookie Crochet"
```

The code accepts either environment variables or the JVM property names shown above. Configuration is read when the application class loads, so restart Tomcat after changing it.

## 3. Verify the database

The database connection is configured in `src/main/java/ecommerce/util/DBConnection.java`. Confirm the database name, MySQL username, and password match your local MySQL installation. Run `database.sql` for a new database, or follow `DATABASE_MIGRATION.sql` for an existing database.

## 4. Test password reset

1. Start MySQL.
2. Start Tomcat 11 in Eclipse.
3. Register a user with an email address you can access.
4. Open `http://localhost:8080/AestheticKookieCrochet/login.jsp`.
5. Choose **Forgot password** and submit the registered email.
6. Check Inbox and Spam for the reset email.
7. Open the link within 30 minutes.
8. Enter and confirm a new password.
9. Log in with the new password.

Reset links are one-time use and expire after 30 minutes. The database stores only a SHA-256 hash of the reset token.

## 5. Test order email

Place a test order after configuring SMTP. The order is saved even if email delivery fails; the order confirmation page reports whether the email was sent. Check the Eclipse Console for SMTP errors.

## Security

- Never commit your Google App Password to Git or upload it in a project ZIP.
- Do not share the App Password in screenshots or chat.
- Use a dedicated sender account if possible.
