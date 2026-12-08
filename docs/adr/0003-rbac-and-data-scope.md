# ADR-0003 RBAC 与数据范围（全部/本人）

- 状态：已采纳（实现于 2026-12-07，2026-12-08 补记）
- 关联：`docs/spec/P0.md` AC-01..04，`SecurityConfig.java`、`JwtUtil.java`、`SecurityUtils.java`、
  `PermCatalog.java`、`sys_role` / `sys_user` 表

## 背景

CRM 的核心矛盾是「共享客户资源」与「防止销售互抢/互看」。需要同时解决：

1. 功能权限（能不能进这个页面、能不能按这个按钮）。
2. 数据权限（能看到哪些行：全部还是仅本人）。
3. 权限变更后的生效时效与安全边界。

## 决策

### 1. 用户-角色-权限点三级，单角色

- `sys_user.role_id` 指向 `sys_role`，一个用户一个角色，不引入用户-角色多对多。
- 权限码为字符串（如 `crm:customer:edit`），存在 `sys_role.perms`，空格分隔；
  集中目录 `PermCatalog` 定义 9 组 41 个权限点，供角色配置页展示。
- `sys_role.code = 'admin'` 为内置超级角色：登录时直接授予 `PermCatalog.allCodes()`，
  不依赖 `perms` 字段；角色 id=1 禁止修改与删除。
- 每个接口在方法级声明 `@PreAuthorize("hasAuthority('<code>')")`；新增接口必须同时补权限码与角色种子，
  否则默认对所有已登录用户开放（`anyRequest().authenticated()`）。

### 2. 数据范围只有两档：1 全部、4 仅本人

- `sys_role.data_scope`：`1` 全部数据，`4` 仅本人；空值按 4 处理（最小权限兜底）。
- 服务端实现统一走 `SecurityUtils`：
  - `allScope()`：`dataScope == 1`。
  - 列表：`if (!allScope()) wrapper.eq(Xxx::getOwnerId, userId())`；全部范围时可再按 `ownerId` 过滤。
  - 详情/写：先按 id 查出实体，再 `ensureOwner(entity.getOwnerId())`，不匹配抛 403「无权操作该数据」。
  - 创建：仅本人范围强制 `ownerId = 当前用户`；全部范围可指派他人，但先校验用户存在。
- 从属数据跟随父对象归属：联系人/跟进跟客户或线索，回款跟合同，商机同时校验所属客户归属；
  工作台所有统计 SQL 接收 `ownerId` 参数（null 表示全部）。
- 前端只做展示层控制：路由 `meta.perm` 守卫 + `v-perm` 指令移除按钮；权限判断依据
  `/api/auth/me` 返回的 `perms`，不在前端硬编码角色。

### 3. 权限快照放在 JWT，服务端不查库

- access token（720 分钟）payload 含 `scope`（数据范围）与 `perms`（空格分隔权限码）；
  `JwtAuthFilter` 直接解析并构造 `LoginUser` 与 `GrantedAuthority`，每个请求不查用户/角色表。
- refresh token（7 天）只含 userId 与类型，刷新时重新查库并签发新 access（此时权限已刷新）。
- 登出为客户端清理 token，服务端 `POST /api/auth/logout` 为空实现，不维护黑名单。
- 角色/权限/账号状态变更对已签发 token 不即时生效，最长 12 小时；停用账号登录会被拒绝，
  但已登录会话在 access 过期前仍可用（refresh 时会因账号停用失败）。

## 理由

- 单角色 + 权限码字符串契合中小团队：角色数量少，避免多角色并集带来的解释成本。
- 两档数据范围覆盖「经理看全部、销售看自己」的主场景，SQL 只需追加 `owner_id` 条件，无需复杂
  数据权限框架（如 MyBatis-Plus DataPermissionInterceptor）。
- 权限写入 token 使鉴权零查库，401/403 语义简单，适合单体演示与低并发内部系统。
- `ensureOwner` 与列表过滤双管齐下：既防列表越权，也防按 id 直接访问（IDOR）。

## 后果

正面：

- 新增业务模块只需：定义权限码 → 加 `@PreAuthorize` → 列表加 `owner_id` 条件 → 详情 `ensureOwner`。
- 数据隔离可被冒烟直接验证（销售客户总数 < 全量；系统接口 403）。

负面 / 已知限制：

- 只有两档范围，无法表达「本部门」「本团队」「自定义共享」；组织架构变更需改代码。
- 权限变更需重新登录（或等 12 小时）；无 token 吊销/版本号，账号被盗后无法立即踢下线。
- 角色 id 写死为 1、`code='admin'` 写死为超级角色，属于有意为之的硬编码；新增内置角色需同步初始化。
- 权限点无层级继承（没有通配符），接口漏写 `@PreAuthorize` 即对所有登录用户开放，依赖评审。
- 无操作审计：谁导出、谁删除、谁改了归属都不可追溯。
- 前端 `v-perm` 仅移除 DOM，直接调接口仍以后端为准；反之若后端漏配，前端隐藏不构成保护。

## 备选方案

| 方案 | 未采纳原因 |
| --- | --- |
| 用户-角色多对多 + 权限继承 | 角色并集语义与界面复杂度上升，P0 用户规模不需要 |
| 引入 Spring Security ACL / 行级规则引擎 | 依赖重、学习成本高，当前只有 owner 一种规则 |
| 部门树 + 自定义数据范围 | 需要组织架构模块，已明确出界 |
| 每请求查库校验权限 | 实时性好但增加 DB 压力；改为 refresh 时刷新即可接受 |
| 服务端会话 + 黑名单 | 与无状态 JWT 定位冲突，需引入 Redis 等外部依赖 |