# ============================================================
# MKT-MALL 商城子域：类目 / 商品类目 / 推荐位 / 收货地址 / 订单地址快照
# （MKT-MALL-DSN-CR-002 §1、§3、§4）
# Flyway 版本：V1.1.0
# 说明：
#   1) 新增 4 张表：mall_category / mall_product_category / mall_recommend_slot / mall_address；
#   2) mall_order 增列收货地址快照（收货人 / 手机号 / 地址 / 来源地址标识）；
#   3) 时间列统一 DATETIME(3)，按 UTC 墙钟存储；审计字段沿用 create_time / modify_time；
#   4) 商品归属唯一末级类目：mall_product_category.product_id 唯一；
#      同一商品仅一个推荐位：mall_recommend_slot.product_id 唯一；
#   5) MySQL 不支持部分唯一索引，默认地址唯一性由生成列 default_user_id + 唯一索引兜底；
#   6) 具体字段长度以本脚本为准，不修改历史迁移脚本。
# ============================================================

SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 类目（两级树；parent_id = '0' 表一级；商品归属唯一末级类目）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `category_id` VARCHAR(64) NOT NULL COMMENT '类目业务标识',
    `category_code` VARCHAR(32) NOT NULL COMMENT '类目稳定编码（唯一，创建后不可变）',
    `name` VARCHAR(64) NOT NULL COMMENT '类目名称',
    `parent_id` VARCHAR(64) NOT NULL DEFAULT '0' COMMENT '父类目标识；0 表示一级',
    `level` TINYINT NOT NULL COMMENT '层级：1 一级 / 2 二级',
    `sort_no` INT NOT NULL DEFAULT 0 COMMENT '显式排序',
    `status` VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '启停状态：ENABLED / DISABLED',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_id` (`category_id`),
    UNIQUE KEY `uk_category_code` (`category_code`),
    KEY `idx_category_parent_sort` (`parent_id`, `sort_no`),
    KEY `idx_category_status_sort` (`status`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城类目表';

-- ------------------------------------------------------------
-- 商品类目归属（product_id 唯一 = 归属唯一末级类目）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_product_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `product_id` VARCHAR(64) NOT NULL COMMENT '商品业务标识',
    `category_id` VARCHAR(64) NOT NULL COMMENT '类目业务标识（末级类目）',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_category_product` (`product_id`),
    KEY `idx_product_category_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城商品类目归属表';

-- ------------------------------------------------------------
-- 推荐位（同一商品仅一个推荐位；手机端仅返回启用且商品在售）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_recommend_slot` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `slot_id` VARCHAR(64) NOT NULL COMMENT '推荐位业务标识',
    `product_id` VARCHAR(64) NOT NULL COMMENT '商品业务标识',
    `sort_no` INT NOT NULL DEFAULT 0 COMMENT '推荐位排序',
    `status` VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '启停状态：ENABLED / DISABLED',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_recommend_slot_id` (`slot_id`),
    UNIQUE KEY `uk_recommend_slot_product` (`product_id`),
    KEY `idx_recommend_slot_status_sort` (`status`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城推荐位表';

-- ------------------------------------------------------------
-- 收货地址（手机号存原文供履约，接口响应统一脱敏）
-- 默认地址唯一：生成列仅在 is_default=1 时取 user_id，NULL 不参与唯一约束
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mall_address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `address_id` VARCHAR(64) NOT NULL COMMENT '地址业务标识',
    `user_id` VARCHAR(64) NOT NULL COMMENT 'CIAM 账号标识',
    `receiver_name` VARCHAR(64) NOT NULL COMMENT '收货人',
    `phone` VARCHAR(32) NOT NULL COMMENT '手机号（原文，响应脱敏）',
    `province` VARCHAR(64) NOT NULL COMMENT '省（App 自行输入）',
    `city` VARCHAR(64) NOT NULL COMMENT '市（App 自行输入）',
    `district` VARCHAR(64) NOT NULL COMMENT '区/县（App 自行输入）',
    `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `tag` VARCHAR(16) DEFAULT NULL COMMENT '标签（家/公司等，可选）',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认：1 默认 / 0 非默认',
    `default_user_id` VARCHAR(64) GENERATED ALWAYS AS
        (CASE WHEN `is_default` = 1 THEN `user_id` END) STORED COMMENT '默认地址唯一兜底',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME(3) NOT NULL COMMENT '创建时间（UTC）',
    `modify_by` VARCHAR(64) DEFAULT NULL COMMENT '修改者',
    `modify_time` DATETIME(3) NOT NULL COMMENT '修改时间（UTC）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_address_id` (`address_id`),
    UNIQUE KEY `uk_address_user_default` (`default_user_id`),
    KEY `idx_address_user_time` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城收货地址表';

-- ------------------------------------------------------------
-- 订单收货地址快照（下单时写入，不随地址后续修改而改变）
-- ------------------------------------------------------------
ALTER TABLE `mall_order`
    ADD COLUMN `receiver_name` VARCHAR(64) DEFAULT NULL COMMENT '收货人快照' AFTER `status`,
    ADD COLUMN `receiver_phone` VARCHAR(32) DEFAULT NULL COMMENT '收货手机号快照' AFTER `receiver_name`,
    ADD COLUMN `receiver_address` VARCHAR(512) DEFAULT NULL COMMENT '收货地址快照（省市区+详细地址）'
        AFTER `receiver_phone`,
    ADD COLUMN `address_source_id` VARCHAR(64) DEFAULT NULL COMMENT '来源地址业务标识（可追溯）'
        AFTER `receiver_address`;
