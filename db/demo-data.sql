-- =============================================================
-- 校园快递驿站 演示数据脚本（MySQL 8.0）
-- 注意：本脚本会【清空并重写】全部业务数据（含管理员），仅用于演示/答辩
-- 使用方式：
--   "D:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -uroot -p --default-character-set=utf8mb4 < db/demo-data.sql
-- 演示账号：管理员 admin / 123456；学员 2024001~2024008 / 123456
-- 时间均按 NOW() 相对计算，超期（默认 3 天）逻辑任何时间执行都成立
-- =============================================================

SET NAMES utf8mb4;
USE campus_express;

TRUNCATE TABLE express_status_log;
TRUNCATE TABLE express_order;
TRUNCATE TABLE package;
TRUNCATE TABLE sys_user;

-- -------------------------------------------------------------
-- 用户：1 管理员 + 8 名学员（密码均为 123456 的 BCrypt 密文）
-- -------------------------------------------------------------
INSERT INTO sys_user (username, password, real_name, phone, role, create_time) VALUES
('admin',   '$2a$10$7L8c549n.bEWxPUqC9hbtujFYgRKk.xqVh/a3dKTBaOsQQzuMnF8W', '站长老周', '13800000000', 'ADMIN',   DATE_SUB(NOW(), INTERVAL 30 DAY)),
('2024001', '$2a$10$7L8c549n.bEWxPUqC9hbtujFYgRKk.xqVh/a3dKTBaOsQQzuMnF8W', '张三',     '13800000001', 'STUDENT', DATE_SUB(NOW(), INTERVAL 20 DAY)),
('2024002', '$2a$10$7L8c549n.bEWxPUqC9hbtujFYgRKk.xqVh/a3dKTBaOsQQzuMnF8W', '李四',     '13900000002', 'STUDENT', DATE_SUB(NOW(), INTERVAL 19 DAY)),
('2024003', '$2a$10$7L8c549n.bEWxPUqC9hbtujFYgRKk.xqVh/a3dKTBaOsQQzuMnF8W', '王五',     '13711112222', 'STUDENT', DATE_SUB(NOW(), INTERVAL 18 DAY)),
('2024004', '$2a$10$7L8c549n.bEWxPUqC9hbtujFYgRKk.xqVh/a3dKTBaOsQQzuMnF8W', '赵六',     '13633334444', 'STUDENT', DATE_SUB(NOW(), INTERVAL 17 DAY)),
('2024005', '$2a$10$7L8c549n.bEWxPUqC9hbtujFYgRKk.xqVh/a3dKTBaOsQQzuMnF8W', '钱七',     '13555556666', 'STUDENT', DATE_SUB(NOW(), INTERVAL 16 DAY)),
('2024006', '$2a$10$7L8c549n.bEWxPUqC9hbtujFYgRKk.xqVh/a3dKTBaOsQQzuMnF8W', '孙八',     '15899990000', 'STUDENT', DATE_SUB(NOW(), INTERVAL 15 DAY)),
('2024007', '$2a$10$7L8c549n.bEWxPUqC9hbtujFYgRKk.xqVh/a3dKTBaOsQQzuMnF8W', '吴九',     '15700001111', 'STUDENT', DATE_SUB(NOW(), INTERVAL 14 DAY)),
('2024008', '$2a$10$7L8c549n.bEWxPUqC9hbtujFYgRKk.xqVh/a3dKTBaOsQQzuMnF8W', '郑十',     '15600002222', 'STUDENT', DATE_SUB(NOW(), INTERVAL 13 DAY));

