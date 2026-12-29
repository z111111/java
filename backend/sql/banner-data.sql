-- 本地轮播展示数据：先执行 banner.sql。重复执行不会覆盖或重复插入已有图片。
USE `fxh`;
INSERT INTO home_banner (title, image_url, sort_order, status)
SELECT '红西凤系列', '/banners/red-xifeng.jpg', 10, 'active'
WHERE NOT EXISTS (SELECT 1 FROM home_banner WHERE image_url = '/banners/red-xifeng.jpg');

INSERT INTO home_banner (title, image_url, sort_order, status)
SELECT '珍藏版系列', '/banners/collection.jpg', 20, 'active'
WHERE NOT EXISTS (SELECT 1 FROM home_banner WHERE image_url = '/banners/collection.jpg');

INSERT INTO home_banner (title, image_url, sort_order, status)
SELECT '七彩西凤酒系列', '/banners/colorful-xifeng.jpg', 30, 'active'
WHERE NOT EXISTS (SELECT 1 FROM home_banner WHERE image_url = '/banners/colorful-xifeng.jpg');

INSERT INTO home_banner (title, image_url, sort_order, status)
SELECT '酒海陈藏系列', '/banners/jiuhai-aged.jpg', 40, 'active'
WHERE NOT EXISTS (SELECT 1 FROM home_banner WHERE image_url = '/banners/jiuhai-aged.jpg');
