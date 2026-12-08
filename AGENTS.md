# AGENTS.md — NovaCRM 开发契约

本文件是 AI 代理与人类开发者进入本仓库的第一入口。任何改动前先读本文件，再读对应规格与 ADR。

最后核实：2026-12-08（代码、端口、命令、冒烟结果均按当前工作区实测）。

## 1. 项目定位

NovaCRM 是一套可运行、可演示、可二次开发的通用客户关系管理系统（单体应用），覆盖
「线索 → 客户 → 商机 → 合同 → 回款」销售闭环，内置客户 360、六阶段拖拽看板、跟进待办、
Excel 导入导出、RBAC 与「全部/本人」数据范围。

- 不是多租户 SaaS，不含审计日志、消息通知、审批流、工作流引擎。
- 已知交付基线：API 冒烟 49/49 通过（2026-12-08 复跑，见 `docs/verification.md`）。

## 2. 技术栈

| 层 | 实际依赖（来自 `backend/pom.xml`、`frontend/package.json`） |
| --- | --- |
| 后端 | Spring Boot 3.5.3、Spring Security、Spring Validation、Actuator、MyBatis-Plus 3.5.12、JJWT 0.12.6、EasyExcel 4.0.3、Lombok |
| 运行时 | Java 21（`java.version=21`；本机运行 JDK 25，产物按 21 编译）、Maven 3.9+（本机 `D:\apache-maven-3.8.4`） |
| 数据库 | MySQL 8.4（utf8mb4），连接参数经 `db-config.cmd` 或环境变量注入 |
| 前端 | Vue 3.5、TypeScript 5.7、Vite 6、Element Plus 2.9、Pinia 2.3、Vue Router 4、ECharts 5.5、Axios、dayjs |
| 运行形态 | 后端 `:8082`（`SERVER_PORT` 可覆盖），前端 `:5174`（Vite 代理 `/api`、`/actuator` 到 8082） |

## 3. 目录

```
backend/                         Spring Boot 服务
  src/main/java/com/nova/crm/
    common/                      R 统一响应、BizException、GlobalExceptionHandler、PageResult
    config/                      SecurityConfig、MyBatis-Plus 分页、Jackson、时间自动填充
    security/                    JwtUtil、JwtAuthFilter、LoginUser、SecurityUtils（数据范围）
    system/                      登录/改密、用户、角色、权限点目录（PermCatalog）
    crm/controller|service|mapper|entity|excel
                                 客户、联系人、线索、商机、跟进、合同、回款、工作台
    init/DataInitializer.java    4 个演示账号（仅缺失时创建）
  src/main/resources/
    application.yml              端口、数据源、SQL 初始化、JWT、CORS
    db/schema.sql                建表（IF NOT EXISTS）
    db/data.sql                  演示数据（INSERT IGNORE，每次启动执行）
frontend/src/
  api/                           request.ts（统一解包/401 刷新/错误提示）、index.ts（接口集合）
  layout/  views/  router/  stores/  directive/perm.ts  utils/constants.ts
scripts/api-smoke.mjs            49 项 API 冒烟（会自建并清理测试数据）
docs/                            本目录：spec / adr / tasks / verification / screenshots
start-backend.cmd start-frontend.cmd
db-config.sample.cmd             数据库配置模板（复制为 db-config.cmd，勿提交）
```

## 4. 构建 / 启动 / 验证

```bash
# 0) 数据库配置（首次）
cp db-config.sample.cmd db-config.cmd     # 填 DB_HOST / DB_PORT / DB_NAME / DB_USER / DB_PASSWORD
# 也可用环境变量 DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD 直接启动

# 1) 后端打包与启动
cd backend
mvn -DskipTests package
cd ..
start-backend.cmd                          # 或 java -jar backend/target/nova-crm-1.0.0.jar
# 本机 mvn 不在 PATH 时可改用：D:\apache-maven-3.8.4\bin\mvn.cmd -DskipTests package

# 2) 前端
start-frontend.cmd                          # npm run dev -> http://127.0.0.1:5174
# 生产构建：cd frontend && npm run build（产物 frontend/dist，勿提交）

# 3) 验证（后端必须已启动）
node scripts/api-smoke.mjs                  # 期望 TOTAL 49  PASS 49  FAIL 0
curl http://127.0.0.1:8082/actuator/health  # 期望 status UP，db UP
curl -s -o /dev/null -w "%{http_code}" http://127.0.0.1:5174/   # 期望 200
```

