# 员工请假审批功能设计（方案 1）

- 日期：2026-03-23
- 项目：`RuoYi v4.8.2`
- 设计状态：已和需求方确认，待实现计划

## 1. 目标与范围

### 1.1 目标

在现有 RuoYi 单体架构中落地一个可演示、可上线迭代的员工请假审批功能，满足：

- 固定两级审批链路；
- 首版覆盖提交、审批（通过/驳回）、申请人撤回；
- 前后端同时可用，不依赖外部流程引擎；
- 数据模型可平滑演进到更通用审批能力。

### 1.2 范围（In Scope）

- 请假类型首版固定 3 类：年假、事假、病假；
- 员工提交请假、查看本人申请、撤回未完成审批单据；
- 审批人处理待办（一级/二级）并填写审批意见；
- 管理端支持全量查询（简版）。

### 1.3 非范围（Out of Scope）

- 流程引擎（Flowable/Activiti）接入；
- 通知系统（站内信/邮件/IM 机器人）；
- 高级能力（加签、转交、抄送、复杂条件分支）；
- 复杂统计报表与可视化看板。

## 2. 方案选择

已选方案：**轻量业务流（方案 1）**。

理由：

- 与当前业务目标匹配，交付速度快；
- 改造面可控，便于在现有 RuoYi 权限与菜单体系落地；
- 通过状态机与审批记录可确保可追溯与可审计；
- 通过预留字段为后续向通用审批模型演进留出空间。

## 2.1 首版关键口径（实现前置约定）

- 首版不实现草稿能力，创建即进入 `PENDING_L1`；
- 提交时由申请人显式选择一级/二级审批人（`l1_approver_id`、`l2_approver_id`），后端校验不可为空、不可重复、不可为本人；
- `GET /leave/{id}` 授权主体为：申请人本人、当前或历史审批人、管理员（按数据权限）；
- 管理端查询遵循 RuoYi 数据权限机制，超级管理员可见全量；
- 并发控制采用乐观锁 + 状态前置校验。

## 3. 整体架构与模块边界

### 3.1 业务模块

- **员工端（申请侧）**：提交、我的请假、详情、撤回；
- **审批端（处理侧）**：我的待办、审批处理、我已审批；
- **管理端（查询侧）**：全量列表查询。

### 3.2 核心模型

- `leave_request`：请假主单；
- `leave_approval_record`：审批轨迹。

### 3.3 权限边界

- 申请人：仅本人数据；
- 审批人：仅自己的待办和处理记录；
- 管理员：全量查询权限。

## 4. 状态机与流转规则

### 4.1 状态

- `PENDING_L1` 待一级审批；
- `PENDING_L2` 待二级审批；
- `APPROVED` 已通过；
- `REJECTED` 已驳回；
- `CANCELLED` 已撤回。

### 4.2 流转

- 提交申请：创建即 `PENDING_L1`；
- 一级通过：`PENDING_L1 -> PENDING_L2`；
- 一级驳回：`PENDING_L1 -> REJECTED`；
- 二级通过：`PENDING_L2 -> APPROVED`；
- 二级驳回：`PENDING_L2 -> REJECTED`；
- 申请人撤回：`PENDING_L1/PENDING_L2 -> CANCELLED`。

### 4.3 规则约束

- `APPROVED/REJECTED/CANCELLED` 不允许撤回；
- 每次动作都记录审批轨迹；
- 审批动作和撤回动作必须进行状态前置校验，防止并发重复处理；
- 采用 `version` 乐观锁字段，更新时需同时校验 `id + status + version`，成功后 `version + 1`。

## 5. 数据设计（首版）

## 5.1 `leave_request`（建议字段）

- `id` 主键
- `request_no` 单号
- `applicant_id` 申请人 ID
- `applicant_dept_id` 申请部门 ID
- `leave_type` 请假类型（首版固定 3 类）
- `start_time` 开始时间
- `end_time` 结束时间
- `leave_days` 请假天数
- `reason` 请假事由
- `status` 当前状态
- `current_level` 当前审批级别（1/2）
- `l1_approver_id` 一级审批人
- `l2_approver_id` 二级审批人
- `version` 乐观锁版本号
- `last_action_time` 最近操作时间
- `remark` 备注
- `ext_json` 扩展字段（为后续通用流程预留）
- `create_by/create_time/update_by/update_time/del_flag`

