
package ecommerce.dao;

import ecommerce.model.User;
import ecommerce.util.DBConnection;
import ecommerce.util.DatabaseInitializer;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;

public final class UserDAO {

    private UserDAO() {}

    private static void ready() throws SQLException {
        DatabaseInitializer.initialize();
    }

    public static boolean register(
            String name,
            String email,
            String phone,
            String password) throws SQLException {

        ready();

        String check =
                "SELECT id FROM users WHERE LOWER(email)=LOWER(?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(check)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return false;
            }
        }

        String sql =
                "INSERT INTO users(name,email,phone,password) VALUES(?,?,?,?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email.toLowerCase());
            ps.setString(3, phone);
            ps.setString(4, hash(password));

            return ps.executeUpdate() == 1;
        }
    }

    public static User login(
            String email,
            String password) throws SQLException {

        ready();

        String sql =
                "SELECT id,name,email,phone,address,password " +
                "FROM users WHERE LOWER(email)=LOWER(?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) return null;

                String stored = rs.getString("password");

                boolean validHash =
                        hash(password).equalsIgnoreCase(stored);

                boolean legacyPlainText = password.equals(stored);

                if (!validHash && !legacyPlainText) return null;

                if (legacyPlainText && !validHash) {

                    try (PreparedStatement up = c.prepareStatement(
                            "UPDATE users SET password=? WHERE id=?")) {

                        up.setString(1, hash(password));
                        up.setInt(2, rs.getInt("id"));
                        up.executeUpdate();
                    }
                }

                return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("address")
                );
            }
        }
    }

    public static User findById(int id) throws SQLException {

        ready();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id,name,email,phone,address FROM users WHERE id=?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("address")
                    );
                }
            }
        }

        return null;
    }

    public static Integer findUserIdByEmail(
            String email) throws SQLException {

        ready();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id FROM users WHERE LOWER(email)=LOWER(?)")) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    // Save reset token with expiry calculated by MySQL.
    public static void saveResetToken(
            int userId,
            String tokenHash,
            Timestamp expiresAt) throws SQLException {

        ready();

        try (Connection c = DBConnection.getConnection()) {

            if (c == null) {
                throw new SQLException("Database connection is null.");
            }

            boolean oldAutoCommit = c.getAutoCommit();
            c.setAutoCommit(false);

            try {

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE password_resets " +
                        "SET used=TRUE " +
                        "WHERE user_id=? AND used=FALSE")) {

                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO password_resets " +
                        "(user_id,token_hash,expires_at,used) " +
                        "VALUES(?,?,DATE_ADD(CURRENT_TIMESTAMP, " +
                        "INTERVAL 30 MINUTE),FALSE)")) {

                    ps.setInt(1, userId);
                    ps.setString(2, tokenHash);
                    ps.executeUpdate();
                }

                c.commit();

            } catch (SQLException e) {
                c.rollback();
                throw e;

            } finally {
                c.setAutoCommit(oldAutoCommit);
            }
        }
    }

    public static void invalidateActiveResetTokens(
            int userId) throws SQLException {

        ready();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE password_resets " +
                     "SET used=TRUE WHERE user_id=? AND used=FALSE")) {

            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    // Validate token and update password in one transaction.
    public static boolean resetPassword(
            String tokenHash,
            String newPassword) throws SQLException {

        ready();

        try (Connection c = DBConnection.getConnection()) {

            if (c == null) {
                throw new SQLException("Database connection is null.");
            }

            boolean oldAutoCommit = c.getAutoCommit();
            c.setAutoCommit(false);

            try {

                int resetId;
                int userId;

                String lookup =
                        "SELECT id,user_id FROM password_resets " +
                        "WHERE token_hash=? " +
                        "AND used=FALSE " +
                        "AND expires_at>CURRENT_TIMESTAMP " +
                        "LIMIT 1 FOR UPDATE";

                try (PreparedStatement ps =
                        c.prepareStatement(lookup)) {

                    ps.setString(1, tokenHash);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            c.rollback();
                            return false;
                        }

                        resetId = rs.getInt("id");
                        userId = rs.getInt("user_id");
                    }
                }

                int changed;

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE users SET password=? WHERE id=?")) {

                    ps.setString(1, hash(newPassword));
                    ps.setInt(2, userId);

                    changed = ps.executeUpdate();
                }

                if (changed != 1) {
                    c.rollback();
                    return false;
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE password_resets " +
                        "SET used=TRUE WHERE id=? AND used=FALSE")) {

                    ps.setInt(1, resetId);

                    if (ps.executeUpdate() != 1) {
                        c.rollback();
                        return false;
                    }
                }

                c.commit();
                return true;

            } catch (SQLException e) {

                c.rollback();
                throw e;

            } finally {
                c.setAutoCommit(oldAutoCommit);
            }
        }
    }

    public static String hash(String value) {

        try {

            MessageDigest md =
                    MessageDigest.getInstance("SHA-256");

            byte[] out =
                    md.digest(value.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder(64);

            for (byte b : out) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(e);
        }
    }
}
