## Why

当前按标题查询如果仅支持精确匹配，会导致运营在文章量增大后难以快速定位目标内容。支持模糊搜索可显著提升检索效率，并与后台常见查询习惯保持一致。

## What Changes

- 为文章列表查询增加“标题模糊匹配”语义，支持关键字包含匹配。
- 规范空白输入处理：当标题条件为空或仅空格时，不作为过滤条件。
- 明确模糊搜索与其他筛选条件（分类、状态、时间）的组合行为：按条件与关系联合过滤。
- 补充该查询能力的可验证场景与实现任务，确保接口与页面行为一致。

## Capabilities

### New Capabilities
- `article-title-fuzzy-search`: 为文章查询提供按标题关键字模糊匹配能力，并定义组合过滤行为。

### Modified Capabilities
- （无）

## Impact

- Affected code:
  - `ruoyi-admin`：文章列表查询入参与前端查询交互（若已有文章页则对其增强）。
  - `ruoyi-system`：文章查询 Service 与 Mapper 查询条件构造。
  - MyBatis XML：标题条件从精确匹配改为 `LIKE` 模式匹配。
- Affected APIs:
  - 文章列表查询接口入参保持兼容（仍使用 title 字段），仅匹配语义增强。
- Affected risk:
  - 模糊查询可能带来性能压力，需要约束分页与索引策略。
