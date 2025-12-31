-- 私家车位预约管理系统数据库脚本
CREATE DATABASE IF NOT EXISTS parking_reservation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE parking_reservation;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    real_name VARCHAR(50) COMMENT '真实姓名',
    avatar VARCHAR(255) COMMENT '头像',
    role TINYINT DEFAULT 0 COMMENT '角色:0-普通用户 1-车主 2-管理员',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 车位表
CREATE TABLE IF NOT EXISTS t_parking_space (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    owner_id BIGINT NOT NULL COMMENT '车主ID',
    space_name VARCHAR(100) NOT NULL COMMENT '车位名称',
    address VARCHAR(255) NOT NULL COMMENT '详细地址',
    location VARCHAR(100) COMMENT '经纬度',
    description TEXT COMMENT '描述',
    images VARCHAR(1000) COMMENT '图片,多个逗号分隔',
    price_per_hour DECIMAL(10,2) NOT NULL COMMENT '每小时价格',
    status TINYINT DEFAULT 0 COMMENT '状态:0-待审核 1-已上架 2-已下架 3-审核拒绝',
    available TINYINT DEFAULT 1 COMMENT '是否可用:0-已占用 1-空闲',
    available_time VARCHAR(500) COMMENT '可用时间段JSON',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_owner_id (owner_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车位表';

-- 订单表
CREATE TABLE IF NOT EXISTS t_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    owner_id BIGINT NOT NULL COMMENT '车主ID',
    space_id BIGINT NOT NULL COMMENT '车位ID',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    total_price DECIMAL(10,2) NOT NULL COMMENT '总价',
    status TINYINT DEFAULT 0 COMMENT '状态:0-待支付 1-已支付 2-使用中 3-已完成 4-已取消 5-已退款',
    pay_type TINYINT COMMENT '支付方式:1-微信 2-支付宝',
    pay_no VARCHAR(100) COMMENT '支付流水号',
    pay_time DATETIME COMMENT '支付时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_owner_id (owner_id),
    INDEX idx_space_id (space_id),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 支付记录表
CREATE TABLE IF NOT EXISTS t_payment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_no VARCHAR(50) NOT NULL UNIQUE COMMENT '支付单号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    pay_type TINYINT COMMENT '支付方式:1-微信 2-支付宝',
    status TINYINT DEFAULT 0 COMMENT '状态:0-待支付 1-支付成功 2-支付失败 3-已退款',
    transaction_id VARCHAR(100) COMMENT '第三方交易号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    pay_time DATETIME COMMENT '支付时间',
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 收益表
CREATE TABLE IF NOT EXISTS t_income (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    owner_id BIGINT NOT NULL COMMENT '车主ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    space_id BIGINT NOT NULL COMMENT '车位ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    platform_fee DECIMAL(10,2) NOT NULL COMMENT '平台手续费',
    actual_amount DECIMAL(10,2) NOT NULL COMMENT '实际收益',
    status TINYINT DEFAULT 0 COMMENT '状态:0-待结算 1-已结算',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    settle_time DATETIME COMMENT '结算时间',
    INDEX idx_owner_id (owner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收益表';

-- 消息表
CREATE TABLE IF NOT EXISTS t_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    type TINYINT DEFAULT 1 COMMENT '类型:1-系统通知 2-订单通知 3-支付通知',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读:0-未读 1-已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- 反馈表
CREATE TABLE IF NOT EXISTS t_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    order_id BIGINT COMMENT '订单ID',
    space_id BIGINT COMMENT '车位ID',
    rating TINYINT COMMENT '评分1-5',
    type VARCHAR(20) COMMENT '类型:suggestion-建议 bug-问题 complaint-投诉 other-其他',
    content TEXT COMMENT '反馈内容',
    images VARCHAR(1000) COMMENT '图片',
    contact VARCHAR(100) COMMENT '联系方式',
    status TINYINT DEFAULT 0 COMMENT '状态:0-待处理 1-处理中 2-已处理',
    reply TEXT COMMENT '管理员回复',
    reply_time DATETIME COMMENT '回复时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_space_id (space_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='反馈表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS t_system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    description VARCHAR(200) COMMENT '描述',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 初始化管理员账号 (密码: admin123)
INSERT INTO t_user (username, password, real_name, role, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 2, 1);

-- 初始化系统配置
INSERT INTO t_system_config (config_key, config_value, description) VALUES 
('platform_fee_rate', '0.1', '平台手续费率'),
('min_booking_hours', '1', '最小预约时长(小时)'),
('max_booking_hours', '24', '最大预约时长(小时)');
