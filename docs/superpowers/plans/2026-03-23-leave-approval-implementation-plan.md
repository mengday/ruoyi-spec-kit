# 员工请假审批 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在 RuoYi 单体中交付“员工请假两级审批”最小可用版本，覆盖提交、审批（通过/驳回）、撤回、列表查询和权限隔离，并附核心测试。

**Architecture:** 采用“业务单据（`leave_request`）+ 审批轨迹（`leave_approval_record`）”模型，不引入流程引擎。状态机由服务层集中维护，控制器仅负责鉴权、参数接收和响应封装。前端沿用现有 Thymeleaf + RuoYi JS 模板风格，后端沿用 Controller/Service/Mapper 分层。

**Tech Stack:** Spring Boot 2.5.x, Apache Shiro, Thymeleaf, MyBatis XML, MySQL(InnoDB), Maven, JUnit5（测试）

---

## 0. 文件结构与职责（先锁定边界）

### 后端（ruoyi-system）
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/domain/LeaveRequest.java`（请假主单实体）
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/domain/LeaveApprovalRecord.java`（审批轨迹实体）
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/mapper/LeaveRequestMapper.java`（主单 Mapper）
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/mapper/LeaveApprovalRecordMapper.java`（轨迹 Mapper）
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/service/ILeaveService.java`（业务服务接口）
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/service/impl/LeaveServiceImpl.java`（状态机与业务规则实现）
- Create: `ruoyi-system/src/main/resources/mapper/system/LeaveRequestMapper.xml`（主单 SQL）
- Create: `ruoyi-system/src/main/resources/mapper/system/LeaveApprovalRecordMapper.xml`（轨迹 SQL）
- Modify: `ruoyi-system/pom.xml`（补充测试依赖）

### 管理端（ruoyi-admin）
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/LeaveController.java`（员工侧 + 审批侧 + 管理侧接口）
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/leave.html`（我的请假）
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/add.html`（发起请假）
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/detail.html`（详情+轨迹）
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/todo.html`（我的待办）
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/processed.html`（我已审批）
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/admin.html`（管理总览）

### SQL 与菜单
- Modify: `sql/ry_20250416.sql`（建表、索引、菜单、按钮权限、可选字典初始化）

### 测试
- Create: `ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveServiceStateMachineTest.java`（状态机单测）
- Create: `ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveServicePermissionTest.java`（权限校验单测）
- Create: `ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveServiceValidationTest.java`（时间/重叠校验单测）

---

### Task 1: 建库与权限脚手架

**Files:**
- Modify: `sql/ry_20250416.sql`
- Test: 手工 SQL 校验（本地库）

- [ ] **Step 1: 写失败校验（先定义 SQL 断言）**

```sql
-- 预期失败示例：缺少 version 字段时，后续乐观锁 SQL 将报 Unknown column 'version'
SELECT version FROM leave_request LIMIT 1;
```

- [ ] **Step 2: 运行校验 SQL，确认当前失败**

Run: `mysql -u root -p < sql/ry_20250416.sql`（或在本地客户端分段执行）  
Expected: 当前不存在 `leave_request`/`leave_approval_record` 表。

- [ ] **Step 3: 写最小建表与索引实现**

```sql
create table leave_request (
  id               bigint(20)   not null auto_increment comment '主键',
  request_no       varchar(32)  not null comment '请假单号',
  applicant_id     bigint(20)   not null comment '申请人',
  applicant_dept_id bigint(20)  default null comment '申请部门',
  leave_type       varchar(20)  not null comment '请假类型',
  start_time       datetime     not null comment '开始时间',
  end_time         datetime     not null comment '结束时间',
  leave_days       decimal(5,1) not null comment '请假天数',
  reason           varchar(500) default null comment '请假事由',
  status           varchar(20)  not null comment '状态',
  current_level    tinyint(1)   not null default 1 comment '当前审批级别',
  l1_approver_id   bigint(20)   not null comment '一级审批人',
  l2_approver_id   bigint(20)   not null comment '二级审批人',
  version          int(11)      not null default 0 comment '乐观锁版本',
  last_action_time datetime     default null comment '最近动作时间',
  remark           varchar(500) default null comment '备注',
  ext_json         varchar(2000) default null comment '扩展字段',
  del_flag         char(1)      default '0' comment '删除标记',
  create_by        varchar(64)  default '',
  create_time      datetime,
  update_by        varchar(64)  default '',
  update_time      datetime,
  primary key (id),
  unique key uk_leave_request_no (request_no),
  key idx_leave_req_applicant_status_time (applicant_id, status, start_time, end_time)
) engine=innodb comment='请假申请主表';

