# ============================================================
# MKT-MALL 预置频道（MKT-MALL-DSN-CR-001 §3.1）
# Flyway 版本：V1.0.1
# 说明：预置「推荐 / 分类」基础频道；重放不覆盖运营调整（名称、排序、启停）。
# ============================================================

SET NAMES utf8mb4;

INSERT INTO `mall_channel` (`channel_code`, `name`, `sort_no`, `status`,
                            `create_by`, `create_time`, `modify_by`, `modify_time`)
VALUES ('RECOMMEND', '推荐', 10, 'ENABLED', 'system', UTC_TIMESTAMP(3), 'system', UTC_TIMESTAMP(3))
ON DUPLICATE KEY UPDATE `channel_code` = `channel_code`;

INSERT INTO `mall_channel` (`channel_code`, `name`, `sort_no`, `status`,
                            `create_by`, `create_time`, `modify_by`, `modify_time`)
VALUES ('CATEGORY', '分类', 20, 'ENABLED', 'system', UTC_TIMESTAMP(3), 'system', UTC_TIMESTAMP(3))
ON DUPLICATE KEY UPDATE `channel_code` = `channel_code`;
