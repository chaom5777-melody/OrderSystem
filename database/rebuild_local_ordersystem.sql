CREATE DATABASE IF NOT EXISTS ordersystem CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ordersystem;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS refund_requests;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS carts;
DROP TABLE IF EXISTS store;
DROP TABLE IF EXISTS admin_users;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone VARCHAR(20),
    openid VARCHAR(100),
    nickname VARCHAR(100),
    avatar VARCHAR(500),
    username VARCHAR(100),
    password VARCHAR(255),
    role VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX idx_users_phone (phone),
    UNIQUE INDEX idx_users_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX idx_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    image_url VARCHAR(500),
    is_new BOOLEAN DEFAULT FALSE,
    category_id BIGINT,
    stock INT DEFAULT 0,
    average_rating DOUBLE DEFAULT 0.0,
    comment_count INT DEFAULT 0,
    order_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX idx_product_name (name),
    INDEX idx_product_is_new (is_new),
    INDEX idx_product_category (category_id),
    INDEX idx_product_order_count (order_count),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE products LIKE product;

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    items_json LONGTEXT NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'PREPARING', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    payment_status ENUM('UNPAID', 'PAID', 'REFUNDED') NOT NULL DEFAULT 'UNPAID',
    payment_method VARCHAR(50),
    payment_id VARCHAR(100),
    payment_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_status (status),
    INDEX idx_order_created_at (created_at),
    INDEX idx_order_status_created (status, created_at),
    INDEX idx_order_total_price (total_price),
    INDEX idx_order_payment_status (payment_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE admin_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(100),
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX idx_admin_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE store (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(20),
    status BOOLEAN NOT NULL DEFAULT TRUE,
    description VARCHAR(255),
    opening_hours VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE carts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_cart_user (user_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_cart_item_cart (cart_id),
    INDEX idx_cart_item_product (product_id),
    CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_item_product FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating INT NOT NULL,
    content VARCHAR(1000),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_comment_product (product_id),
    INDEX idx_comment_user (user_id),
    INDEX idx_comment_rating (rating),
    CONSTRAINT fk_comment_product FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE refund_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    refund_amount DECIMAL(10,2) NOT NULL,
    refund_reason VARCHAR(500),
    refund_id VARCHAR(255),
    status VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    processed_at DATETIME NULL,
    processor_id BIGINT NULL,
    processor_notes VARCHAR(500),
    INDEX idx_refund_order (order_id),
    INDEX idx_refund_status (status),
    INDEX idx_refund_created_at (created_at),
    CONSTRAINT fk_refund_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO categories (id, name, description) VALUES
(1, '主食', '米饭、面食等主食'),
(2, '热菜', '各类现炒热菜'),
(3, '凉菜', '清爽开胃的凉菜'),
(4, '汤品', '日常汤品'),
(5, '饮品', '饮料与酒水');

INSERT INTO product (id, name, description, price, image_url, is_new, category_id, stock, average_rating, comment_count, order_count) VALUES
(1, '宫保鸡丁', '经典川菜，鸡丁鲜嫩，花生香脆。', 28.00, '/uploads/images/a23d4724-fa87-4352-a192-766824cdb048.png', TRUE, 2, 100, 4.5, 50, 0),
(2, '麻婆豆腐', '麻辣鲜香的经典川菜。', 22.00, '/uploads/images/5cf1da50-2126-42d3-b263-ee0838e364d1.png', FALSE, 2, 80, 4.3, 30, 0),
(3, '鱼香肉丝', '酸甜微辣，口感丰富。', 26.00, '/uploads/images/4fbf9370-c13f-43c3-a0b8-afa995af4ad7.jpg', TRUE, 2, 60, 4.6, 45, 0),
(4, '糖醋里脊', '酸甜开胃，外酥里嫩。', 30.00, '/uploads/images/8c1b724a-d882-46db-89d6-845bad598673.png', TRUE, 2, 50, 4.4, 40, 0),
(5, '青椒肉丝', '家常小炒，鲜香下饭。', 20.00, '/uploads/images/df545a33-a887-457d-a3c6-ce674747b108.jpg', FALSE, 2, 90, 4.0, 20, 0),
(6, '红烧肉', '肥而不腻，入口即化。', 32.00, '/uploads/images/e87d708c-5052-4aad-bada-929c1477ff50.jpg', FALSE, 2, 45, 4.7, 55, 0),
(7, '西红柿炒蛋', '经典家常菜，酸甜可口。', 18.00, '/uploads/images/23013da7-159f-4ff9-ba40-e592274fe162.jpg', FALSE, 2, 120, 4.1, 60, 0),
(8, '皮蛋豆腐', '清爽开胃，口感细腻。', 15.00, '/uploads/images/023d3ae3-f152-4907-b8d4-7649b72fa28f.jpg', FALSE, 3, 60, 4.4, 30, 0),
(9, '红烧牛肉面', '汤底浓郁，面条劲道。', 36.00, '/uploads/images/193d0802-ab1d-438f-aea7-83a051676871.jpg', FALSE, 1, 40, 4.6, 45, 0),
(10, '蛋炒饭', '简单经典，粒粒分明。', 22.00, '/uploads/images/44f89eed-a31e-45eb-84fd-d1a4c03e6a00.jpg', FALSE, 1, 100, 4.2, 55, 0),
(11, '番茄蛋汤', '酸甜清爽，暖胃开胃。', 18.00, '/uploads/images/b7aeb622-f89d-4a91-8bd5-56200b9bf2eb.png', FALSE, 4, 70, 4.3, 35, 0),
(12, '玉米排骨汤', '鲜甜营养，汤味浓郁。', 32.00, '/uploads/images/31cf4de5-f48c-419c-80fd-fc7eea9735c5.jpg', TRUE, 4, 50, 4.7, 40, 0),
(13, '可乐', '冰镇畅爽，解腻提神。', 5.00, '/uploads/images/61a42d45-4f34-401a-b761-70fbce493043.jpg', FALSE, 5, 200, 4.0, 100, 0),
(14, '雪碧', '柠檬风味汽水，清爽解渴。', 5.00, '/uploads/images/5fde5bc6-b453-4b77-a93b-9015dd4209e9.jpg', FALSE, 5, 200, 4.0, 90, 0),
(15, '橙汁', '果味清甜，富含维C。', 8.00, '/uploads/images/33dfdda5-98b4-4edc-8d96-4113e29d9d9b.jpg', TRUE, 5, 150, 4.5, 60, 0);

INSERT INTO products SELECT * FROM product;

INSERT INTO admin_users (username, password, nickname, enabled) VALUES
('admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '管理员', TRUE);

INSERT INTO store (name, address, phone, status, description, opening_hours) VALUES
('Main Store', 'Beijing Chaoyang District', '13812345678', TRUE, 'Main store', '09:00-22:00');
