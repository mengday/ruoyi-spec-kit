## Context

当前 RuoYi 单体版具备成熟的后台管理模式（Controller + Service + Mapper、Shiro 权限、`@Log` 审计、MyBatis XML 持久化），但缺少“文章管理”这一业务域。需求要求覆盖文章全生命周期（新增、编辑、发布、下架、删除、查询、查看）、批量操作、权限可见性控制与操作可追溯。

该变更涉及 `ruoyi-admin`（页面与控制层）和 `ruoyi-system`（业务与持久化），属于跨模块新增能力，并包含状态流转与审计一致性要求。

## Goals / Non-Goals

**Goals:**
- 提供后台文章管理完整流程：查询、查看、新增、编辑、发布/下架、删除（单个/批量）。
- 与现有若依管理风格一致：分页列表、权限点控制、操作日志记录、逻辑删除。
- 明确文章状态流转约束，防止非法状态跳转。
- 保持与当前技术栈一致，不引入额外基础设施。

**Non-Goals:**
- 不实现审核流（多人审批）与定时发布。
- 不实现阅读量/点赞量等运营统计体系。
- 不重构现有权限框架、日志框架或页面技术栈。

## Decisions

1. 文章能力作为独立业务域落在 `ruoyi-system`，沿用标准分层。
   - Decision: 新增 `SysArticle` 相关 Domain/Mapper/Service，并在 `ruoyi-admin` 新增 `SysArticleController` 与页面模板。
   - Rationale: 与现有系统管理模块同构，便于复用 `BaseController`、`AjaxResult`、`TableDataInfo`。
   - Alternative considered: 将文章逻辑放入 `ruoyi-admin` 直接处理；被拒绝，因为会破坏分层并降低可维护性。

2. 状态机采用受控跳转，状态字段使用整数编码。
   - Decision: 定义 `status`（0草稿/1待发布/2已发布/3已下架），并在 Service 层集中校验合法流转。
   - Rationale: 与需求给定字段一致，便于 DB 存储与前端标签渲染。
   - Alternative considered: 使用字符串状态；可读性更高，但与项目现有字典/状态编码习惯不一致。

3. 删除采用逻辑删除而非物理删除。
   - Decision: 通过 `deleted` 字段标记删除，查询默认过滤。
   - Rationale: 满足“可追溯、可审计”目标，避免业务误删不可恢复。
   - Alternative considered: 物理删除；实现简单但审计与恢复能力不足。

4. 列表能力遵循若依既有模式。
   - Decision: 查询接口使用 `startPage()` + `getDataTable(list)`；支持标题模糊、分类、状态、创建时间范围；支持按排序值/更新时间排序。
   - Rationale: 与其他模块行为一致，前端组件可直接复用。
   - Alternative considered: 自定义分页协议；被拒绝，增加学习与接入成本。

5. 权限与审计采用已有注解体系。
   - Decision: 使用 `@RequiresPermissions` 控制按钮和接口，使用 `@Log` 记录新增、编辑、发布/下架、删除等关键动作。
   - Rationale: 统一授权与审计实现，降低实现复杂度。
   - Alternative considered: 仅在前端控按钮；被拒绝，后端接口仍存在越权风险。

## Risks / Trade-offs

- [Risk] 状态流转校验遗漏导致非法发布路径。  
  -> Mitigation: 在 Service 层集中实现状态机校验，Controller 不直接改状态。

- [Risk] 富文本内容存在 XSS 风险。  
  -> Mitigation: 复用现有 XSS 过滤配置，并对输出场景进行编码/白名单控制。

- [Risk] 批量删除误操作影响大。  
  -> Mitigation: 前端二次确认 + 后端逻辑删除 + 操作日志记录操作者与时间。

- [Trade-off] 不引入审核流可快速上线，但发布质量依赖人工规范。  
  -> Mitigation: 在后续迭代中引入审核流作为增强能力。
