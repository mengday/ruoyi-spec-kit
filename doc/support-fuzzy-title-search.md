# 标题模糊查询说明（support-fuzzy-title-search）

## 查询链路
- 页面：`templates/system/notice/notice.html`
- 控制器：`SysNoticeController.list`
- 服务层：`SysNoticeServiceImpl.selectNoticeList`
- 持久层：`SysNoticeMapper.xml` 的 `selectNoticeList`

## 规则
- 标题查询采用包含匹配：`notice_title like concat('%', #{noticeTitle}, '%')`
- 服务层对标题参数先 `trim`，空白标题不参与过滤
- 前端搜索前校验：当标题关键字非空且长度小于 2，提示“文章标题不能少于2个字”，并阻止请求发送

## 兼容性
- 仍使用原查询参数 `noticeTitle`
- 旧调用方无需调整接口字段，仅匹配语义增强为模糊匹配

## 组合过滤
- 标题、公告类型、操作人员条件在 SQL 中按 AND 关系组合