create table leave_approval_record (
  id              bigint(20)    not null auto_increment comment '主键',
  request_id      bigint(20)    not null comment '请假单ID',
  action          varchar(20)   not null comment '动作',
  level           tinyint(1)    not null comment '审批级别',
  operator_id     bigint(20)    not null comment '操作人',
  operator_role   varchar(20)   not null comment '操作角色',
  comment         varchar(500)  default null comment '审批意见',
  from_status     varchar(20)   not null comment '流转前状态',
  to_status       varchar(20)   not null comment '流转后状态',
  action_time     datetime      not null comment '动作时间',
  create_by       varchar(64)   default '',
  create_time     datetime,
  primary key (id),
  key idx_leave_record_request_time (request_id, action_time)
) engine=innodb comment='请假审批轨迹表';
```

- [ ] **Step 4: 运行 SQL 验证通过**

Run: `mysql -u root -p` 后执行新增 SQL 片段（不要在已有生产库整文件重跑）  
Expected: 两张表与索引创建成功，菜单和权限数据可插入。

- [ ] **Step 5: Commit**

```bash
git add sql/ry_20250416.sql
git commit -m "feat: add leave approval schema and permission seeds"
```

---

### Task 2: Mapper 与实体层（仅数据访问，不含业务流转）

**Files:**
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/domain/LeaveRequest.java`
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/domain/LeaveApprovalRecord.java`
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/mapper/LeaveRequestMapper.java`
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/mapper/LeaveApprovalRecordMapper.java`
- Create: `ruoyi-system/src/main/resources/mapper/system/LeaveRequestMapper.xml`
- Create: `ruoyi-system/src/main/resources/mapper/system/LeaveApprovalRecordMapper.xml`
- Test: `ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveServiceValidationTest.java`（先占位）

- [ ] **Step 1: 写失败测试（Mapper 方法签名驱动）**

```java
@Test
void shouldCompileMapperContract() {
    // 仅用于先驱动接口存在，初期会因类缺失编译失败
    LeaveRequestMapper mapper = null;
    assertNotNull(mapper);
}
```

- [ ] **Step 2: 运行单测确认失败**

Run: `mvn -pl ruoyi-system -Dtest=LeaveServiceValidationTest test`  
Expected: 编译失败（缺少 Leave* 类/接口）。

- [ ] **Step 3: 实现最小实体与 Mapper**

```java
public interface LeaveRequestMapper {
    int insertLeaveRequest(LeaveRequest request);
    LeaveRequest selectLeaveRequestById(Long id);
    List<LeaveRequest> selectMyLeaveList(LeaveRequest query);
    List<LeaveRequest> selectTodoList(LeaveRequest query);
    int updateStatusWithVersion(@Param("id") Long id,
                                @Param("fromStatus") String fromStatus,
                                @Param("toStatus") String toStatus,
                                @Param("version") Integer version,
                                @Param("updateBy") String updateBy);
}
```

- [ ] **Step 4: 运行模块编译验证通过**

Run: `mvn -pl ruoyi-system -DskipTests compile`  
Expected: BUILD SUCCESS。

- [ ] **Step 5: Commit**

```bash
git add ruoyi-system/src/main/java/com/ruoyi/system/domain/Leave*.java ruoyi-system/src/main/java/com/ruoyi/system/mapper/Leave*.java ruoyi-system/src/main/resources/mapper/system/Leave*.xml
git commit -m "feat: add leave domain models and mapper layer"
```

---

### Task 3: 服务层状态机与业务规则（核心）

**Files:**
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/service/ILeaveService.java`
- Create: `ruoyi-system/src/main/java/com/ruoyi/system/service/impl/LeaveServiceImpl.java`
- Test: `ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveServiceStateMachineTest.java`
- Test: `ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveServicePermissionTest.java`
- Test: `ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveServiceValidationTest.java`
- Modify: `ruoyi-system/pom.xml`（加入 `spring-boot-starter-test`）

- [ ] **Step 1: 写失败状态机测试**

