# Phase 0 Research - 文章管理后台能力

## Decision 1: 复用 RuoYi 经典分层（Controller + Service + Mapper）
- **Decision**: 新增文章模块沿用 `ruoyi-admin` + `ruoyi-system` 的既有架构，不引入独立微服务或新模块。
- **Rationale**: 当前需求是后台管理能力扩展，现有框架已具备权限、日志、分页、校验等基础设施，复用能显著降低实现与维护成本。
- **Alternatives considered**:
  - 在 `ruoyi-admin` 直接写 SQL：会破坏分层，测试与复用性差。
  - 新建独立 content 模块：收益不足，增加构建与运维复杂度。

## Decision 2: 标题查询采用 SQL LIKE 模糊匹配
- **Decision**: 标题查询使用 `LIKE CONCAT('%', keyword, '%')` 并与分类、状态、时间范围组合过滤。
- **Rationale**: 已在规格中明确“标题模糊搜索”，且该模式与 `SysNotice` 等现有 mapper 写法一致，行为可预期。
- **Alternatives considered**:
  - 前缀匹配：召回不足，不满足模糊搜索目标。
  - 全文检索引擎：当前规模（<= 10 万）下成本过高。

## Decision 3: 删除策略采用逻辑删除
- **Decision**: 文章删除使用 `deleted` 标记，查询默认过滤 `deleted = 0`。
- **Rationale**: 满足“可追溯、可审计”要求，避免误删不可恢复风险。
- **Alternatives considered**:
  - 物理删除：审计不可回溯，风险高。
  - 归档表迁移删除：实现复杂度高，当前阶段收益有限。

## Decision 4: 发布状态流转由服务层统一校验
- **Decision**: 在 Service 层实施状态机校验：草稿/待发布 -> 已发布，已发布 -> 已下架，并对非法流转拒绝。
- **Rationale**: 防止 controller 或前端绕过流程，确保业务规则单一可信来源。
- **Alternatives considered**:
  - 仅前端控制按钮：可被绕过，安全性不足。
  - 仅数据库触发器：规则可读性差且版本管理不便。

## Decision 5: 关键写操作统一审计
- **Decision**: 新增、编辑、发布、下架、删除均使用 RuoYi `@Log` 记录业务日志；状态流转附加前后状态信息。
- **Rationale**: 满足审计追溯和问题排查，复用既有日志体系降低接入成本。
- **Alternatives considered**:
  - 只保留数据库字段更新时间：无法满足动作级追溯。
  - 单独新建审计平台：超出当前迭代范围。

## Decision 6: 性能基线与优化策略
- **Decision**: 通过分页查询 + 组合索引（`status`, `category_id`, `update_time`）保障列表查询性能。
- **Rationale**: 目标 p95 <= 2s，常见筛选字段索引可显著降低全表扫描概率。
- **Alternatives considered**:
  - 全靠缓存：后台筛选条件组合多，缓存命中率不稳定。
  - 不建索引：数据增大后性能不可控。

## Decision 7: 权限点与按钮级控制
- **Decision**: 采用需求中定义的权限点：`article:list/add/edit/publish/remove/export`，页面按权限展示按钮，接口按权限二次拦截。
- **Rationale**: 避免“前端隐藏但后端可调用”漏洞，符合最小权限原则。
- **Alternatives considered**:
  - 仅前端判断：不安全。
  - 粗粒度单权限：无法满足精细化角色控制。
