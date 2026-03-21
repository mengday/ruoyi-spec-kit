# Implementation Plan: 文章管理后台能力

**Branch**: `001-feishu-requirement` | **Date**: 2026-03-21 | **Spec**: `D:/Code/Java/RuoYi/specs/001-feishu-requirement/spec.md`
**Input**: Feature specification from `/specs/001-feishu-requirement/spec.md`

## Summary

实现后台文章管理能力，覆盖查询（标题模糊）、新增、编辑、发布/下架、查看详情、单删/批量删除与权限控制，并通过操作日志满足可追溯审计。技术方案遵循 RuoYi 现有分层模式：`ruoyi-admin` 提供页面与控制器入口，`ruoyi-system` 提供领域对象、服务和 MyBatis 映射，基于逻辑删除与状态机约束实现安全可控发布。

## Technical Context

**Language/Version**: Java 8, Spring Boot 2.5.15  
**Primary Dependencies**: Spring MVC, Apache Shiro, MyBatis, PageHelper, Thymeleaf, Bean Validation  
**Storage**: MySQL（文章主表 + 可选日志扩展表，逻辑删除）  
**Testing**: JUnit（service 单测）、Spring MVC 集成测试、Mapper SQL 验证  
**Target Platform**: Linux/Windows JVM server, Chromium-based admin browser  
**Project Type**: Monorepo web-service + admin UI（RuoYi 多模块）  
**Performance Goals**: 常规数据量下文章列表查询 p95 <= 2s；分页查询稳定返回  
**Constraints**: 遵循既有权限点模型、复用 RuoYi 通用返回结构、禁止物理删除业务数据  
**Scale/Scope**: 单租户 10 万篇文章以内；本期包含后台管理流程，不含前台展示与审核流

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- [x] 代码质量：通过分层职责边界（Controller/Service/Mapper）和统一校验/异常语义约束复杂度。
- [x] 测试标准：为查询、状态流转、权限边界与删除回退场景定义自动化测试入口。
- [x] 体验一致性：沿用“查询区 + 操作区 + 列表区 + 分页区”交互模式和统一反馈文案。
- [x] 性能要求：定义查询性能预算（p95 <= 2s）并在发布前执行基线对比。
- [x] 可观测性：关键写操作复用 `@Log` 审计并补充状态流转与删除行为日志上下文。

## Phase 0 Research Output

- 研究结论见 `D:/Code/Java/RuoYi/specs/001-feishu-requirement/research.md`
- 已确认采用“RuoYi 现有模块扩展 + 逻辑删除 + 权限点分离”方案，未留存未决项。

## Phase 1 Design Output

- 数据模型：`D:/Code/Java/RuoYi/specs/001-feishu-requirement/data-model.md`
- 接口契约：`D:/Code/Java/RuoYi/specs/001-feishu-requirement/contracts/article-management.md`
- 联调与验证步骤：`D:/Code/Java/RuoYi/specs/001-feishu-requirement/quickstart.md`

## Post-Design Constitution Re-check

- [x] 代码质量：设计保持分层边界，未引入跨层耦合捷径。
- [x] 测试标准：关键主路径与异常路径已在 quickstart 中给出自动化测试建议。
- [x] 体验一致性：查询区/操作区/列表区/分页区行为在契约中被明确约束。
- [x] 性能预算：数据模型与查询契约已对齐 p95 <= 2s 目标。
- [x] 可观测性：关键写操作审计与状态变更日志在契约中已定义。

## Project Structure

### Documentation (this feature)

```text
specs/001-feishu-requirement/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── article-management.md
└── tasks.md
```

### Source Code (repository root)

```text
ruoyi-admin/
└── src/main/java/com/ruoyi/web/controller/content/
    └── SysArticleController.java

ruoyi-system/
├── src/main/java/com/ruoyi/system/domain/
│   ├── SysArticle.java
│   └── SysArticleQuery.java
├── src/main/java/com/ruoyi/system/mapper/
│   └── SysArticleMapper.java
├── src/main/java/com/ruoyi/system/service/
│   ├── ISysArticleService.java
│   └── impl/SysArticleServiceImpl.java
└── src/main/resources/mapper/system/
    └── SysArticleMapper.xml

sql/
└── ry_20240601.sql (append article table DDL and menu/permission seed)
```

**Structure Decision**: 采用 RuoYi 既有后台分层结构，不引入新子工程；将文章能力放在 `ruoyi-system` 领域层与 `ruoyi-admin` 控制层，最大化复用权限、分页、日志与前端模板机制。

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| None | N/A | N/A |
