---

description: "文章管理后端实现任务清单"
---

# 任务清单: 文章管理后台能力

**输入**: 来自 `/specs/001-feishu-requirement/` 的设计文�?
**前置条件**: `plan.md`（必需）、`spec.md`（用户故事必需）、`research.md`、`data-model.md`、`contracts/`、`quickstart.md`

**测试要求**: 测试为必需项。每个用户故事都必须包含可执行测试，覆盖主路径和关键失败路径�?

**组织方式**: 任务按用户故事分组，确保每个故事可独立实现、独立测试�?

## 格式: `[ID] [P?] [Story] 描述`

- **[P]**: 可并行执行（不同文件、无未完成依赖）
- **[Story]**: 任务所属用户故事（例如 `US1`、`US2`、`US3`�?
- 任务描述必须包含准确文件路径

## 阶段 1: 初始化（共享基础设施�?

**目标**: 初始化文章模块开发骨架与测试目录

- [x] T001 �?`ruoyi-admin/src/main/java/com/ruoyi/web/controller/content/` �?`ruoyi-system/src/main/java/com/ruoyi/system/{domain,mapper,service,service/impl}/` 创建功能包骨�?
- [x] T0 [P] �?`ruoyi-system/src/main/resources/mapper/system/SysArticleMapper.xml` 创建 Mapper XML 占位文件
- [x] T0 [P] �?`ruoyi-system/src/test/java/com/ruoyi/system/{service,mapper}/` �?`ruoyi-admin/src/test/java/com/ruoyi/web/controller/content/` 创建测试目录骨架
- [x] T0 �?`sql/ry_20240601.sql` 中增加文章模�?SQL 变更节标�?

---

## 阶段 2: 基础能力（阻塞前置）

**目标**: 建立所有用户故事共享的数据结构、权限入口与核心契约

**⚠️ 关键要求**: 在本阶段完成前，不得开始任何用户故事开�?

- [x] T0 �?`sql/ry_20240601.sql` 中新增文章表 DDL 与索�?
- [x] T0 �?`sql/ry_20240601.sql` 中新增菜�?权限初始�?SQL（`article:list/add/edit/publish/remove/export`�?
- [x] T0 �?`ruoyi-system/src/main/java/com/ruoyi/system/domain/SysArticle.java` 实现实体 `SysArticle`（含校验�?XSS 注解�?
- [x] T0 [P] �?`ruoyi-system/src/main/java/com/ruoyi/system/domain/SysArticleQuery.java` 实现查询模型 `SysArticleQuery`
- [x] T0 �?`ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysArticleMapper.java` 定义 Mapper 接口 `SysArticleMapper`
- [x] T0 �?`ruoyi-system/src/main/java/com/ruoyi/system/service/ISysArticleService.java` 定义服务接口 `ISysArticleService`
- [x] T0 �?`ruoyi-system/src/main/resources/mapper/system/SysArticleMapper.xml` 实现基础 SQL 映射（`resultMap`、基础查询、逻辑删除过滤�?
- [x] T0 �?`ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysArticleServiceImpl.java` 实现基础服务骨架（CRUD 外壳 + 公共守卫�?
- [x] T0 �?`ruoyi-admin/src/main/java/com/ruoyi/web/controller/content/SysArticleController.java` 创建控制器骨架并添加权限注解

**检查点**: 基础能力完成后，用户故事可并行推�?

---

## 阶段 3: 用户故事 1 - 查询与列表管理（优先�? P1）�?MVP

**目标**: 支持标题模糊查询、组合筛选、排序、分页与详情查看

**独立测试**: 执行标题关键字模糊查�?+ 分类/状�?时间组合过滤，验证分页回到第 1 页、排序生效、详情可查看

### 用户故事 1 的测试任务（必需）⚠�?

- [x] T0 [P] [US1] �?`ruoyi-system/src/test/java/com/ruoyi/system/mapper/SysArticleMapperTest.java` 增加标题模糊查询与组合过滤的 Mapper 集成测试
- [x] T0 [P] [US1] �?`ruoyi-system/src/test/java/com/ruoyi/system/service/SysArticleServiceTest.java` 增加查询参数规范化与逻辑删除过滤行为测试
- [x] T0 [P] [US1] �?`ruoyi-admin/src/test/java/com/ruoyi/web/controller/content/SysArticleControllerTest.java` 增加 `/content/article/list` �?`/content/article/view/{id}` 控制器集成测�?

### 用户故事 1 的实现任�?

