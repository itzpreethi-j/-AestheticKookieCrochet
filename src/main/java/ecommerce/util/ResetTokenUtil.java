package ecommerce.util;

import java.security.SecureRandom;

public final class ResetTokenUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private ResetTokenUtil() {}

    public static String generate() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);

        StringBuilder token = new StringBuilder(64);
        for (byte b : bytes) {
            token.append(String.format("%02x", b));
        }
        return token.toString();
    }
}
