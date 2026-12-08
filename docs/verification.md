# 验证记录

核实日期：2026-12-08。环境：Windows 10.0.26300 x64，JDK 25.0.2（产物目标 21），
Node v24.15.0，npm 11.12.1；后端 `127.0.0.1:8082`，前端 `127.0.0.1:5174`。

## 1. 构建

命令（README 与启动脚本口径）：

```bash
cd backend && mvn -DskipTests package      # 产物 backend/target/nova-crm-1.0.0.jar
cd frontend && npm install && npm run build # 产物 frontend/dist
```

本次结果：

| 项 | 结果 |
| --- | --- |
| 后端产物 | 已存在：`backend/target/nova-crm-1.0.0.jar`，59,713,930 字节，2026-12-07 22:24 |
| 前端产物 | 已存在：`frontend/dist/index.html` + `assets/`，2026-12-07 22:29 |
| 本次重新打包 | 未执行（为保持构建产物原状）；运行时验证见下节，构建命令按上述执行即可 |
| Maven | 本机 `mvn` 不在 PATH；本地可用 `D:\apache-maven-3.8.4\bin\mvn.cmd`（README 建议 3.9+，未复验打包） |
| Java | `java -version` → OpenJDK 25.0.2；`pom.xml` 编译目标 21 |

## 2. 服务启动

| 检查 | 命令 | 结果 |
| --- | --- | --- |
| 后端进程 | `netstat -ano \| grep :8082` | LISTENING（PID 9448） |
| 前端进程 | `netstat -ano \| grep :5174` | LISTENING（PID 12460 / 21320） |
| 健康检查 | `curl -s http://127.0.0.1:8082/actuator/health` | HTTP 200，`status=UP`，`db=UP`（MySQL），`diskSpace=UP` |
| 前端首页 | `curl -s -o /dev/null -w "%{http_code}" http://127.0.0.1:5174/` | 200，`text/html` |
| Vite 代理登录 | `curl -s -X POST http://127.0.0.1:5174/api/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}'` | HTTP 200，返回 `code=200` 与 `accessToken` |

后端启动日志（`backend-run.log`，2026-12-08 11:14）：Tomcat 8082 启动，`Started CrmApplication in 3.113 seconds`。

## 3. 49 项 API 冒烟

```bash
node scripts/api-smoke.mjs
```

本次输出（2026-12-08 复跑）：

```
TOTAL 49  PASS 49  FAIL 0
```

覆盖范围（按脚本分段）：

| 分段 | 断言要点 |
| --- | --- |
| 认证 | admin 登录、`/auth/me`、权限点 ≥40、错误口令被拒 |
| 工作台 | 客户总数 ≥14、漏斗 ≥3 段、6 个月趋势、待办与最近跟进结构 |
| 客户 | 分页、负责人回填、下拉选项、新增、详情、编辑、编辑生效 |
| Excel | 导出 xlsx（>1KB、spreadsheet 类型）、导入重复数据进入失败明细 |
| 联系人 | 分页、新增、删除 |
| 线索 | 分页、新增、转化生成客户、转化后状态=3 |
| 商机 | 看板 ≥14 条、PATCH 阶段推进、推进后阶段生效 |
| 跟进 | 待办日程、新增、删除 |
| 合同 | 分页、新增（编号自动生成）、下拉、删除 |
| 回款 | 统计、新增计划、标记回款、状态=2 |
| 系统 | 用户/角色列表、权限点目录、用户与角色增删 |
| 权限与隔离 | 销售登录、无 `system:*` 权限、仅本人客户（sales=5 / all=14）、访问系统接口 403 |

说明：冒烟会创建并删除测试客户/线索/商机/合同/回款，依赖演示基线数据；断言使用 `>=`，
重复执行安全。会在开发库留下自增 ID 空洞，不影响结果。

## 4. 浏览器验证