- 冒烟脚本会创建并删除客户/线索/商机/合同/回款等测试数据，断言基于演示基线数量，依赖演示库。
- 前端无 `test` 脚本、后端无 `src/test`，当前没有单元/集成测试（见 `docs/verification.md` 已知边界）。

演示账号（`DataInitializer` 仅在用户缺失时创建，密码均为 `admin123`）：

| 账号 | 角色 | 数据范围 |
| --- | --- | --- |
| `admin` | 超级管理员（内置角色 id=1，不可改/删） | 全部 |
| `manager` | 销售经理 | 全部 |
| `suwanqing` / `zhouzimo` | 销售顾问 | 仅本人 |

## 5. 核心模块与不变量

- **认证**：`POST /api/auth/login` 返回 access（720 分钟）+ refresh（7 天）；`/api/auth/refresh` 换新 access；`/api/auth/logout` 为空实现。JWT 为无状态 HMAC（实测头 `HS512`），payload 携带 `scope` 与空格分隔的 `perms`。
- **RBAC**：用户 `role_id` 单角色；角色 `perms` 为空格分隔权限码；`code=admin` 的角色直接获得 `PermCatalog` 全部 41 个权限点。每个接口用 `@PreAuthorize("hasAuthority('...')")` 显式声明，禁止只靠前端隐藏。
- **数据范围**：`data_scope=1` 全部、`4` 仅本人（缺省按 4）。列表查询追加 `owner_id = 当前用户`；详情/写操作经 `SecurityUtils.ensureOwner` 校验；全部范围可指派负责人，仅本人范围强制归属自己。合同/回款/联系人/跟进跟随客户或合同归属。
- **客户**：级别 A/B/C，状态 1 合作中 / 2 已流失，逻辑删除 `deleted`；存在关联合同时禁止删除。客户 360 详情页在查询时聚合联系人、跟进、商机、合同（无物化宽表）。
- **线索**：状态 1 新建 / 2 跟进中 / 3 已转化 / 4 已丢弃。转化（`POST /api/leads/{id}/convert`）可新建客户（含主联系人）或绑定已有客户；已转化/已丢弃禁止再次转化；未做查重。
- **商机**：阶段 1..6 定长整数；赢率由服务端按阶段派生 20/40/60/80/100/0；阶段 5/6 自动写 `close_date`，回到 1..4 清空。看板接口按阶段升序、金额降序取前 500 条，前端按阶段分组渲染。
- **跟进**：类型 1 电话 / 2 拜访 / 3 微信 / 4 邮件 / 5 会议；`next_time` 驱动待办（`/api/followups/agenda` 默认 7 天，页面传 14 天）。
- **合同**：编号 `HT-yyyyMMdd-四位随机`，冲突重试 20 次；状态 1 草稿 / 2 待签署 / 3 执行中 / 4 已完成 / 5 已作废；存在回款计划时禁止删除。
- **回款**：状态 1 待回款 / 2 已回款；`POST /api/payments/{id}/paid` 幂等置为已回款并补 `pay_date`；逾期 = 状态 1 且 `plan_date < 今天`。
- **工作台**：KPI、阶段漏斗、近 6 个月趋势、来源分布、销售排行、待办与最近跟进；所有 SQL 按数据范围传 `ownerId`。
- **Excel**：导入逐行校验（空名称、重名、非法级别），单次 ≤2000 行、仅返回前 10 条错误、导入归属当前用户；导出按筛选条件、≤5000 行。

## 6. 代码约定

后端：