```java
@Test
void submit_then_l1Approve_then_l2Approve_shouldEndApproved() {
    LeaveRequest req = service.apply(buildCmd());
    service.approve(req.getId(), 1L, "ok-l1");
    service.approve(req.getId(), 2L, "ok-l2");
    assertEquals("APPROVED", service.getById(req.getId()).getStatus());
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -pl ruoyi-system -Dtest=LeaveServiceStateMachineTest test`  
Expected: FAIL（`ILeaveService` 或方法未实现）。

- [ ] **Step 3: 实现最小业务代码使测试通过**

```java
@Transactional(rollbackFor = Exception.class)
public int approve(Long id, Long operatorId, String comment) {
    LeaveRequest db = getRequired(id);
    if ("PENDING_L1".equals(db.getStatus())) { /* -> PENDING_L2 */ }
    else if ("PENDING_L2".equals(db.getStatus())) { /* -> APPROVED */ }
    else { throw new ServiceException("当前状态不可审批"); }
    // updateStatusWithVersion + 插入审批记录
}
```

- [ ] **Step 3.1: 实现提交审批人约束（规格 2.1）**

```java
private void validateApprovers(LeaveRequest cmd, Long applicantId) {
    if (cmd.getL1ApproverId() == null || cmd.getL2ApproverId() == null) {
        throw new ServiceException("审批人不能为空");
    }
    if (cmd.getL1ApproverId().equals(cmd.getL2ApproverId())) {
        throw new ServiceException("一级与二级审批人不能相同");
    }
    if (cmd.getL1ApproverId().equals(applicantId) || cmd.getL2ApproverId().equals(applicantId)) {
        throw new ServiceException("审批人不能为申请人本人");
    }
}
```

- [ ] **Step 3.2: 实现重叠判重并发保证（规格 7.1）**x`

```java
@Transactional(rollbackFor = Exception.class)
public LeaveRequest apply(LeaveRequest cmd, Long applicantId) {
    // Mapper SQL: ... where applicant_id=? and status in ('PENDING_L1','PENDING_L2') ... FOR UPDATE
    leaveRequestMapper.lockOverlappingInProgress(applicantId, cmd.getStartTime(), cmd.getEndTime());
    // 判重通过后再 insert，保证同事务内“判重+写入”
}
```

- [ ] **Step 4: 扩展测试覆盖驳回、撤回、权限与重叠校验**

Run: `mvn -pl ruoyi-system -Dtest=LeaveServiceStateMachineTest,LeaveServicePermissionTest,LeaveServiceValidationTest test`  
Expected: PASS。

- [ ] **Step 5: Commit**

```bash
git add ruoyi-system/pom.xml ruoyi-system/src/main/java/com/ruoyi/system/service/ILeaveService.java ruoyi-system/src/main/java/com/ruoyi/system/service/impl/LeaveServiceImpl.java ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveService*.java
git commit -m "feat: implement leave state machine with validation and tests"
```

---

### Task 4: 控制器与接口鉴权

**Files:**
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/LeaveController.java`
- Modify: `ruoyi-system/src/main/java/com/ruoyi/system/service/ILeaveService.java`（补齐控制器调用所需 DTO/分页方法）
- Test: `ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveServicePermissionTest.java`（补充接口级权限场景）

- [ ] **Step 1: 写失败用例（权限与状态不匹配）**

```java
@Test
void nonOwnerCancel_shouldThrow() {
    assertThrows(ServiceException.class, () -> service.cancel(requestId, 999L));
}
```

- [ ] **Step 1.1: 增加管理端数据权限测试前置（规格 6.3）**

```java
@Test
void adminList_shouldApplyDataScope() {
    // 断言服务查询参数包含 dataScope SQL 片段（由 @DataScope 注入）
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -pl ruoyi-system -Dtest=LeaveServicePermissionTest test`  
Expected: FAIL。

- [ ] **Step 3: 实现控制器最小闭环**

```java
@RequiresPermissions("leave:approve:action")
@PostMapping("/approve")
@ResponseBody
public AjaxResult approve(Long id, String comment) {
    return toAjax(leaveService.approve(id, getUserId(), comment));
}
```

- [ ] **Step 3.1: 管理端列表接入数据权限**

```java
@RequiresPermissions("leave:admin:list")
@PostMapping("/admin/list")
@ResponseBody
public TableDataInfo adminList(LeaveRequest query) {
    startPage();
    return getDataTable(leaveService.selectAdminList(query)); // service 方法需标注/应用 @DataScope
}
```