-- -------------------------------------------------------------
-- 包裹：8 件待取（含 2 件超期、1 件已催取）+ 4 件已取（含 1 件代取）
-- -------------------------------------------------------------
INSERT INTO package (express_no, company, receiver_name, receiver_phone, receiver_student_no, shelf_no, pickup_code, status, in_operator, inbound_time, taken_time, take_operator, is_agent, agent_name, agent_phone, agent_relation, remind_flag) VALUES
-- 今日/近期待取
('SF1000000001', '顺丰速运', '张三', '13800000001', '2024001', 'A区-01-2', '668001', 0, '站长老周', DATE_SUB(NOW(), INTERVAL 1 HOUR),  NULL, NULL, 0, NULL, NULL, NULL, 0),
('ZT1000000002', '中通快递', '李四', '13900000002', '2024002', 'A区-02-1', '668002', 0, '站长老周', DATE_SUB(NOW(), INTERVAL 3 HOUR),  NULL, NULL, 0, NULL, NULL, NULL, 0),
('YT1000000003', '圆通速递', '王五', '13711112222', '2024003', 'B区-01-3', '668003', 0, '前台小陈', DATE_SUB(NOW(), INTERVAL 5 HOUR),  NULL, NULL, 0, NULL, NULL, NULL, 0),
('JD1000000004', '京东物流', '赵六', '13633334444', '2024004', 'B区-02-2', '668004', 0, '站长老周', DATE_SUB(NOW(), INTERVAL 26 HOUR), NULL, NULL, 0, NULL, NULL, NULL, 0),
('YD1000000005', '韵达快递', '钱七', '13555556666', '2024005', 'C区-01-1', '668005', 0, '前台小陈', DATE_SUB(NOW(), INTERVAL 49 HOUR), NULL, NULL, 0, NULL, NULL, NULL, 0),
('EMS100000006', '中国邮政', '孙八', '15899990000', '2024006', 'C区-02-4', '668006', 0, '站长老周', DATE_SUB(NOW(), INTERVAL 68 HOUR), NULL, NULL, 0, NULL, NULL, NULL, 0),
-- 超期未取（默认 3 天）
('SF1000000007', '顺丰速运', '吴九', '15700001111', '2024007', 'D区-01-1', '668007', 0, '站长老周', DATE_SUB(NOW(), INTERVAL 99 HOUR), NULL, NULL, 0, NULL, NULL, NULL, 1),
('ZT1000000008', '中通快递', '郑十', '15600002222', '2024008', 'D区-01-2', '668008', 0, '站长老周', DATE_SUB(NOW(), INTERVAL 130 HOUR), NULL, NULL, 0, NULL, NULL, NULL, 0),
-- 已取（本人）
('YT1000000009', '圆通速递', '张三', '13800000001', '2024001', 'A区-03-1', '668009', 1, '站长老周', DATE_SUB(NOW(), INTERVAL 48 HOUR), DATE_SUB(NOW(), INTERVAL 30 HOUR), '站长老周', 0, NULL, NULL, NULL, 0),
('JD1000000010', '京东物流', '李四', '13900000002', '2024002', 'A区-03-2', '668010', 1, '前台小陈', DATE_SUB(NOW(), INTERVAL 72 HOUR), DATE_SUB(NOW(), INTERVAL 48 HOUR), '前台小陈', 0, NULL, NULL, NULL, 0),
-- 已取（代取：王五的包裹由室友赵六代取）
('SF1000000011', '顺丰速运', '王五', '13711112222', '2024003', 'B区-03-1', '668011', 1, '站长老周', DATE_SUB(NOW(), INTERVAL 48 HOUR), DATE_SUB(NOW(), INTERVAL 8 HOUR), '站长老周', 1, '赵六', '13633334444', '室友', 0),
('YD1000000012', '韵达快递', '钱七', '13555556666', '2024005', 'B区-03-2', '668012', 1, '站长老周', DATE_SUB(NOW(), INTERVAL 24 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), '站长老周', 0, NULL, NULL, NULL, 0);

