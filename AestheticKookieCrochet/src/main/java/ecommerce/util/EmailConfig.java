package ecommerce.util;

/** SMTP settings loaded from Tomcat environment variables or JVM properties. */
public final class EmailConfig {

    private EmailConfig() { }

    /** Set SMTP_USERNAME and SMTP_PASSWORD in Tomcat's environment. */
    public static final String SMTP_USERNAME = getSetting("SMTP_USERNAME", "smtp.username");

    /** Use a Google App Password, never the normal Gmail account password. */
    public static final String SMTP_PASSWORD = getSetting("SMTP_PASSWORD", "smtp.password")
            .replaceAll("\\s+", "");

    public static final String SMTP_HOST = "smtp.gmail.com";
    public static final int SMTP_PORT = 587;
    public static final String FROM_EMAIL = SMTP_USERNAME;
    public static final String FROM_NAME = getSetting("MAIL_FROM_NAME", "mail.from.name", "Aesthetic Kookie Crochet");

    private static String getSetting(String environmentName, String propertyName) {
        return getSetting(environmentName, propertyName, "");
    }

    private static String getSetting(String environmentName, String propertyName, String fallback) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isBlank()) value = System.getenv(environmentName);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public static boolean isConfigured() {
        return SMTP_USERNAME != null
                && SMTP_USERNAME.matches("(?i)^[A-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")
                && SMTP_PASSWORD != null
                && !SMTP_PASSWORD.isBlank();
    }
}
