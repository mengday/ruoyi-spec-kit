## Why

后台目前缺少统一的文章管理能力，运营侧无法在同一管理台完成文章从草稿到发布/下架的完整生命周期。该能力需要尽快补齐，以支持内容持续运营、可追溯审计和权限隔离。

## What Changes

- 新增“文章管理”后台能力，覆盖文章列表查询、查看详情、新增、编辑、删除、发布、下架。
- 新增列表筛选与分页能力：按标题、分类、状态、创建时间范围过滤，并支持排序与批量操作。
- 新增文章状态机约束（草稿/待发布/已发布/已下架）及状态切换确认。
- 新增关键操作日志记录与权限点控制，保证“谁在何时做了什么”可追踪。
- 新增文章数据模型与持久化支持（逻辑删除、创建/更新审计字段）。

## Capabilities

### New Capabilities

- `article-management`: 提供后台文章全生命周期管理，包括查询、增删改查、发布/下架、权限与审计要求。

### Modified Capabilities

- （无）

## Impact

- Affected code:
  - `ruoyi-admin`：新增文章管理页面入口、Controller 与交互流程。
  - `ruoyi-system`：新增文章 Domain/Service/Mapper 与业务校验。
  - `ruoyi-common`：复用通用返回、分页与日志注解能力（如有必要补充枚举/常量）。
- Affected data:
  - 新增文章表（或等价数据结构），包含状态、排序、逻辑删除、审计字段。
- Affected security:
  - 新增权限点：`article:list`、`article:add`、`article:edit`、`article:publish`、`article:remove`、`article:export`。
- Affected operations:
  - 关键操作需写入操作日志并满足审计追溯要求。

