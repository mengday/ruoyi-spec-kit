## Context

文章列表检索是后台高频操作，当前需求要求“按标题查询支持模糊搜索”。系统为 RuoYi 单体架构，查询链路通常为 Controller 接收查询参数 -> Service 组装条件 -> Mapper XML 生成 SQL。该变更属于查询语义增强，需要在不改变接口字段定义的前提下，从“精确匹配”升级为“包含匹配”。

## Goals / Non-Goals

**Goals:**
- 为标题条件提供关键字模糊匹配（`LIKE`）能力。
- 保证与分类、状态、时间范围等条件可组合过滤。
- 保持现有查询接口参数兼容（不新增强制参数）。
- 约束空值和空白值行为，避免无效条件影响结果。

**Non-Goals:**
- 不新增全文检索引擎（Elasticsearch 等）。
- 不改造查询页面整体交互结构。
- 不实现高级检索（拼音、分词、同义词、相关度排序）。

## Decisions

1. 使用数据库 `LIKE` 实现标题模糊匹配，匹配模式为 `%keyword%`。
   - Rationale: 改动最小、与现有 MyBatis 架构一致、上线风险低。
   - Alternative considered: 前缀匹配 `keyword%`（性能更好但召回较低）；全文索引（建设成本高，超出当前范围）。

2. 在 Mapper XML 层拼接模糊条件，Service 层仅做参数清洗。
   - Rationale: SQL 条件可读性与可维护性更高，符合现有项目习惯。
   - Alternative considered: 在 Java 代码中拼接 SQL 片段；会降低可维护性并偏离项目规范。

3. 标题条件先 `trim`，空字符串不参与 WHERE 过滤。
   - Rationale: 避免 `% %` 或空条件造成全表误筛选和性能浪费。
   - Alternative considered: 原样透传；会导致不可预期查询结果。

## Risks / Trade-offs

- [Risk] `%keyword%` 无法充分利用普通索引，在大数据量下可能慢查询。  
  -> Mitigation: 保持分页必选、结合其他筛选条件、后续按数据规模评估前缀匹配或全文索引。

- [Risk] 用户输入包含 `%`、`_` 等通配符时结果超出预期。  
  -> Mitigation: 明确转义策略（必要时对通配符进行转义）并补充测试场景。

- [Trade-off] 选择最小改动方案可快速交付，但搜索智能度有限。  
  -> Mitigation: 将全文检索作为后续独立演进项。
