# Data Model - 文章管理后台能力

## 1. Entity: SysArticle

**Description**: 文章主实体，承载运营可维护的核心内容与发布状态。

| Field | Type | Required | Rules / Notes |
|------|------|----------|---------------|
| articleId | Long | Yes | 主键，自增 |
| title | String(100) | Yes | 1-100 字符；支持模糊查询；需 XSS 防护 |
| categoryId | Long | Yes | 关联分类 ID |
| coverUrl | String(255) | No | 封面图地址 |
| summary | String(500) | No | 摘要说明 |
| content | Text | Yes | 正文内容；需 XSS 防护 |
| status | Integer | Yes | 0 草稿 / 1 待发布 / 2 已发布 / 3 已下架 |
| sort | Integer | No | 非负整数；默认 0 |
| seoKeywords | String(255) | No | SEO 关键词 |
| authorId | Long | Yes | 文章作者（创建者） |
| deleted | Integer | Yes | 0 未删除 / 1 已删除（逻辑删除） |
| createBy | String | Yes | 创建人账号 |
| createTime | DateTime | Yes | 创建时间 |
| updateBy | String | No | 更新人账号 |
| updateTime | DateTime | No | 更新时间 |

## 2. Entity: SysArticleCategory (Reference)

**Description**: 文章分类引用实体（本期只消费，不实现分类维护）。

| Field | Type | Required | Rules / Notes |
|------|------|----------|---------------|
| categoryId | Long | Yes | 分类主键 |
| categoryName | String(64) | Yes | 分类名称 |
| status | String | Yes | 分类是否可用 |

## 3. Entity: SysArticleOperationLog (Derived)

**Description**: 基于 RuoYi 业务日志的文章操作审计视图，不强制新增独立表。

| Field | Type | Required | Rules / Notes |
|------|------|----------|---------------|
| bizType | String | Yes | INSERT / UPDATE / DELETE / OTHER |
| action | String | Yes | 新增 / 编辑 / 发布 / 下架 / 删除 |
| articleId | Long | Yes | 关联文章 ID |
| operator | String | Yes | 操作人 |
| operateTime | DateTime | Yes | 操作时间 |
| details | String | No | 变更摘要（含状态前后值） |

## 4. Relationships

- SysArticle (N) -> (1) SysArticleCategory：每篇文章属于一个分类。
- SysArticle (1) -> (N) SysArticleOperationLog：一篇文章有多个关键操作日志。

## 5. State Transitions (status)

| Current | Action | Next | Allowed |
|--------|--------|------|---------|
| 0 草稿 | 发布 | 2 已发布 | Yes |
| 1 待发布 | 发布 | 2 已发布 | Yes |
| 2 已发布 | 下架 | 3 已下架 | Yes |
| 3 已下架 | 发布 | 2 已发布 | Yes |
| Any | 非法跳转 | Any | No（返回业务错误） |

## 6. Validation Rules

- 标题不能为空，长度 1-100。
- 正文不能为空。
- 分类必须存在且可用。
- 排序值必须为非负整数。
- 删除、发布、下架操作前必须进行权限校验。

## 7. Query Model: SysArticleQuery

| Field | Type | Notes |
|------|------|-------|
| titleKeyword | String | 标题模糊匹配关键字 |
| categoryId | Long | 分类过滤 |
| status | Integer | 状态过滤 |
| beginCreateTime | Date | 创建时间起 |
| endCreateTime | Date | 创建时间止 |
| orderByColumn | String | `sort` / `update_time` |
| isAsc | String | `asc` / `desc` |
