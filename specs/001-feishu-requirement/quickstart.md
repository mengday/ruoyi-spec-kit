# Quickstart - 后端技术实现与验证

## 1. Prerequisites

- JDK 1.8
- Maven 3.6+
- MySQL（已初始化 RuoYi 基础库）
- 当前分支：`001-feishu-requirement`

## 2. Implement Backend Skeleton

1. 在 `ruoyi-system` 新增领域对象与查询对象：
   - `domain/SysArticle.java`
   - `domain/SysArticleQuery.java`
2. 在 `ruoyi-system` 新增 mapper 与 service：
   - `mapper/SysArticleMapper.java`
   - `service/ISysArticleService.java`
   - `service/impl/SysArticleServiceImpl.java`
3. 在 `ruoyi-system/src/main/resources/mapper/system/` 新增：
   - `SysArticleMapper.xml`
4. 在 `ruoyi-admin` 新增控制器：
   - `web/controller/content/SysArticleController.java`

## 3. Database Changes

1. 在 `sql/ry_20240601.sql` 追加文章表 DDL（含逻辑删除字段）。
2. 增加建议索引：
   - `(status, update_time)`
   - `(category_id, update_time)`
   - `title`（视数据库方案选择前缀索引）
3. 增加菜单与权限初始化 SQL：
   - `article:list/add/edit/publish/remove/export`

## 4. Run and Validate

```bash
mvn -pl ruoyi-admin -am clean test
mvn -pl ruoyi-admin -am spring-boot:run
```

后台验证重点：
- 标题关键字查询为模糊匹配（包含关系）
- 查询后分页回到第 1 页
- 新增/编辑字段校验生效
- 发布/下架状态流转限制生效
- 删除为逻辑删除且列表不可见
- 未授权请求被拦截
- 关键写操作有审计日志

## 5. Suggested Test Cases

- Service 单测：
  - `publishArticle` 合法/非法状态流转
  - `deleteArticleByIds` 逻辑删除正确性
- Mapper 集成测试：
  - 标题模糊查询条件组合
  - deleted 过滤行为
- Controller 集成测试：
  - 权限拦截
  - 成功/失败返回结构（`AjaxResult` / `TableDataInfo`）

## 6. Performance Check

- 使用 10 万篇模拟数据执行分页查询压测。
- 验证列表查询 p95 <= 2s。
- 若超阈值，优先检查索引命中与排序字段选择，再评估 SQL 重写。
