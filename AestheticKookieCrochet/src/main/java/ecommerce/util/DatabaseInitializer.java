package ecommerce.util;

import java.sql.*;

/**
 * Creates the application's tables on first use and gently upgrades the
 * users/password-reset tables created by earlier versions of this project.
 */
public final class DatabaseInitializer {
    private static volatile boolean initialized;
    private static final Object LOCK = new Object();

    private DatabaseInitializer() {}

    public static void initialize() throws SQLException {
        if (initialized) return;
        synchronized (LOCK) {
            if (initialized) return;
            try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "name VARCHAR(100) NOT NULL," +
                        "email VARCHAR(160) NOT NULL UNIQUE," +
                        "phone VARCHAR(30)," +
                        "address VARCHAR(500)," +
                        "password VARCHAR(255) NOT NULL," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB");
                ensureColumn(c, "users", "phone", "VARCHAR(30)");
                ensureColumn(c, "users", "address", "VARCHAR(500)");
                ensurePasswordColumn(c);

                st.executeUpdate("CREATE TABLE IF NOT EXISTS password_resets (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "user_id INT NOT NULL," +
                        "token_hash VARCHAR(64) NOT NULL UNIQUE," +
                        "expires_at TIMESTAMP NOT NULL," +
                        "used BOOLEAN DEFAULT FALSE," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "INDEX idx_password_resets_user(user_id)," +
                        "CONSTRAINT fk_password_reset_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                        ") ENGINE=InnoDB");
                ensureColumn(c, "password_resets", "used", "BOOLEAN DEFAULT FALSE");
                if (hasColumn(c, "password_resets", "used_at")) {
                    st.executeUpdate("UPDATE password_resets SET used = CASE WHEN used_at IS NULL THEN FALSE ELSE TRUE END");
                }

                st.executeUpdate("CREATE TABLE IF NOT EXISTS orders (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "order_number VARCHAR(40) NOT NULL UNIQUE," +
                        "user_id INT NULL," +
                        "customer_name VARCHAR(100) NOT NULL," +
                        "email VARCHAR(160) NOT NULL," +
                        "phone VARCHAR(30) NOT NULL," +
                        "shipping_address VARCHAR(500) NOT NULL," +
                        "city VARCHAR(100) NOT NULL," +
                        "pincode VARCHAR(10) NOT NULL," +
                        "payment_method VARCHAR(50) NOT NULL," +
                        "total_amount DECIMAL(10,2) NOT NULL," +
                        "status VARCHAR(60) NOT NULL DEFAULT 'Order Confirmed'," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "INDEX idx_orders_user(user_id)," +
                        "CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL" +
                        ") ENGINE=InnoDB");
                ensureColumn(c, "orders", "order_number", "VARCHAR(40)");
                ensureColumn(c, "orders", "customer_name", "VARCHAR(100) NULL");
                ensureColumn(c, "orders", "email", "VARCHAR(160) NULL");
                ensureColumn(c, "orders", "phone", "VARCHAR(30) NULL");
                ensureColumn(c, "orders", "shipping_address", "VARCHAR(500) NULL");
                ensureColumn(c, "orders", "city", "VARCHAR(100) NULL");
                ensureColumn(c, "orders", "pincode", "VARCHAR(10) NULL");
                ensureColumn(c, "orders", "payment_method", "VARCHAR(50) NULL");
                ensureColumn(c, "orders", "total_amount", "DECIMAL(10,2) DEFAULT 0");
                ensureColumn(c, "orders", "status", "VARCHAR(60) DEFAULT 'Order Confirmed'");
                makeNullable(c, "orders", "user_id", "INT");

                st.executeUpdate("CREATE TABLE IF NOT EXISTS order_items (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "order_id INT NOT NULL," +
                        "product_id VARCHAR(100) NOT NULL," +
                        "product_name VARCHAR(200) NOT NULL," +
                        "quantity INT NOT NULL," +
                        "price DECIMAL(10,2) NOT NULL," +
                        "CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE" +
                        ") ENGINE=InnoDB");

                st.executeUpdate("CREATE TABLE IF NOT EXISTS shipments (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "order_id INT NOT NULL UNIQUE," +
                        "tracking_number VARCHAR(100) NOT NULL UNIQUE," +
                        "carrier VARCHAR(100) DEFAULT 'Kookie Express'," +
                        "status VARCHAR(100) DEFAULT 'Order Confirmed'," +
                        "current_location VARCHAR(200) DEFAULT 'Aesthetic Kookie Crochet Studio'," +
                        "progress INT DEFAULT 10," +
                        "estimated_delivery DATE," +
                        "shipped_at TIMESTAMP NULL," +
                        "delivered_at TIMESTAMP NULL," +
                        "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                        "CONSTRAINT fk_shipments_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE" +
                        ") ENGINE=InnoDB");
                ensureColumn(c, "shipments", "carrier", "VARCHAR(100) DEFAULT 'Kookie Express'");
                ensureColumn(c, "shipments", "status", "VARCHAR(100) DEFAULT 'Order Confirmed'");
                ensureColumn(c, "shipments", "current_location", "VARCHAR(200) DEFAULT 'Aesthetic Kookie Crochet Studio'");
                ensureColumn(c, "shipments", "progress", "INT DEFAULT 10");
                ensureColumn(c, "shipments", "estimated_delivery", "DATE");

                st.executeUpdate("CREATE TABLE IF NOT EXISTS tracking_events (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "shipment_id INT NOT NULL," +
                        "status VARCHAR(100) NOT NULL," +
                        "location VARCHAR(200) NOT NULL," +
                        "event_note VARCHAR(300)," +
                        "event_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "INDEX idx_tracking_shipment(shipment_id)," +
                        "CONSTRAINT fk_tracking_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(id) ON DELETE CASCADE" +
                        ") ENGINE=InnoDB");

                initialized = true;
            }
        }
    }

    private static void ensurePasswordColumn(Connection c) throws SQLException {
        if (!hasColumn(c, "users", "password")) {
            try (Statement st = c.createStatement()) {
                st.executeUpdate("ALTER TABLE users ADD COLUMN password VARCHAR(255) NULL");
                if (hasColumn(c, "users", "password_hash")) {
                    st.executeUpdate("UPDATE users SET password = password_hash WHERE password IS NULL");
                }
                st.executeUpdate("ALTER TABLE users MODIFY password VARCHAR(255) NOT NULL");
            }
        }
    }

    private static boolean hasColumn(Connection c, String table, String column) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name=? AND column_name=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, table); ps.setString(2, column);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
        }
    }

    private static void ensureColumn(Connection c, String table, String column, String definition) throws SQLException {
        if (!hasColumn(c, table, column)) {
            try (Statement st = c.createStatement()) {
                st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        }
    }

    private static void makeNullable(Connection c, String table, String column, String type) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate("ALTER TABLE " + table + " MODIFY " + column + " " + type + " NULL");
        } catch (SQLException ignored) {
            // Some existing foreign-key definitions may prevent the harmless type change.
        }
    }
}
