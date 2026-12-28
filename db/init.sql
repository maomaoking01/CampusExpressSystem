-- =============================================================
-- 校园快递驿站取件与寄件管理系统 建库建表脚本（MySQL 8.0）
-- 使用方式：
--   "D:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -uroot -p --default-character-set=utf8mb4 < db/init.sql
-- =============================================================

SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS campus_express DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_express;

-- -------------------------------------------------------------
-- 1. 用户表：学员 / 管理员共用
--    学员用学号注册登录；管理员账号 admin 由应用启动时自动预置（密码 123456）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id          BIGINT       AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  username    VARCHAR(32)  NOT NULL COMMENT '登录名：学员=学号，管理员=预置 admin',
  password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 密文）',
  real_name   VARCHAR(32)  NOT NULL COMMENT '姓名',
  phone       VARCHAR(20)  NOT NULL COMMENT '手机号（学员包裹匹配依据）',
  role        VARCHAR(16)  NOT NULL COMMENT '角色：STUDENT / ADMIN',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_username (username)
) ENGINE = InnoDB COMMENT = '用户表';

-- -------------------------------------------------------------
-- 2. 包裹表：入库 + 取件（取件信息直接写回本表，不单独建取件记录表）
--    超期不落库：查询时按 status=0 且入库时间超过 N 天动态判定
-- -------------------------------------------------------------
DROP TABLE IF EXISTS package;
CREATE TABLE package (
  id                  BIGINT      AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  express_no          VARCHAR(32) NOT NULL COMMENT '快递单号',
  company             VARCHAR(32) NOT NULL COMMENT '快递公司',
  receiver_name       VARCHAR(32) NOT NULL COMMENT '收件人姓名',
  receiver_phone      VARCHAR(20) NOT NULL COMMENT '收件人手机号（取件核验手机后4位）',
  receiver_student_no VARCHAR(32) DEFAULT NULL COMMENT '收件人学号（选填，仅检索用）',
  shelf_no            VARCHAR(32) NOT NULL COMMENT '货架号/格口编号',
  pickup_code         CHAR(6)     NOT NULL COMMENT '取件码（6位数字，系统生成，唯一）',
  status              TINYINT     NOT NULL DEFAULT 0 COMMENT '状态：0 待取 / 1 已取',
  in_operator         VARCHAR(32) NOT NULL COMMENT '入库经办人',
  inbound_time        DATETIME    NOT NULL COMMENT '入库时间',
  taken_time          DATETIME    DEFAULT NULL COMMENT '取件时间',
  take_operator       VARCHAR(32) DEFAULT NULL COMMENT '取件经办人',
  is_agent            TINYINT     NOT NULL DEFAULT 0 COMMENT '是否代取：0 否 / 1 是',
  agent_name          VARCHAR(32) DEFAULT NULL COMMENT '代取人姓名',
  agent_phone         VARCHAR(20) DEFAULT NULL COMMENT '代取人手机号',
  agent_relation      VARCHAR(32) DEFAULT NULL COMMENT '代取人与收件人关系（选填）',
  remind_flag         TINYINT     NOT NULL DEFAULT 0 COMMENT '催取标记：0 否 / 1 是',
  create_time         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_express_no (express_no),
  UNIQUE KEY uk_pickup_code (pickup_code),
  KEY idx_receiver_phone (receiver_phone),
  KEY idx_status_inbound (status, inbound_time)
) ENGINE = InnoDB COMMENT = '包裹表';

-- -------------------------------------------------------------
-- 3. 寄件单表：学员登记，管理员录入运费并推进状态
-- -------------------------------------------------------------
DROP TABLE IF EXISTS express_order;
CREATE TABLE express_order (
  id              BIGINT        AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  order_no        VARCHAR(32)   NOT NULL COMMENT '寄件单号：S + 日期 + 随机6位',
  sender_id       BIGINT        NOT NULL COMMENT '寄件学员 id',
  sender_name     VARCHAR(32)   NOT NULL COMMENT '寄件人姓名（登记时快照）',
  sender_phone    VARCHAR(20)   NOT NULL COMMENT '寄件人手机号（登记时快照）',
  receiver_name   VARCHAR(32)   NOT NULL COMMENT '收件人姓名',
  receiver_phone  VARCHAR(20)   NOT NULL COMMENT '收件人手机号',
  receiver_address VARCHAR(200) NOT NULL COMMENT '目的地',
  company         VARCHAR(32)   NOT NULL COMMENT '快递公司',
  weight          DECIMAL(5,2)  NOT NULL COMMENT '重量（kg）',
  freight         DECIMAL(8,2)  DEFAULT NULL COMMENT '运费（管理员录入，元）',
  remark          VARCHAR(200)  DEFAULT NULL COMMENT '备注',
  status          TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0 已登记 / 1 已揽收 / 2 运输中 / 3 已签收 / 4 已取消',
  cancel_reason   VARCHAR(200)  DEFAULT NULL COMMENT '取消原因',
  cancel_time     DATETIME      DEFAULT NULL COMMENT '取消时间',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_sender_id (sender_id),
  KEY idx_status (status),
  KEY idx_create_time (create_time)
) ENGINE = InnoDB COMMENT = '寄件单表';

-- -------------------------------------------------------------
-- 4. 寄件状态流转记录表：每次状态推进写一条，学员端时间线展示
-- -------------------------------------------------------------
DROP TABLE IF EXISTS express_status_log;
CREATE TABLE express_status_log (
  id            BIGINT       AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  order_id      BIGINT       NOT NULL COMMENT '寄件单 id',
  from_status   TINYINT      DEFAULT NULL COMMENT '原状态（登记时为 NULL）',
  to_status     TINYINT      NOT NULL COMMENT '目标状态',
  operator_id   BIGINT       NOT NULL COMMENT '操作人 id',
  operator_name VARCHAR(32)  NOT NULL COMMENT '操作人姓名',
  remark        VARCHAR(200) DEFAULT NULL COMMENT '备注',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '流转时间',
  KEY idx_order_id (order_id)
) ENGINE = InnoDB COMMENT = '寄件状态流转记录表';