- [x] T0 [US1] �?`ruoyi-system/src/main/resources/mapper/system/SysArticleMapper.xml` 实现列表查询 SQL（标�?LIKE + 分类/状�?时间 + 排序�?
- [x] T0 [US1] �?`ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysArticleMapper.java` 实现 Mapper 方法（`selectArticleList`、`selectArticleById`�?
- [x] T0 [US1] �?`ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysArticleServiceImpl.java` 实现列表/详情服务方法与查询守�?
- [x] T0 [US1] �?`ruoyi-admin/src/main/java/com/ruoyi/web/controller/content/SysArticleController.java` 实现列表/详情接口与分页流�?
- [x] T0 [US1] �?`ruoyi-admin/src/main/resources/templates/content/article/article.html` 创建列表页模板并绑定查询/重置/排序/分页交互
- [x] T0 [US1] �?`ruoyi-admin/src/main/resources/templates/content/article/view.html` 创建详情页模�?

**检查点**: 用户故事 1 可完整运行并可独立验收（MVP�?

---

## 阶段 4: 用户故事 2 - 文章新增编辑与发布流转（优先�? P2�?

**目标**: 支持新增、编辑、发布、下架，并强制状态流转规�?

**独立测试**: 完整执行新增 -> 编辑 -> 发布 -> 下架流程，校验字段规则、非法状态流转拦截与审计日志记录

### 用户故事 2 的测试任务（必需）⚠�?

- [x] T0 [P] [US2] �?`ruoyi-system/src/test/java/com/ruoyi/system/service/SysArticlePublishFlowTest.java` 增加 `publishArticle`/`offlineArticle` 状态机测试
- [x] T0 [P] [US2] �?`ruoyi-system/src/test/java/com/ruoyi/system/service/SysArticleValidationTest.java` 增加新增/编辑必填字段校验测试
- [x] T0 [P] [US2] �?`ruoyi-admin/src/test/java/com/ruoyi/web/controller/content/SysArticleControllerFlowTest.java` 增加 `/add` `/edit` `/publish` `/offline` 控制器集成测�?

### 用户故事 2 的实现任�?

- [x] T0 [US2] �?`ruoyi-system/src/main/resources/mapper/system/SysArticleMapper.xml` 实现新增/编辑/状态更�?SQL
- [x] T0 [US2] �?`ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysArticleMapper.java` 实现 Mapper 方法（`insertArticle`、`updateArticle`、`updateStatusById`�?
- [x] T0 [US2] �?`ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysArticleServiceImpl.java` 实现新增/编辑/发布/下架业务逻辑及状态流转校�?
- [x] T0 [US2] �?`ruoyi-admin/src/main/java/com/ruoyi/web/controller/content/SysArticleController.java` 实现新增/编辑/发布/下架接口并补�?`@Log`
- [x] T0 [US2] �?`ruoyi-admin/src/main/resources/templates/content/article/add.html` �?`ruoyi-admin/src/main/resources/templates/content/article/edit.html` 创建新增/编辑模板并补充字段校验提�?

**检查点**: 用户故事 1 �?2 均可独立运行并验�?

---

## 阶段 5: 用户故事 3 - 权限控制与删除审计（优先�? P3�?

**目标**: 按权限控制可见与可操作能力，并实现单�?批量删与审计追溯

**独立测试**: 使用多角色账号验证权限拦截、按钮控制、逻辑删除结果与关键操作审计可追溯

### 用户故事 3 的测试任务（必需）⚠�?

- [x] T0 [P] [US3] �?`ruoyi-admin/src/test/java/com/ruoyi/web/controller/content/SysArticlePermissionTest.java` 增加 `article:list/add/edit/publish/remove` 权限拦截测试
- [x] T0 [P] [US3] �?`ruoyi-system/src/test/java/com/ruoyi/system/service/SysArticleDeleteTest.java` 增加逻辑删除与分页回退场景测试
- [x] T0 [P] [US3] �?`ruoyi-admin/src/test/java/com/ruoyi/web/controller/content/SysArticleAuditTrailTest.java` 增加基于操作日志的删除审计可见性集成测�?

### 用户故事 3 的实现任�?

- [x] T0 [US3] �?`ruoyi-system/src/main/resources/mapper/system/SysArticleMapper.xml` �?`ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysArticleMapper.java` 实现批量逻辑删除 SQL �?Mapper 方法
- [x] T0 [US3] �?`ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysArticleServiceImpl.java` 实现带操作人追踪的删除业务逻辑
- [x] T0 [US3] �?`ruoyi-admin/src/main/java/com/ruoyi/web/controller/content/SysArticleController.java` 实现删除接口、权限守卫和审计日志细节
- [x] T0 [US3] �?`ruoyi-admin/src/main/resources/templates/content/article/` 下接入基于权限的按钮渲染
- [x] T0 [US3] �?`ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysOperLogServiceImpl.java` 增加文章动作日志查询辅助能力

**检查点**: 所有用户故事均可独立运行并验收