- 分层固定：`controller → mapper / service`，业务校验在 controller/service，事务边界在 service；简单 CRUD 直接用 MyBatis-Plus。
- 统一返回 `R<T>{code,msg,data}`，成功 `code=200`；业务异常抛 `BizException`（默认 code 500，HTTP 仍为 200）；鉴权失败由 Security 处理器返回 HTTP 401/403 + 同结构 JSON。
- 请求/响应直接用实体 + 少量内部 DTO；禁止把口令、口令哈希返回给前端。
- 分页统一 `page/size`，MyBatis-Plus 全局上限 500；时间字段由 `MetaHandler` 自动填充。
- 权限改动必须同步：后端 `@PreAuthorize`、`PermCatalog`、`sys_role.perms` 种子、前端路由 `meta.perm` 与 `v-perm`。

前端：

- `<script setup>` + TypeScript；请求一律走 `src/api/request.ts`（已统一解包、401 自动刷新、403 提示），禁止裸 axios。
- 权限展示用 `v-perm` 或 `store.hasPerm()`，不得在前端硬编码角色判断。
- 业务枚举集中在 `src/utils/constants.ts`（STAGES、LEAD_STATUS、CONTRACT_STATUS 等），新增状态先改常量再改页面。
- 样式沿用 `src/style.css` 变量与 `.card/.toolbar` 结构，保持窄屏可用。

数据库：

- 仅允许加法式变更；`schema.sql` 用 `CREATE TABLE IF NOT EXISTS`，`data.sql` 用 `INSERT IGNORE`，两者每次启动都会执行。
- 所有业务表有 `deleted` 逻辑删除位与 `create_time/update_time`；无外键约束，关联完整性由代码保证。
- JDBC URL 必须 `characterEncoding=UTF-8`（不能写 utf8mb4）、`serverTimezone=Asia/Shanghai`。

## 7. 生产注意

1. 必须替换 `JWT_SECRET`（≥64 字节，否则 HS512 密钥强度不足）与全部演示账号口令；`admin/admin123` 等仅用于演示。
2. `spring.sql.init.mode=always` 会在每次启动执行 `data.sql`：生产环境应关闭 SQL 初始化，或确认种子数据幂等且不会被业务误删后重建。
3. JWT 无黑名单/吊销：改密、停用、调角色都不会使已签发 token 立即失效，最长 12 小时窗口；如需即时失效须引入 token 版本号或黑名单。
4. 无审计日志、无操作留痕、无限流/登录锁定；合规场景需在网关或应用层补齐。
5. CORS 白名单写死为 `localhost:5174 / 127.0.0.1:5174 / localhost:4174`，上线改为正式域名。
6. Actuator 暴露 `health,info` 且 `health` 详情公开（含数据库连通性），公网部署应限制路径。
7. 前端为静态资源，生产建议 Nginx 托管并反代 `/api`，启用 HTTPS；单机部署无会话共享，扩展多实例前需先解决 token 与并发写问题。
8. 数据备份与恢复由外部负责；`deleted=1` 无恢复界面，误删需人工修库。
9. 时间统一东八区；跨时区部署需同步 JVM、MySQL、前端展示时区。

## 8. 文档索引

| 文档 | 内容 |
| --- | --- |
| `docs/spec/P0.md` | P0 范围、角色场景、验收标准、非功能要求 |
| `docs/adr/0001-customer-360-and-lead-conversion.md` | 客户 360 聚合与线索转化模型 |
| `docs/adr/0002-opportunity-six-stage-board.md` | 六阶段商机看板与拖拽推进 |
| `docs/adr/0003-rbac-and-data-scope.md` | RBAC 权限点与数据范围 |
| `docs/tasks/P0.md` | 模块任务表与验证方式 |
| `docs/verification.md` | 构建、49 项冒烟、浏览器验证与已知边界 |
| `docs/AI_NATIVE.md` | AI-native 开发闭环、工具链、人工介入点 |
| `docs/screenshots/` | 工作台、客户、客户 360、商机、合同、回款、用户、登录截图 |
| `README.md` | 对外介绍与快速开始 |