自动化浏览器用例：无（仓库未包含 Playwright/Cypress，待确认是否引入）。
本次以 HTTP 探活 + 手工主路径走查 + 既有截图核对：

```bash
# 前端可访问
curl -s -o /dev/null -w "%{http_code}" http://127.0.0.1:5174/
# 经前端代理完成登录（等价浏览器登录请求）
curl -s -X POST http://127.0.0.1:5174/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

手工走查清单（各页面主路径）：

| 页面 | 路径 | 检查点 | 留证 |
| --- | --- | --- | --- |
| 登录 | `/login` | 演示账号一键填充、登录跳转工作台 | `docs/screenshots/login.png` |
| 工作台 | `/dashboard` | KPI 卡片、漏斗、6 个月趋势、来源分布、排行、待办 | `dashboard.png` |
| 客户 | `/customers` | 筛选、分页、新增/编辑、导入导出按钮权限 | `customers.png` |
| 客户 360 | `/customers/1` | 跟进时间线、联系人、商机、合同四页签 | `customer-detail.png` |
| 商机 | `/opportunities` | 看板/列表切换、拖拽换列、赢单/输单、负责人筛选 | `opportunities.png` |
| 合同 | `/contracts` | 编号自动生成、状态标签、关联客户 | `contracts.png` |
| 回款 | `/payments` | 逾期高亮、标记回款、统计卡 | `payments.png` |
| 用户/角色 | `/system/users`、`/system/roles` | 仅管理员可见、权限点勾选 | `users.png` |
| 越权路由 | 销售账号访问 `/system/users` | 提示无权限并回工作台 | 无截图 |

截图生成于 2026-12-07（8 张，`docs/screenshots/`）。

## 5. 已知边界

1. **JWT 无黑名单**：`POST /api/auth/logout` 为空实现，仅前端清理 token；改密、停用、调角色不会使已签发
   access token 立即失效，最长 720 分钟窗口。权限点与数据范围随 token 快照，变更后需重新登录才生效。
2. **单机无审计**：无操作日志、登录历史、字段变更留痕；导出、删除、改归属均不可追溯。
3. **无自动化测试与 CI**：无后端单元/集成测试、无前端测试脚本、无流水线；质量门禁仅 49 项冒烟 + 人工走查。
4. **无登录风控**：无限流、无失败锁定、无验证码；演示口令 `admin123` 必须在上线前替换。
5. **错误响应语义**：业务异常返回 HTTP 200 + `{code:500|400,...}`；仅鉴权失败返回 HTTP 401/403。
   依赖 HTTP 状态码做监控时需同时解析 body。
6. **启动即写种子**：`spring.sql.init.mode=always` 每次启动执行 `schema.sql`/`data.sql`
   （`CREATE TABLE IF NOT EXISTS` + `INSERT IGNORE`）；改动种子不会覆盖已有行，删除的演示行会复活。
   生产应关闭 SQL 初始化。
7. **容量上限**：普通分页 500、商机看板 500、客户导出 5000、导入单次 2000 行且仅回显前 10 条错误。
8. **数据一致性**：全库无外键；逻辑删除无恢复界面；线索转化不可撤销；客户删除不级联联系人/跟进。
9. **并发**：商机拖拽为最后写入获胜，无乐观锁；看板金额汇总在前端计算。
10. **部署面**：Actuator 仅暴露 `health,info` 但 health 详情公开；CORS 白名单写死本地地址；
    无 HTTPS、无限流、无多实例会话方案；前端为静态产物，生产建议 Nginx 托管 + 反代 `/api`。
11. **Maven 环境**：当前 shell 无 `mvn`，需用 `D:\apache-maven-3.8.4\bin\mvn.cmd` 或安装 3.9+；
    本次未重新打包，产物时间戳见第 1 节。
12. **浏览器矩阵与性能**：仅本机 Chrome/Edge 级别人工验证，未做 P95、并发与跨浏览器测试（待确认）。