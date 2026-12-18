-- Run this only if you already created AestheticKookieCrochet using an older version.
-- It is designed to preserve existing users and orders.
USE AestheticKookieCrochet;

-- Existing user tables from the earlier project used `password`.
ALTER TABLE users ADD COLUMN IF NOT EXISTS address VARCHAR(500) NULL;

CREATE TABLE IF NOT EXISTS password_resets (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  token_hash VARCHAR(64) NOT NULL UNIQUE,
  expires_at TIMESTAMP NOT NULL,
  used BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_password_resets_user(user_id),
  CONSTRAINT fk_password_reset_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_number VARCHAR(40) NULL UNIQUE,
  user_id INT NULL,
  customer_name VARCHAR(100) NULL,
  email VARCHAR(160) NULL,
  phone VARCHAR(30) NULL,
  shipping_address VARCHAR(500) NULL,
  city VARCHAR(100) NULL,
  pincode VARCHAR(10) NULL,
  payment_method VARCHAR(50) NULL,
  total_amount DECIMAL(10,2) DEFAULT 0,
  status VARCHAR(60) DEFAULT 'Order Confirmed',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

ALTER TABLE orders ADD COLUMN IF NOT EXISTS order_number VARCHAR(40) NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS customer_name VARCHAR(100) NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS email VARCHAR(160) NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS phone VARCHAR(30) NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS shipping_address VARCHAR(500) NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS city VARCHAR(100) NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS pincode VARCHAR(10) NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS payment_method VARCHAR(50) NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS total_amount DECIMAL(10,2) DEFAULT 0;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS status VARCHAR(60) DEFAULT 'Order Confirmed';

CREATE TABLE IF NOT EXISTS order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  product_id VARCHAR(100) NOT NULL,
  product_name VARCHAR(200) NOT NULL,
  quantity INT NOT NULL,
  price DECIMAL(10,2) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS shipments (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL UNIQUE,
  tracking_number VARCHAR(100) NOT NULL UNIQUE,
  carrier VARCHAR(100) DEFAULT 'Kookie Express',
  status VARCHAR(100) DEFAULT 'Order Confirmed',
  current_location VARCHAR(200) DEFAULT 'Aesthetic Kookie Crochet Studio',
  progress INT DEFAULT 10,
  estimated_delivery DATE,
  shipped_at TIMESTAMP NULL,
  delivered_at TIMESTAMP NULL,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tracking_events (
  id INT AUTO_INCREMENT PRIMARY KEY,
  shipment_id INT NOT NULL,
  status VARCHAR(100) NOT NULL,
  location VARCHAR(200) NOT NULL,
  event_note VARCHAR(300),
  event_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
