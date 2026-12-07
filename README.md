<div align="center">

# NovaCRM

**现代化客户关系管理系统 · Modern CRM Platform**

Spring Boot 3 · Vue 3 · Element Plus · MySQL 8 · ECharts

[![Java](https://img.shields.io/badge/Java-21-4f46e5?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6db33f?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.5-42b883?logo=vuedotjs&logoColor=white)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.4-4479a1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-22d3ee)](LICENSE)

</div>

---

## 项目简介

NovaCRM 是一套开箱即用的通用客户关系管理系统，覆盖「线索 → 客户 → 商机 → 合同 → 回款」完整销售闭环，内置团队权限与数据隔离、可视化经营看板、Excel 导入导出。

界面采用现代 SaaS 风格设计：深色品牌侧边栏、渐变数据卡片、拖拽式商机看板、响应式布局。

![工作台](docs/screenshots/dashboard.png)

## 界面预览

| 客户管理 | 商机管道 |
| --- | --- |
| ![客户管理](docs/screenshots/customers.png) | ![商机管道](docs/screenshots/opportunities.png) |

| 客户 360 | 回款管理 |
| --- | --- |
| ![客户详情](docs/screenshots/customer-detail.png) | ![回款管理](docs/screenshots/payments.png) |

## 功能特性

### 客户经营
- **客户 360**：客户档案、分级（A/B/C）、来源、区域、标签、归属销售，详情页聚合联系人 / 跟进 / 商机 / 合同
- **联系人**：主联系人标记、职位、电话、邮箱、微信
- **线索池**：状态流转（新建 / 跟进中 / 已转化 / 已丢弃），一键转化为客户并自动建档联系人

### 销售管理
- **商机管道**：六阶段看板（初步接洽 → 需求确认 → 方案报价 → 商务谈判 → 赢单 / 输单），支持拖拽推进阶段，赢率自动计算
- **跟进记录**：电话 / 拜访 / 微信 / 邮件 / 会议五类触达，支持设置下次跟进时间，客户与线索双维度跟进
- **待办日程**：未来 14 天跟进计划聚合展示

### 合同与回款
- **合同管理**：合同编号自动生成、履约周期、状态流转（草稿 / 待签署 / 执行中 / 已完成 / 已作废）
- **回款管理**：回款计划、逾期预警、一键标记回款，合同详情内查看回款进度
- **工作台**：客户与线索规模、在途商机、赢单率、本月回款、商机阶段分布、6 个月趋势、客户来源分布、销售排行榜、待办跟进

### 平台能力
- **认证授权**：JWT 无状态登录（Access + Refresh），按钮级权限控制
- **RBAC**：用户 / 角色 / 权限点三级模型，支持「全部数据」与「仅本人数据」两种数据范围
- **Excel**：客户批量导入（逐行校验、错误报告）、按筛选条件导出
- **通用**：个人改密、逻辑删除、参数校验、统一异常与响应结构

## 技术栈

| 层 | 技术 |
| --- | --- |
| 前端 | Vue 3.5、TypeScript、Vite 6、Element Plus 2.9、Pinia、Vue Router 4、ECharts 5、Axios |
| 后端 | Spring Boot 3.5、Spring Security、MyBatis-Plus 3.5、JJWT 0.12、EasyExcel 4 |
| 数据库 | MySQL 8（utf8mb4） |
| 构建 | Maven 3.9、Node 18+ |

## 快速开始

### 1. 环境要求

- JDK 21+
- Maven 3.9+
- Node.js 18+
- MySQL 8+

### 2. 配置数据库

项目启动时会自动创建数据库与表结构（`createDatabaseIfNotExist=true`），并写入演示数据。

```bash
cp db-config.sample.cmd db-config.cmd
# 修改 db-config.cmd 中的 DB_HOST / DB_USER / DB_PASSWORD
```

或直接通过环境变量启动后端：

```bash
set DB_HOST=127.0.0.1
set DB_PASSWORD=your-password
```

### 3. 启动后端（端口 8082）

```bash
cd backend
mvn -DskipTests package
cd ..
start-backend.cmd
```

或手动：

```bash
java -jar backend/target/nova-crm-1.0.0.jar
```

### 4. 启动前端（端口 5174）

```bash
start-frontend.cmd
```

打开 <http://127.0.0.1:5174>

### 5. 演示账号

| 账号 | 密码 | 角色 | 数据范围 |
| --- | --- | --- | --- |
| `admin` | `admin123` | 超级管理员 | 全部数据 |
| `manager` | `admin123` | 销售经理 | 全部数据 |
| `suwanqing` | `admin123` | 销售顾问 | 仅本人数据 |
| `zhouzimo` | `admin123` | 销售顾问 | 仅本人数据 |

> 演示数据包含 14 家客户、16 位联系人、10 条线索、14 个商机、6 份合同与回款计划，日期基于当前时间生成，图表开箱即有数据。

## 项目结构

```
nova-crm
├─ backend/                         Spring Boot 服务
│  └─ src/main/java/com/nova/crm
│     ├─ config/                    安全、跨域、MyBatis-Plus、Jackson 配置
│     ├─ security/                  JWT 过滤器与登录上下文
│     ├─ system/                    用户 / 角色 / 权限
│     ├─ crm/                       客户、联系人、线索、商机、跟进、合同、回款
│     └─ init/                      初始化账号
├─ frontend/                        Vue 3 单页应用
│  └─ src
│     ├─ api/                       Axios 封装与接口定义
│     ├─ layout/                    侧边栏 + 顶部栏布局
│     ├─ views/                     工作台与各业务页面
│     ├─ components/                ECharts 封装
│     └─ utils/                     常量与格式化
├─ docs/screenshots/                README 截图
├─ db-config.sample.cmd             数据库配置模板
├─ start-backend.cmd                后端启动脚本
└─ start-frontend.cmd               前端启动脚本
```

## 权限点

| 模块 | 权限编码 |
| --- | --- |
| 工作台 | `crm:dashboard:view` |
| 客户 | `crm:customer:list/add/edit/delete/import/export` |
| 联系人 | `crm:contact:list/add/edit/delete` |
| 线索 | `crm:lead:list/add/edit/delete/convert` |
| 商机 | `crm:opportunity:list/add/edit/delete` |
| 跟进 | `crm:followup:list/add/edit/delete` |
| 合同 | `crm:contract:list/add/edit/delete` |
| 回款 | `crm:payment:list/add/edit/delete` |
| 系统 | `system:user:*`、`system:role:*` |

数据范围由角色字段 `data_scope` 控制：`1` 全部数据，`4` 仅本人数据。销售顾问仅能查看与操作自己负责的客户、商机、合同与回款。

## 主要接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/login` | 账号登录，返回 Access / Refresh Token |
| GET | `/api/auth/me` | 当前用户、角色与权限点 |
| GET | `/api/dashboard/overview` | 工作台 KPI、阶段分布、趋势、排行、待办 |
| GET/POST/PUT/DELETE | `/api/customers` | 客户 CRUD、筛选分页 |
| POST | `/api/customers/import` | Excel 导入客户 |
| GET | `/api/customers/export` | 按条件导出客户 |
| POST | `/api/leads/{id}/convert` | 线索转客户 |
| PATCH | `/api/opportunities/{id}/stage` | 拖拽推进商机阶段 |
| GET | `/api/followups/agenda` | 待办日程 |
| POST | `/api/payments/{id}/paid` | 标记回款 |

## 测试

后端启动后，可执行 API 冒烟测试（会创建并自动清理测试数据）：

```bash
node scripts/api-smoke.mjs
```

覆盖登录鉴权、客户 / 联系人 / 线索 / 商机 / 跟进 / 合同 / 回款、Excel 导入导出、数据隔离与权限拦截，共 49 项断言。

## 安全提示

- 生产部署前请修改 `JWT_SECRET` 与数据库口令，并更换演示账号密码
- 建议通过 Nginx 反向代理前端静态资源并转发 `/api` 到后端
- 本项目为通用 CRM 业务骨架，未包含审计日志、消息通知、多租户等扩展能力

## License

[MIT](LICENSE)