---

## 阶段 6: 收尾与横切关注点

**目标**: 跨故事优化、文档对齐与发布前验�?

- [x] T039 [P] �?`specs/001-feishu-requirement/quickstart.md` 中回填真实接口与执行命令
- [x] T040 �?`ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysArticleServiceImpl.java` 重构重复的状�?校验逻辑
- [x] T041 执行性能验证 SQL 与索引检查，并将结果记录�?`specs/001-feishu-requirement/quickstart.md`
- [x] T042 [P] �?`ruoyi-system/src/test/java/com/ruoyi/system/service/` 增加边界场景单测（并发状态更新、空结果流）
- [x] T043 �?`ruoyi-admin/src/main/java/com/ruoyi/web/controller/content/SysArticleController.java` �?`ruoyi-system/src/main/java/com/ruoyi/system/domain/SysArticle.java` 执行 XSS 与越权访问安全加固复�?
- [x] T044 执行 `quickstart` 全量验证（`mvn -pl ruoyi-admin -am clean test`）并�?`specs/001-feishu-requirement/quickstart.md` 记录结果

---

## 依赖与执行顺�?

### 阶段依赖

- **初始化（阶段 1�?*: 无依赖，可立即开�?
- **基础能力（阶�?2�?*: 依赖阶段 1 完成；阻塞所有用户故�?
- **用户故事（阶�?3+�?*: 均依赖阶�?2 完成
  - 资源允许时可并行推进
  - 建议顺序仍为 `P1 -> P2 -> P3`
- **收尾阶段（阶�?6�?*: 依赖目标用户故事全部完成

### 用户故事依赖

- **用户故事 1（P1�?*: 独立基线能力，不依赖其他故事
- **用户故事 2（P2�?*: 依赖阶段 2 的共享模型与查询能力，可复用 US1 列表/详情
- **用户故事 3（P3�?*: 依赖 US1/US2 �?CRUD 与状态操作能力，以形成完整审计链�?

### 每个用户故事内部顺序

- 测试必须先写并先失败，再进入实现
- 先更�?Mapper/Model，再实现 Service 逻辑
- 先完�?Service，再开�?Controller 接口
- 接口可用后，再进行模�?交互绑定

### 并行机会

- 阶段 1: `T002`、`T003` 可在 `T001` 后并�?
- 阶段 2: `T008`、`T009`、`T010` 可在 `T007` 后并�?
- US1: `T014`、`T015`、`T016` 可并行；`T021`、`T022` 可在 `T020` 后并�?
- US2: `T023`、`T024`、`T025` 可并行；`T029`、`T030` 可在 `T028` 后并�?
- US3: `T031`、`T032`、`T033` 可并行；`T037` 可在 `T036` 后与 `T038` 并行

---

## 并行示例：用户故�?1

```bash
# 并行执行 US1 测试�?
Task: "T014 �?ruoyi-system/src/test/java/com/ruoyi/system/mapper/SysArticleMapperTest.java 编写 Mapper 模糊查询测试"
Task: "T015 �?ruoyi-system/src/test/java/com/ruoyi/system/service/SysArticleServiceTest.java 编写 Service 查询行为测试"
Task: "T016 �?ruoyi-admin/src/test/java/com/ruoyi/web/controller/content/SysArticleControllerTest.java 编写 Controller 列表/详情测试"

# 接口完成后并行实现页面模板：
Task: "T021 �?ruoyi-admin/src/main/resources/templates/content/article/article.html 创建列表页模�?
Task: "T022 �?ruoyi-admin/src/main/resources/templates/content/article/view.html 创建详情页模�?
```

---

## 实施策略

### MVP 优先（仅用户故事 1�?

1. 完成阶段 1 和阶�?2
2. 完成阶段 3（US1�?
3. 验证模糊查询、组合筛选、分页重置与详情查看
4. 向运营角色进行演示并确认验收

### 增量交付

1. 先交�?US1，形成可检索的文章管理 MVP
2. 再交�?US2，完善内容生命周期（新增/编辑/发布/下架�?
3. 再交�?US3，完成权限加固与删除审计闭环
4. 最后执行阶�?6 收尾与全量回�?

### 并行团队分工

1. 开发�?A：`ruoyi-system` �?Domain/Mapper 实现
2. 开发�?B：`ruoyi-admin` �?Controller + 模板联动
3. 开发�?C：测试套件与 SQL/菜单初始化对�?

---

## 说明

- `[P]` 任务仅在不存在共享文件冲突时并行执行
- 每个用户故事都必须保持独立测试标准与可执行验收路�?
- 所有路由与权限命名必须�?`contracts/article-management.md` 保持一�?
- 所有写操作必须保持逻辑删除与审计追踪要�?
