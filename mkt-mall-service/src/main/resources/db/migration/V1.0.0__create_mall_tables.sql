# ============================================================
# MKT-MALL 商城子域建表（MKT-MALL-DSN-CR-001 §3.3 / D-001）
# Flyway 版本：V1.0.0
# 说明：
#   1) 频道 / 广告轮播图 / 商品专题 / 商品 / 商品多图 / 富文本详情 / 购物车 / 订单 / 订单明细 / 操作留痕；
#   2) 金额统一以「分」为单位，使用 BIGINT，禁止浮点；
#   3) 时间列统一 DATETIME(3)，按 UTC 墙钟存储（会话 UTC，见 FW-MYSQL）；
#   4) 订单号唯一索引兜底，业务层冲突重试；订单状态机由服务层与条件更新双重约束；
#   5) 具体字段长度以本脚本为准，不修改历史迁移脚本。
# ============================================================

SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 频道（编码稳定；名称、排序、启停可维护）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_channel` (
    `channel_code` VARCHAR(32) NOT NULL COMMENT '频道编码（稳定）',
    `name` VARCHAR(64) NOT NULL COMMENT '频道显示名称',
    `sort_no` INT NOT NULL DEFAULT 0 COMMENT '显式排序',
    `status` VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '启停状态：ENABLED / DISABLED',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`channel_code`),
    KEY `idx_channel_status_sort` (`status`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城频道表';

-- ------------------------------------------------------------
-- 广告轮播图
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_banner` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `banner_id` VARCHAR(64) NOT NULL COMMENT '轮播图业务标识',
    `title` VARCHAR(255) NOT NULL COMMENT '标题',
    `image_url` VARCHAR(1024) NOT NULL COMMENT '主图 HTTPS URL',
    `image_width` INT NOT NULL COMMENT '主图宽（像素）',
    `image_height` INT NOT NULL COMMENT '主图高（像素）',
    `image_mime` VARCHAR(64) NOT NULL COMMENT '主图 MIME：image/jpeg / image/png / image/webp',
    `image_size` BIGINT NOT NULL COMMENT '主图大小（字节）',
    `target_type` VARCHAR(16) NOT NULL COMMENT '跳转类型：PRODUCT / TOPIC / H5 / NATIVE',
    `target_ref_id` VARCHAR(64) DEFAULT NULL COMMENT '目标业务标识（PRODUCT/TOPIC）',
    `target_url` VARCHAR(1024) DEFAULT NULL COMMENT 'H5 目标 HTTPS URL',
    `target_route_code` VARCHAR(128) DEFAULT NULL COMMENT 'NATIVE 路由编码',
    `target_params` VARCHAR(2048) DEFAULT NULL COMMENT 'NATIVE 受控参数 JSON',
    `sort_no` INT NOT NULL DEFAULT 0 COMMENT '显式排序',
    `status` VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '启停状态：ENABLED / DISABLED',
    `start_at` DATETIME(3) DEFAULT NULL COMMENT '生效时间（UTC）；空表示立即生效',
    `end_at` DATETIME(3) DEFAULT NULL COMMENT '失效时间（UTC，不含）；空表示不到期',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_banner_id` (`banner_id`),
    KEY `idx_banner_status_sort` (`status`, `sort_no`),
    KEY `idx_banner_window` (`status`, `start_at`, `end_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城广告轮播图表';

