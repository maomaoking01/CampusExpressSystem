# CampusExpressSystem — 校园快递驿站取件与寄件管理系统

学校 Web 应用开发课程小组项目（5 人）。面向校园快递驿站，覆盖**包裹入库 → 取件码与取件核验（含代取）**、**寄件登记 → 状态流转跟踪**、**统计看板与学员管理**等业务流程。

## 技术栈

| 层 | 选型 |
|---|---|
| 后端 | Java 17 · Spring Boot 3.3.13 · MyBatis-Plus 3.5.5（spring-boot3-starter） |
| 数据库 | MySQL 8.0（库名 `campus_express`，utf8mb4） |
| 登录态 | HttpSession + 拦截器（`/api/admin/**` 仅管理员，`/api/student/**` 仅学员） |
| 密码 | BCrypt（spring-security-crypto，仅加密工具不引整套 Security） |
| 前端 | Vue 3 + Element Plus + Axios（静态资源内置在 `static/lib/`，**无需 Node/npm 构建**） |

## 快速开始

1. 环境要求：JDK 17+、MySQL 8.0。
2. 建库建表（自动创建 `campus_express` 库与 4 张表）：

   ```bash
   mysql -uroot -p < src/main/resources/db/init.sql
   ```

3. 数据库连接在 `src/main/resources/application.yml`，支持环境变量覆盖（`DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASSWORD`），默认 `localhost:3306` + `root/123456`；服务端口为 **8081**。
4. 启动：IDEA 直接运行 `CampusExpressApplication`，或命令行：

   ```bash
   mvn spring-boot:run
   ```

5. 访问：<http://localhost:8081/login.html>

## 演示账号

| 角色 | 账号 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | `admin` | `123456` | 应用首次启动时自动预置 |
| 学员 | 自行注册 | — | 登录页「注册」页签，用学号 + 密码 + 姓名 + 手机号注册 |

> 演示提示：学员**按注册手机号**匹配自己的包裹，因此入库时填写的「收件人手机号」要与学员注册的手机号一致，学员才能在「我的待取包裹」中看到取件码。

## 功能与页面

### 学员端（`/student/...`）

| 页面 | 文件 | 功能 |
|---|---|---|
| 我的待取包裹 | `index.html` | 取件码卡片展示、超期/催取提示、关键字筛选 |
| 已取记录 | `taken.html` | 取件方式（本人/代取）、代取人、取件时间、经办人 |
| 寄件登记 | `express-new.html` | 收件人/目的地/快递公司/重量/备注，运费由驿站录入 |
| 我的寄件 | `express.html` | 状态标签 + **状态流转时间线**，可查看详情、取消（仅「已登记」） |
| 个人信息 | `profile.html` | 修改姓名/手机号/密码 |

### 管理端（`/admin/...`）

| 页面 | 文件 | 功能 |
|---|---|---|
| 包裹入库 | `inbound.html` | 快递单号查重、自动生成 6 位取件码、最近入库记录 |
| 取件核验 | `pickup.html` | 取件码 + 手机号后 4 位校验、本人/代取切换与代取人录入、防重复取件 |
| 包裹查询 | `packages.html` | 单号/手机号/姓名/取件码/状态/日期区间多条件查询、超期筛选、催取标记 |
| 寄件管理 | `express.html` | 录入运费、按序推进状态（已登记→已揽收→运输中→已签收）、取消寄件 |
| 统计看板 | `index.html` | 今日入库/取件/寄件、当前待取、滞留件、学员数 |
| 学员列表 | `students.html` | 学号/姓名/手机号搜索、待取件数与寄件单数统计 |

## 业务口径摘要

- 单站点、单校区；角色只有**学员**与**管理员**。
- 取件凭证 = 系统 6 位取件码 + 收件人手机号后 4 位；**允许代取**（核验仍以收件人凭证为准，补录代取人姓名/手机号/关系）。
- 寄件仅内部登记：不在线支付、不对接快递公司 API；运费由工作人员录入。
- 寄件状态由管理端推进并写入流转记录（状态/时间/操作人/备注），学员端随时查看时间线；`已签收`、`已取消` 为终态。
- 超期判定：待取且入库超过 `campus.express.overdue-days`（默认 3 天）天，查询时动态计算；另有手动「催取标记」。
- 不做：多站点、短信/微信通知、扫码硬件、在线支付、快递公司对接、复杂权限、操作审计、数据大屏、数据导出、面单打印。

## 数据库表（4 张）

`sys_user` 用户（学员/管理员共用）· `package` 包裹（入库+取件）· `express_order` 寄件单 · `express_status_log` 寄件状态流转记录，详见 `src/main/resources/db/init.sql`。

## 目录结构

```
src/main/java/com/campus/express/
├── CampusExpressApplication.java   # 启动类
├── common/      # Result 统一响应、PageResult 分页、异常、角色/状态常量
├── config/      # MyBatis-Plus 分页插件、拦截器注册、密码加密、管理员预置
├── interceptor/ # 登录与角色拦截
├── controller/  # auth / student / admin 三组接口
├── service/impl # 业务逻辑
├── mapper/      # MyBatis-Plus Mapper
├── entity/      # 4 张表实体
├── dto/         # 请求对象
└── vo/          # 响应对象
src/main/resources/
├── application.yml       # 数据源（环境变量占位）、超期天数配置
├── db/init.sql           # 建库建表脚本
└── static/               # 前端页面与 Vue/Element Plus 本地库（lib/）
```

## 小组分工（按业务模块垂直切分）

| 成员 | 负责模块 |
|---|---|
| B | 注册登录、我的待取包裹（取件码）、已取记录 |
| C | 寄件登记、我的寄件（状态时间线） |
| D | 包裹入库、取件核验（本人/代取）、包裹查询 |
| E | 寄件管理（运费/推进/取消）、统计看板、学员列表 |
| A | 需求与演示材料（PPT/视频/计划书），开发侧「个人信息」页 |

## 统一接口约定

响应结构 `{ code, message, data }`：`code = 0` 成功，`401` 未登录，`403` 角色无权限，`400` 业务错误，`500` 系统异常；分页结构 `{ total, pageNum, pageSize, records }`。
