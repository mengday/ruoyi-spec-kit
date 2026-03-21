# Contract - Article Management Backend

## 1. Permission Contracts

| Permission | Description |
|-----------|-------------|
| `article:list` | 查询文章列表/详情 |
| `article:add` | 新增文章 |
| `article:edit` | 编辑文章 |
| `article:publish` | 发布/下架 |
| `article:remove` | 单删/批量删除 |
| `article:export` | 导出文章（可选） |

## 2. Controller Route Contracts

Base path: `/content/article`

| Method | Path | Permission | Purpose |
|-------|------|------------|---------|
| GET | `/content/article` | `article:list` | 打开列表页面 |
| POST | `/content/article/list` | `article:list` | 分页查询（标题模糊 + 条件组合） |
| GET | `/content/article/add` | `article:add` | 打开新增页面 |
| POST | `/content/article/add` | `article:add` | 提交新增 |
| GET | `/content/article/edit/{articleId}` | `article:edit` | 打开编辑页面并回填 |
| POST | `/content/article/edit` | `article:edit` | 保存编辑 |
| GET | `/content/article/view/{articleId}` | `article:list` | 查看详情 |
| POST | `/content/article/publish` | `article:publish` | 执行发布 |
| POST | `/content/article/offline` | `article:publish` | 执行下架 |
| POST | `/content/article/remove` | `article:remove` | 删除（支持逗号分隔 IDs） |
| POST | `/content/article/export` | `article:export` | 导出（可选） |

## 3. Request / Response Shape Contracts

### 3.1 POST `/content/article/list`

Request form fields:
- `titleKeyword` (optional, string): 标题关键字（模糊匹配）
- `categoryId` (optional, long)
- `status` (optional, int: 0/1/2/3)
- `params[beginCreateTime]` (optional, date-time)
- `params[endCreateTime]` (optional, date-time)

Response:
- `TableDataInfo`（RuoYi 标准）：`rows`, `total`, `code`, `msg`

### 3.2 POST `/content/article/add`

Request fields (core):
- `title` (required, 1-100)
- `categoryId` (required)
- `content` (required)
- `status` (required)
- `sort` (optional, non-negative int)

Response:
- `AjaxResult.success` on success
- `AjaxResult.error` with validation message on failure

### 3.3 POST `/content/article/publish` and `/offline`

Request:
- `articleId` (required)

Validation:
- 发布：仅允许草稿/待发布/已下架 -> 已发布
- 下架：仅允许已发布 -> 已下架

Response:
- `AjaxResult.success` on valid transition
- `AjaxResult.error` on invalid status transition

### 3.4 POST `/content/article/remove`

Request:
- `ids` (required, comma-separated article IDs)

Behavior:
- 逻辑删除（`deleted = 1`），不执行物理删除
- 删除前必须二次确认（前端行为），后端再次鉴权

## 4. Service Layer Contracts

`ISysArticleService` expected methods:
- `selectArticleById(Long articleId)`
- `selectArticleList(SysArticleQuery query)`
- `insertArticle(SysArticle article)`
- `updateArticle(SysArticle article)`
- `publishArticle(Long articleId, String operator)`
- `offlineArticle(Long articleId, String operator)`
- `deleteArticleByIds(String ids, String operator)`

## 5. Mapper Contracts

`SysArticleMapper.xml` minimum statements:
- `selectArticleById`
- `selectArticleList` (含标题 `LIKE` 模糊查询)
- `insertArticle`
- `updateArticle`
- `batchLogicDeleteArticleByIds`
- `updateStatusById`

## 6. Audit Contracts

- 新增：`@Log(title = "文章管理", businessType = INSERT)`
- 编辑：`@Log(title = "文章管理", businessType = UPDATE)`
- 删除：`@Log(title = "文章管理", businessType = DELETE)`
- 发布/下架：`@Log(title = "文章管理", businessType = UPDATE)`，日志内容需包含状态前后值
