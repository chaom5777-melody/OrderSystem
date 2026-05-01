-- 为product表添加order_count字段的迁移脚本
-- 执行时间: 2026-04-21

USE ordersystem;

-- 检查字段是否已存在，如果不存在则添加
SET @dbname = DATABASE();
SET @tablename = 'product';
SET @columnname = 'order_count';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_schema = @dbname)
      AND (table_name = @tablename)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN order_count INT DEFAULT 0 COMMENT "累计下单次数" AFTER comment_count')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 为order_count字段添加索引以提升查询性能
CREATE INDEX IF NOT EXISTS idx_product_order_count ON product(order_count);

-- 如果需要从现有订单数据初始化order_count，可以执行以下SQL（可选）
-- UPDATE product p
-- LEFT JOIN (
--     SELECT 
--         JSON_UNQUOTE(JSON_EXTRACT(item, '$.id')) as product_id,
--         SUM(JSON_UNQUOTE(JSON_EXTRACT(item, '$.quantity'))) as total_quantity
--     FROM orders o,
--          JSON_TABLE(o.items_json, '$[*]' COLUMNS(
--              item JSON PATH '$'
--          )) as jt
--     WHERE o.status = 'COMPLETED' AND o.payment_status = 'PAID'
--     GROUP BY product_id
-- ) order_stats ON p.id = order_stats.product_id
-- SET p.order_count = COALESCE(order_stats.total_quantity, 0);

COMMIT;