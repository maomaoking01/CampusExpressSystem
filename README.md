# CampusExpressSystem — 校园快递驿站取件与寄件管理系统

学校 Web 应用开发课程小组项目（5 人）。面向校园快递驿站，覆盖**包裹入库 → 取件码与取件核验（含代取）**、**寄件登记 → 状态流转跟踪**、**统计看板与学员管理**等业务流程。

## 技术栈

| 层 | 选型 |
|---|---|
| 后端 | Java 17 · Spring Boot 3.3.13 · MyBatis-Plus 3.5.5（spring-boot3-starter）· **war 打包** |
| 页面 | **JSP**（`/WEB-INF/views/`，Jasper 编译 + JSTL/EL），深色侧边栏扁平风格，原生 fetch 调用 JSON 接口 |
| 数据库 | MySQL 8.0（库名 `campus_express`，utf8mb4） |
| 登录态 | HttpSession；接口层拦截器（`AuthInterceptor`）+ 页面层守卫（`PageGuardInterceptor`，未登录重定向登录页） |
| 密码 | BCrypt（spring-security-crypto，仅加密工具不引整套 Security） |

> 页面数据通过 `fetch` 调用 `/api/**` 的统一 JSON 接口（`{ code, message, data }`），JSP 负责页面骨架与侧边栏（EL 读取 Session 中的登录用户）。

## 快速开始

1. 环境要求：JDK 17+、MySQL 8.0。
2. 建库建表（自动创建 `campus_express` 库与 4 张表）：

   ```bash
   mysql -uroot -p --default-character-set=utf8mb4 < db/init.sql
   ```

   可选：灌入演示数据（会**清空**并重写全部业务数据，含学员/管理员/包裹/寄件单）：

   ```bash
   mysql -uroot -p --default-character-set=utf8mb4 < db/demo-data.sql
   ```

3. 数据库连接在 `src/main/resources/application.yml`，支持环境变量覆盖（`DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASSWORD`），默认 `localhost:3306` + `root/123456`；服务端口为 **8081**。
4. 启动（JSP 页面推荐以下两种方式，勿用 `java -jar` 跑 jar）：

   ```bash
   # IDEA：直接运行 CampusExpressApplication 主类
   mvn spring-boot:run
   # 或打包可执行 war：mvn package 后 java -jar target/campus-express-1.0.0.war
   ```

5. 访问：<http://localhost:8081/login>

## 演示账号

| 角色 | 账号 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | `admin` | `123456` | 应用首次启动自动预置（或由 demo-data.sql 写入） |
| 演示学员 | `2024001` ~ `2024008` | `123456` | 由 demo-data.sql 写入（张三/李四/王五/赵六/钱七/孙八/吴九/郑十） |

> 演示提示：学员**按注册手机号**匹配自己的包裹，入库时填写的「收件人手机号」要与学员注册手机号一致，学员才能在「我的待取包裹」中看到取件码。

## 功能与页面（JSP）

### 学员端（`/student/...`）

| 路由 | 页面 | 功能 |
|---|---|---|
| `/student` | 我的待取包裹 | 取件码卡片、超期/催取提示、关键字筛选 |
| `/student/taken` | 已取记录 | 取件方式（本人/代取）、代取人、取件时间、经办人 |
| `/student/express-new` | 寄件登记 | 收件人/目的地/快递公司/重量/备注，运费由驿站录入 |
| `/student/express` | 我的寄件 | 状态标签 + **状态流转时间线**，可查看详情、取消（仅「已登记」） |
| `/student/profile` | 个人信息 | 修改姓名/手机号/密码 |

### 管理端（`/admin/...`）

| 路由 | 页面 | 功能 |
|---|---|---|
| `/admin` | 数据看板 | 今日入库/取件/寄件、当前待取、滞留件、学员数 + 快捷入口 |
| `/admin/inbound` | 包裹入库 | 快递单号查重、自动生成 6 位取件码、最近入库记录 |
| `/admin/pickup` | 取件核验 | 取件码 + 手机号后 4 位校验、本人/代取切换与代取人录入、防重复取件 |
| `/admin/packages` | 包裹查询 | 单号/手机号/姓名/取件码/状态/日期区间多条件查询、超期筛选、催取标记 |
| `/admin/express` | 寄件管理 | 录入运费、按序推进状态（已登记→已揽收→运输中→已签收）、取消寄件 |
| `/admin/students` | 学员列表 | 学号/姓名/手机号搜索、待取件数与寄件单数统计 |

## 业务口径摘要

- 单站点、单校区；角色只有**学员**与**管理员**。
- 取件凭证 = 系统 6 位取件码 + 收件人手机号后 4 位；**允许代取**（核验仍以收件人凭证为准，补录代取人姓名/手机号/关系）。
- 寄件仅内部登记：不在线支付、不对接快递公司 API；运费由工作人员录入。
- 寄件状态由管理端推进并写入流转记录（状态/时间/操作人/备注），学员端随时查看时间线；`已签收`、`已取消` 为终态。
- 超期判定：待取且入库超过 `campus.express.overdue-days`（默认 3 天）天，查询时动态计算；另有手动「催取标记」。
- 不做：多站点、短信/微信通知、扫码硬件、在线支付、快递公司对接、复杂权限、操作审计、数据大屏、数据导出、面单打印。

## 数据库表（4 张）

`sys_user` 用户（学员/管理员共用）· `package` 包裹（入库+取件）· `express_order` 寄件单 · `express_status_log` 寄件状态流转记录，详见 `db/init.sql`。

## 目录结构

```
db/
├── init.sql                # 建库建表脚本（MySQL 8.0）
└── demo-data.sql           # 演示数据（清空重灌）
src/main/java/com/campus/express/
├── CampusExpressApplication.java   # 启动类
├── common/      # Result 统一响应、PageResult 分页、异常、角色/状态常量
├── config/      # MyBatis-Plus 分页插件、拦截器注册、密码加密、管理员预置
├── interceptor/ # AuthInterceptor（/api/** JSON 接口）、PageGuardInterceptor（页面重定向）
├── controller/  # PageController 页面路由 + auth/student/admin 三组 JSON 接口
├── service/impl # 业务逻辑
├── mapper/      # MyBatis-Plus Mapper
├── entity/      # 4 张表实体
├── dto/         # 请求对象
└── vo/          # 响应对象
src/main/webapp/WEB-INF/views/
├── login.jsp               # 登录/注册页
├── admin/*.jsp             # 管理端 6 页（深色侧边栏扁平风）
├── student/*.jsp           # 学员端 5 页
└── jspf/*.jsp              # 侧边栏公共片段（EL 读取 Session 登录用户）
src/main/resources/
├── application.yml         # JSP 视图前缀、数据源（环境变量占位）、超期天数
└── static/css|js           # app.css 全站样式、api.js（fetch 封装/toast/弹窗/分页）
```

## 小组分工（按业务模块垂直切分）

| 成员 | 负责模块 |
|---|---|
| B | 注册登录、我的待取包裹（取件码）、已取记录 |
| C | 寄件登记、我的寄件（状态时间线） |
| D | 包裹入库、取件核验（本人/代取）、包裹查询 |
| E | 寄件管理（运费/推进/取消）、数据看板、学员列表 |
| A | 需求与演示材料（PPT/视频/计划书），开发侧「个人信息」页 |

## 统一接口约定

响应结构 `{ code, message, data }`：`code = 0` 成功，`401` 未登录，`403` 角色无权限，`400` 业务错误，`500` 系统异常；分页结构 `{ total, pageNum, pageSize, records }`。