-- -------------------------------------------------------------
-- 寄件单：覆盖全部 5 种状态（已登记/已揽收/运输中/已签收/已取消）
-- -------------------------------------------------------------
INSERT INTO express_order (order_no, sender_id, sender_name, sender_phone, receiver_name, receiver_phone, receiver_address, company, weight, freight, remark, status, cancel_reason, cancel_time, create_time) VALUES
-- O1 吴九：已签收（完整流转链）
('S20261223000001', (SELECT id FROM sys_user WHERE username='2024007'), '吴九', '15700001111', '陈同学', '15566667777', '湖南省长沙市岳麓区麓山路 1 号', '顺丰速运', 2.00, 15.00, '易碎品，请轻放', 3, NULL, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY)),
-- O2 张三：运输中
('S20261225000001', (SELECT id FROM sys_user WHERE username='2024001'), '张三', '13800000001', '刘同学', '15677778888', '湖北省武汉市洪山区珞瑜路 152 号', '中通快递', 1.50, 12.50, NULL, 2, NULL, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY)),
-- O3 李四：已揽收（等待录入后续状态）
('S20261226000001', (SELECT id FROM sys_user WHERE username='2024002'), '李四', '13900000002', '孙同学', '15899990000', '江苏省南京市鼓楼区中山北路 8 号', '圆通速递', 0.80, 8.00, NULL, 1, NULL, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY)),
-- O4 王五：已登记（运费待录入）
('S20261228000001', (SELECT id FROM sys_user WHERE username='2024003'), '王五', '13711112222', '周同学', '15700001111', '浙江省杭州市西湖区文三路 100 号', '韵达快递', 2.20, NULL, '毕业季寄书', 0, NULL, NULL, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
-- O5 赵六：已取消（管理员取消）
('S20261226000002', (SELECT id FROM sys_user WHERE username='2024004'), '赵六', '13633334444', '冯同学', '15533334444', '四川省成都市武侯区人民南路 4 号', '申通快递', 1.00, 10.00, NULL, 4, '收件地址填写有误', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
-- O6 孙八：已取消（学员主动取消）
('S20261225000002', (SELECT id FROM sys_user WHERE username='2024006'), '孙八', '15899990000', '何同学', '15622223333', '陕西省西安市雁塔区小寨西路 7 号', '极兔速递', 3.50, NULL, NULL, 4, '学员主动取消', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY));

-- -------------------------------------------------------------
-- 寄件状态流转记录（与上方寄件单一一对应）
-- -------------------------------------------------------------
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
-- O1 吴九：登记 -> 揽收 -> 运输 -> 签收
SELECT id, NULL, 0, (SELECT id FROM sys_user WHERE username='2024007'), '吴九', '寄件登记', DATE_SUB(NOW(), INTERVAL 5 DAY) FROM express_order WHERE order_no='S20261223000001';
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, 0, 1, (SELECT id FROM sys_user WHERE username='admin'), '站长老周', '快递员已上门揽收', DATE_SUB(NOW(), INTERVAL 4 DAY) FROM express_order WHERE order_no='S20261223000001';
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, 1, 2, (SELECT id FROM sys_user WHERE username='admin'), '站长老周', '干线运输发出', DATE_SUB(NOW(), INTERVAL 3 DAY) FROM express_order WHERE order_no='S20261223000001';
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, 2, 3, (SELECT id FROM sys_user WHERE username='admin'), '站长老周', '已送达并由收件人签收', DATE_SUB(NOW(), INTERVAL 2 DAY) FROM express_order WHERE order_no='S20261223000001';

-- O2 张三：登记 -> 揽收 -> 运输
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, NULL, 0, (SELECT id FROM sys_user WHERE username='2024001'), '张三', '寄件登记', DATE_SUB(NOW(), INTERVAL 3 DAY) FROM express_order WHERE order_no='S20261225000001';
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, 0, 1, (SELECT id FROM sys_user WHERE username='admin'), '站长老周', '快递员已上门揽收', DATE_SUB(NOW(), INTERVAL 2 DAY) FROM express_order WHERE order_no='S20261225000001';
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, 1, 2, (SELECT id FROM sys_user WHERE username='admin'), '站长老周', NULL, DATE_SUB(NOW(), INTERVAL 1 DAY) FROM express_order WHERE order_no='S20261225000001';

-- O3 李四：登记 -> 揽收
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, NULL, 0, (SELECT id FROM sys_user WHERE username='2024002'), '李四', '寄件登记', DATE_SUB(NOW(), INTERVAL 2 DAY) FROM express_order WHERE order_no='S20261226000001';
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, 0, 1, (SELECT id FROM sys_user WHERE username='admin'), '站长老周', '快递员已上门揽收', DATE_SUB(NOW(), INTERVAL 1 DAY) FROM express_order WHERE order_no='S20261226000001';

-- O4 王五：登记（运费待录入）
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, NULL, 0, (SELECT id FROM sys_user WHERE username='2024003'), '王五', '寄件登记', NOW() FROM express_order WHERE order_no='S20261228000001';

-- O5 赵六：登记 -> 管理员取消
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, NULL, 0, (SELECT id FROM sys_user WHERE username='2024004'), '赵六', '寄件登记', DATE_SUB(NOW(), INTERVAL 2 DAY) FROM express_order WHERE order_no='S20261226000002';
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, 0, 4, (SELECT id FROM sys_user WHERE username='admin'), '站长老周', '收件地址填写有误', DATE_SUB(NOW(), INTERVAL 1 DAY) FROM express_order WHERE order_no='S20261226000002';

-- O6 孙八：登记 -> 学员取消
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, NULL, 0, (SELECT id FROM sys_user WHERE username='2024006'), '孙八', '寄件登记', DATE_SUB(NOW(), INTERVAL 3 DAY) FROM express_order WHERE order_no='S20261225000002';
INSERT INTO express_status_log (order_id, from_status, to_status, operator_id, operator_name, remark, create_time)
SELECT id, 0, 4, (SELECT id FROM sys_user WHERE username='2024006'), '孙八', '学员主动取消', DATE_SUB(NOW(), INTERVAL 3 DAY) FROM express_order WHERE order_no='S20261225000002';
