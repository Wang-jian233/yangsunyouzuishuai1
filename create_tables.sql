-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS garden_shop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE garden_shop;

-- 创建用户表
CREATE TABLE IF NOT EXISTS tb_user (
    `user_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `phone` VARCHAR(20),
    `address` TEXT,
    `avatar` VARCHAR(10000),  -- 增加长度以支持更大的头像数据
    `member_level` VARCHAR(255),
    `experience` VARCHAR(255),
    `experience_tags` VARCHAR(255),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建商品分类表
CREATE TABLE IF NOT EXISTS tb_category (
    `category_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `image_url` VARCHAR(255),
    `parent_id` BIGINT,
    `level` INT DEFAULT 1,
    `sort_order` INT DEFAULT 0,
    `is_active` TINYINT(1) DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建商品表
CREATE TABLE IF NOT EXISTS tb_product (
    `product_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(200) NOT NULL,
    `category_id` BIGINT,
    `price` DECIMAL(10,2) NOT NULL,
    `stock` INT DEFAULT 0,
    `specifications` VARCHAR(500),
    `care_guide` TEXT,
    `image_url` VARCHAR(255),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`category_id`) REFERENCES tb_category(`category_id`)
);

-- 创建购物车表
CREATE TABLE IF NOT EXISTS carts (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `quantity` INT NOT NULL DEFAULT 1,
    `price` DECIMAL(10,2) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES tb_user(`user_id`),
    FOREIGN KEY (`product_id`) REFERENCES tb_product(`product_id`)
);

-- 创建订单表
CREATE TABLE IF NOT EXISTS tb_order (
    `order_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `order_no` VARCHAR(50) NOT NULL UNIQUE,
    `total_amount` DECIMAL(10,2) NOT NULL,
    `status` VARCHAR(20) DEFAULT 'PENDING',
    `shipping_address` TEXT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES tb_user(`user_id`)
);

-- 创建订单详情表
CREATE TABLE IF NOT EXISTS tb_order_detail (
    `order_detail_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `quantity` INT NOT NULL,
    `price` DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (`order_id`) REFERENCES tb_order(`order_id`),
    FOREIGN KEY (`product_id`) REFERENCES tb_product(`product_id`)
);

-- 创建收藏表
CREATE TABLE IF NOT EXISTS tb_favorite (
    `favorite_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES tb_user(`user_id`),
    FOREIGN KEY (`product_id`) REFERENCES tb_product(`product_id`)
);

-- 创建园艺知识表
CREATE TABLE IF NOT EXISTS tb_gardening_knowledge (
    `knowledge_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT,
    `author` VARCHAR(100),
    `publish_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `view_count` INT DEFAULT 0
);

-- 创建咨询表
CREATE TABLE IF NOT EXISTS tb_consultation (
    `consultation_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT,
    `question` TEXT NOT NULL,
    `answer` TEXT,
    `status` VARCHAR(20) DEFAULT 'PENDING',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES tb_user(`user_id`)
);

-- 插入默认分类数据
INSERT IGNORE INTO tb_category (name, description) VALUES
('多肉植物', '各种多肉植物'),
('园艺工具', '园艺修剪、种植工具'),
('花盆花器', '各种花盆和花器'),
('肥料营养', '植物肥料和营养液'),
('种子种苗', '各种植物种子和种苗');

-- 插入默认用户数据
INSERT IGNORE INTO tb_user (username, email, password) VALUES
('admin', 'admin@example.com', 'admin123'),
('testuser', 'test@example.com', 'password123');

-- 插入默认商品数据
INSERT IGNORE INTO tb_product (name, category_id, price, stock, specifications, image_url) VALUES
('多肉植物组合', 1, 89.90, 100, '陶瓷花盆装，多种多肉组合', '/images/succulents.jpg'),
('园艺修剪套装', 2, 128.00, 50, '不锈钢材质，修剪剪刀套装', '/images/pruning-set.jpg'),
('有机肥料', 4, 45.50, 200, '1kg装，有机复合肥', '/images/fertilizer.jpg');