### 5.2 `leave_approval_record`（建议字段）

- `id` 主键
- `request_id` 请假单 ID
- `action` 动作（SUBMIT/APPROVE/REJECT/CANCEL）
- `level` 审批级别（0 提交，1 一级，2 二级）
- `operator_id` 操作人 ID
- `operator_role` 操作角色（APPLICANT/APPROVER）
- `comment` 审批意见
- `from_status` 流转前状态
- `to_status` 流转后状态
- `action_time` 操作时间
- `create_by/create_time`

## 6. 页面与接口设计

### 6.1 页面

- 员工端：`我的请假`、`发起请假`、`请假详情`；
- 审批端：`我的待办`、`审批处理`、`我已审批`；
- 管理端：`请假总览`（简版）。

### 6.2 API（首版最小集）

- `POST /leave/apply`
- `GET /leave/my`
- `GET /leave/{id}`
- `POST /leave/{id}/cancel`
- `GET /leave/todo`
- `POST /leave/{id}/approve`
- `POST /leave/{id}/reject`
- `GET /leave/processed`
- `GET /leave/admin/list`

### 6.3 授权口径（接口级）

- `GET /leave/{id}`：申请人本人、一级/二级审批人（当前或历史）、管理员可访问；其余用户拒绝访问；
- `POST /leave/{id}/approve|reject`：仅当前待办审批人允许操作；
- `POST /leave/{id}/cancel`：仅申请人本人可操作，且状态必须为 `PENDING_L1/PENDING_L2`；
- `GET /leave/admin/list`：按 RuoYi `@DataScope` 生效，超级管理员全量。

## 7. 业务校验与异常处理

- 开始时间必须早于结束时间；
- 天数由后端统一计算（首版按自然日、按天粒度，起止日期均计入，不支持半天/小时）；
- 同一申请人时间区间重叠禁止重复提交（仅与进行中单据 `PENDING_L1/PENDING_L2` 比较）；
- 非法流转统一返回业务错误（状态不匹配、无权限、重复处理）；
- 并发冲突统一提示“单据状态已更新，请刷新后重试”。

### 7.1 并发提交与重叠判重保证

- `POST /leave/apply` 在单事务内执行“判重 + 写入”；
- 判重 SQL 使用 `FOR UPDATE` 锁定申请人进行中单据范围，避免并发双写穿透；
- 推荐索引：`idx_leave_req_applicant_status_time(applicant_id, status, start_time, end_time)`；
- 数据库使用 InnoDB 且隔离级别不低于 `REPEATABLE READ`。

## 8. 权限点位（建议）

- `leave:request:add`
- `leave:request:list`
- `leave:request:cancel`
- `leave:approve:list`
- `leave:approve:action`
- `leave:admin:list`

说明：管理端仍受数据权限约束；仅超级管理员（如 `admin`）查看全量。

## 9. 测试策略

### 9.1 单元测试

- 状态机流转全分支：通过、驳回、撤回、非法流转。

### 9.2 集成测试

- 提交 -> 一级通过 -> 二级通过；
- 提交 -> 一级驳回；
- 提交 -> 一级通过 -> 二级驳回；
- 提交 -> 一级/二级阶段撤回；
- 非本人撤回、非待办审批等权限拒绝场景。

### 9.3 边界测试

- 时间非法、天数边界、重叠区间重复提交；
- 重复点击审批按钮导致的幂等冲突。

## 10. 演进路径（不在首版实现）

- 请假类型改为字典可配置；
- 将审批链从固定两级升级为可配置节点；
- 统一抽象为“审批实例 + 审批任务”模型，支持报销/出差复用；
- 接入通知中心与流程引擎。

## 11. 交付与验收标准

- 员工可完成“提交 -> 查询 -> 撤回”闭环；
- 审批人可完成“待办 -> 审批（通过/驳回）”闭环；
- 全流程有完整审批轨迹；
- 权限隔离正确，关键异常有明确提示；
- 具备基础自动化测试覆盖核心流转。