- [ ] **Step 4: 编译与回归测试**

Run: `mvn -pl ruoyi-admin,ruoyi-system -DskipTests compile ; mvn -pl ruoyi-system -Dtest=LeaveServicePermissionTest test`
Expected: 全部通过。

- [ ] **Step 5: Commit**

```bash
git add ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/LeaveController.java ruoyi-system/src/main/java/com/ruoyi/system/service/ILeaveService.java ruoyi-system/src/test/java/com/ruoyi/system/service/LeaveServicePermissionTest.java
git commit -m "feat: add leave controller endpoints with permission guards"
```

---

### Task 5: 前端页面与交互（Thymeleaf）

**Files:**
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/leave.html`
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/add.html`
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/detail.html`
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/todo.html`
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/processed.html`
- Create: `ruoyi-admin/src/main/resources/templates/system/leave/admin.html`
- Modify: `sql/ry_20250416.sql`（菜单 URL 与按钮权限与页面路径对齐）

- [ ] **Step 1: 写失败验证（页面路由不存在）**

Run: 启动后访问 `/system/leave`  
Expected: 404（初始状态）。

- [ ] **Step 2: 创建最小页面骨架与列表脚本**

```html
<table id="bootstrap-table"></table>
<script th:inline="javascript">
  var prefix = ctx + "system/leave";
  $(function() { $.table.init({ url: prefix + "/list", columns: [/* ... */] }); });
</script>
```

- [ ] **Step 3: 增加新增/详情/待办/已办/管理页交互**

Run: 本地启动后逐页点击验证  
Expected: 页面可打开，核心按钮按权限显示，动作调用对应接口。

- [ ] **Step 4: 手工回归（首版 UI）**

Run: 用 `admin` + 普通账号各走一遍  
Expected: 权限隔离正确，非法动作有提示。

- [ ] **Step 5: Commit**

```bash
git add ruoyi-admin/src/main/resources/templates/system/leave/*.html sql/ry_20250416.sql
git commit -m "feat: add leave approval thymeleaf pages and menu wiring"
```

---

### Task 6: 集成验收与文档收尾

**Files:**
- Modify: `docs/superpowers/specs/2026-03-23-leave-approval-design.md`（如实现偏差需回填）
- Modify: `docs/superpowers/plans/2026-03-23-leave-approval-implementation-plan.md`（勾选执行情况）

- [x] **Step 1: 运行关键验证命令**

Run:
- `mvn -pl ruoyi-admin,ruoyi-system -am -DskipTests compile`
- `mvn -pl ruoyi-system -am "-Dtest=LeaveServiceStateMachineTest,LeaveServicePermissionTest,LeaveServiceValidationTest" -DfailIfNoTests=false test`

Expected: BUILD SUCCESS；上述单测 17 例全部通过（2026-03-23 于 `leave-approval` worktree 验证）。

- [ ] **Step 2: 执行端到端业务冒烟**

场景：
1) 员工提交  
2) 一级通过  
3) 二级通过  
4) 员工再次提交 -> 一级通过 -> 二级驳回  
5) 员工再提交并在二级前撤回  
Expected: 状态与轨迹与规格一致。

- [ ] **Step 3: 核对非功能项**

- 并发重复审批返回“状态已更新”；
- 重叠请假提交被阻止；
- `GET /leave/{id}` 非授权用户拒绝访问。

- [ ] **Step 4: 最终提交**

```bash
git add -A
git commit -m "feat: deliver leave approval workflow end-to-end"
```

- [ ] **Step 5: 准备 PR 描述（若需要）**

包含：
- 功能范围
- 测试证据
- 风险与回滚方式

---

## 执行顺序建议（强约束）

1. Task 1 -> Task 2 -> Task 3 -> Task 4 -> Task 5 -> Task 6  
2. 每个 Task 内必须遵循 TDD：先失败、再最小实现、再通过  
3. 每个 Task 结束必须提交一次，避免超大提交难回滚

## 额外注意事项

- 遵循 YAGNI：不要在首版加入加签/转交/通知；
- 保持接口稳定：避免在前端联调中反复改动字段名；
- 与 RuoYi 约定对齐：权限字符串、菜单 URL、模板目录命名风格保持一致。
