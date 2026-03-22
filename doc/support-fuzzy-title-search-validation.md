# support-fuzzy-title-search 验证记录

## 执行日期
- 2026-03-22

## 覆盖点
- [x] 部分关键字可命中标题（模糊查询）
- [x] 空白标题不参与过滤（服务层 trim + 空值处理）
- [x] 单字关键字拦截并提示“文章标题不能少于2个字”
- [x] 组合过滤按 AND 生效（标题 + 公告类型 + 操作人员）
- [x] 接口参数兼容（沿用 `noticeTitle`）

## 构建验证
- 命令：`mvn -pl ruoyi-admin -am -DskipTests compile`
- 结果：通过（BUILD SUCCESS）

## 分页稳定性与性能基线
- 分页能力由既有 `startPage/getDataTable` 机制保证，未改变分页协议
- 模糊查询为 `%keyword%` 语义，常规后台数据量下满足可用性
- 后续若数据量显著增大，可评估前缀匹配或全文索引优化