-- ------------------------------------------------------------
-- 商品专题
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_topic` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `topic_id` VARCHAR(64) NOT NULL COMMENT '专题业务标识',
    `name` VARCHAR(128) NOT NULL COMMENT '专题名称',
    `summary` VARCHAR(1024) DEFAULT NULL COMMENT '专题摘要',
    `image_url` VARCHAR(1024) NOT NULL COMMENT '专题图片 HTTPS URL',
    `image_width` INT NOT NULL COMMENT '图片宽（像素）',
    `image_height` INT NOT NULL COMMENT '图片高（像素）',
    `image_mime` VARCHAR(64) NOT NULL COMMENT '图片 MIME',
    `image_size` BIGINT NOT NULL COMMENT '图片大小（字节）',
    `sort_no` INT NOT NULL DEFAULT 0 COMMENT '显式排序',
    `status` VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '启停状态：ENABLED / DISABLED',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_topic_id` (`topic_id`),
    KEY `idx_topic_status_sort` (`status`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品专题表';

-- ------------------------------------------------------------
-- 专题商品条目（人工顺序）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_topic_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `topic_id` VARCHAR(64) NOT NULL COMMENT '专题业务标识',
    `product_id` VARCHAR(64) NOT NULL COMMENT '商品业务标识',
    `sort_no` INT NOT NULL COMMENT '人工顺序',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_topic_item_product` (`topic_id`, `product_id`),
    UNIQUE KEY `uk_topic_item_sort` (`topic_id`, `sort_no`),
    KEY `idx_topic_item_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品专题条目表';

-- ------------------------------------------------------------
-- 商品（单规格、无限库存；价格以分为单位）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `product_id` VARCHAR(64) NOT NULL COMMENT '商品业务标识',
    `title` VARCHAR(255) NOT NULL COMMENT '商品标题',
    `summary` VARCHAR(1024) DEFAULT NULL COMMENT '商品摘要',
    `price` BIGINT NOT NULL COMMENT '销售价（分）',
    `original_price` BIGINT DEFAULT NULL COMMENT '原价/划线价（分，可选）',
    `status` VARCHAR(16) NOT NULL DEFAULT 'OFF_SALE' COMMENT '上下架状态：ON_SALE / OFF_SALE',
    `sort_no` INT NOT NULL DEFAULT 0 COMMENT '显式排序',
    `lock_version` INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_id` (`product_id`),
    KEY `idx_product_status_sort` (`status`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城商品表';

-- ------------------------------------------------------------
-- 商品多图（最多 9 张由服务层约束）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_product_image` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `product_id` VARCHAR(64) NOT NULL COMMENT '商品业务标识',
    `sort_no` INT NOT NULL COMMENT '图片顺序，从 1 开始',
    `url` VARCHAR(1024) NOT NULL COMMENT '图片 HTTPS URL',
    `width` INT NOT NULL COMMENT '宽（像素）',
    `height` INT NOT NULL COMMENT '高（像素）',
    `mime` VARCHAR(64) NOT NULL COMMENT 'MIME：image/jpeg / image/png / image/webp',
    `size` BIGINT NOT NULL COMMENT '大小（字节）',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_image_sort` (`product_id`, `sort_no`),
    KEY `idx_product_image_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城商品图片表';

-- ------------------------------------------------------------
-- 商品富文本详情（服务端清洗后的安全 HTML）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_product_detail` (
    `product_id` VARCHAR(64) NOT NULL COMMENT '商品业务标识',
    `content_type` VARCHAR(64) NOT NULL DEFAULT 'text/html; charset=utf-8' COMMENT '正文格式',
    `body` MEDIUMTEXT NOT NULL COMMENT '安全 HTML',
    `content_hash` CHAR(64) NOT NULL COMMENT '安全正文 SHA-256',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城商品富文本详情表';

-- ------------------------------------------------------------
-- 购物车条目（user_id 为 CIAM 账号标识；同商品同用户唯一）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_cart_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `cart_item_id` VARCHAR(64) NOT NULL COMMENT '购物车条目业务标识',
    `user_id` VARCHAR(64) NOT NULL COMMENT 'CIAM 账号标识',
    `product_id` VARCHAR(64) NOT NULL COMMENT '商品业务标识',
    `quantity` INT NOT NULL COMMENT '数量（正整数）',
    `status` VARCHAR(16) NOT NULL DEFAULT 'NORMAL' COMMENT '条目状态：NORMAL',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_cart_user_product` (`user_id`, `product_id`),
    UNIQUE KEY `uk_cart_item_id` (`cart_item_id`),
    KEY `idx_cart_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城购物车条目表';

-- ------------------------------------------------------------
-- 订单（金额为下单时快照计算；状态机约束）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id` VARCHAR(64) NOT NULL COMMENT '订单业务标识',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单号：MO + yyyyMMddHHmmss + 6 位随机数字',
    `user_id` VARCHAR(64) NOT NULL COMMENT 'CIAM 账号标识',
    `total_amount` BIGINT NOT NULL COMMENT '订单总金额（分）',
    `status` VARCHAR(24) NOT NULL COMMENT '状态：PENDING_PAYMENT / PAID / FINISHED / CANCELLED',
    `paid_at` DATETIME(3) DEFAULT NULL COMMENT '支付时间（UTC）',
    `finished_at` DATETIME(3) DEFAULT NULL COMMENT '完成时间（UTC）',
    `cancelled_at` DATETIME(3) DEFAULT NULL COMMENT '取消时间（UTC）',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_order_user_time` (`user_id`, `create_time`),
    KEY `idx_order_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城订单表';

-- ------------------------------------------------------------
-- 订单明细（下单时商品快照）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_item_id` VARCHAR(64) NOT NULL COMMENT '订单明细业务标识',
    `order_id` VARCHAR(64) NOT NULL COMMENT '订单业务标识',
    `product_id` VARCHAR(64) NOT NULL COMMENT '商品业务标识',
    `title` VARCHAR(255) NOT NULL COMMENT '下单时商品标题快照',
    `price` BIGINT NOT NULL COMMENT '下单时单价（分）',
    `quantity` INT NOT NULL COMMENT '数量',
    `amount` BIGINT NOT NULL COMMENT '金额（分）= price * quantity',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_item_id` (`order_item_id`),
    KEY `idx_order_item_order` (`order_id`),
    KEY `idx_order_item_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城订单明细表';

-- ------------------------------------------------------------
-- 订单状态变更留痕
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_order_operation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `operation_id` VARCHAR(64) NOT NULL COMMENT '操作标识',
    `order_id` VARCHAR(64) NOT NULL COMMENT '订单业务标识',
    `action` VARCHAR(32) NOT NULL COMMENT '动作：CREATE / PAY / CANCEL / FINISH',
    `operator` VARCHAR(64) NOT NULL COMMENT '操作人（CIAM 账号或 MPT 用户名）',
    `operated_at` DATETIME(3) NOT NULL COMMENT '操作时间（UTC）',
    `result` VARCHAR(16) NOT NULL COMMENT '结果：SUCCESS',
    `detail` VARCHAR(1024) DEFAULT NULL COMMENT '受控摘要（不得包含敏感信息）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_operation_id` (`operation_id`),
    KEY `idx_order_operation_order` (`order_id`, `operated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城订单操作留痕表';
