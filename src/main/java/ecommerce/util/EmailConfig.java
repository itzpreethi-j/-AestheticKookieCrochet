
package ecommerce.util;

/**
 * SMTP configuration for Aesthetic Kookie Crochet.
 * Reads credentials from Tomcat environment variables
 * or JVM system properties.
 */
public final class EmailConfig {

    private EmailConfig() {
        // Prevent object creation
    }

    // Gmail SMTP configuration
    public static final String SMTP_HOST = "smtp.gmail.com";

    public static final int SMTP_PORT = 587;

    // Read credentials from environment variables
    public static final String SMTP_USERNAME =
            getSetting("SMTP_USERNAME", "smtp.username");

    public static final String SMTP_PASSWORD =
            getSetting("SMTP_PASSWORD", "smtp.password")
                    .replaceAll("\\s+", "");

    public static final String FROM_EMAIL = SMTP_USERNAME;

    public static final String FROM_NAME =
            getSetting(
                    "MAIL_FROM_NAME",
                    "mail.from.name",
                    "Aesthetic Kookie Crochet"
            );

    /**
     * Reads a setting from JVM properties first,
     * then from environment variables.
     */
    private static String getSetting(
            String environmentName,
            String propertyName) {

        return getSetting(environmentName, propertyName, "");
    }

    private static String getSetting(
            String environmentName,
            String propertyName,
            String fallback) {

        String value = System.getProperty(propertyName);

        if (value == null || value.isBlank()) {
            value = System.getenv(environmentName);
        }

        if (value == null || value.isBlank()) {
            return fallback;
        }

        return value.trim();
    }

    /**
     * Validates SMTP configuration.
     */
    public static boolean isConfigured() {

        return SMTP_USERNAME != null
                && SMTP_USERNAME.matches(
                    "(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$"
                )
                && SMTP_PASSWORD != null
                && !SMTP_PASSWORD.isBlank();
    }

    /**
     * Safe debugging method.
     * Never prints the actual SMTP password.
     */
    public static void debugEmailConfig() {

        System.out.println("========== EMAIL CONFIG DEBUG ==========");

        System.out.println(
                "SMTP_USERNAME environment exists: "
                + (System.getenv("SMTP_USERNAME") != null)
        );

        System.out.println(
                "SMTP_PASSWORD environment exists: "
                + (System.getenv("SMTP_PASSWORD") != null)
        );

        System.out.println(
                "Username loaded: "
                + (SMTP_USERNAME != null && !SMTP_USERNAME.isBlank())
        );

        System.out.println(
                "Password loaded: "
                + (SMTP_PASSWORD != null && !SMTP_PASSWORD.isBlank())
        );

        System.out.println(
                "SMTP configured: " + isConfigured()
        );

        System.out.println(
                "SMTP host: " + SMTP_HOST
        );

        System.out.println(
                "SMTP port: " + SMTP_PORT
        );

        System.out.println("========================================");
    }
}
