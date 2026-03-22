# 项目概览

## 项目名称

- RuoYi（单体版）v4.8.2

## 项目定位

- 基于 Spring Boot 的后台管理系统脚手架，适用于通用管理后台场景（如用户、角色、菜单、日志、定时任务、代码生成）。
- 当前仓库为经典若依单体架构（非前后端分离版）。

## 业务域与核心能力

- 系统管理：用户、角色、部门、岗位、菜单、字典、参数、公告。
- 系统监控：登录日志、操作日志、在线用户、服务与缓存监控。
- 平台能力：定时任务（Quartz）、代码生成器、文件上传、基础安全防护（XSS/CSRF 开关）。

# 技术栈

## 后端

- Java 8
- Spring Boot 2.5.15
- Spring Framework 5.3.39
- Apache Shiro 1.13.0（认证与权限）
- MyBatis（XML Mapper）
- PageHelper（分页）
- Druid（数据库连接池）
- EhCache（Shiro 缓存）
- Logback（日志）

## 前端（服务端渲染）

- Thymeleaf 模板引擎
- Hplus/H+ 风格后台 UI（jQuery/Bootstrap 生态）

## 数据库与中间件

- MySQL 8（默认驱动 `com.mysql.cj.jdbc.Driver`）
- Quartz（调度表脚本：`sql/quartz.sql`）

## 构建与依赖管理

- Maven 多模块工程
- 根模块 `ruoyi` 统一管理版本与依赖

# 模块结构约定

- `ruoyi-admin`：启动模块 + Web 控制层 + 配置 + 页面资源。
- `ruoyi-framework`：框架层（安全、配置、拦截器、AOP 等基础能力）。
- `ruoyi-system`：系统业务模块（核心业务 Service/Mapper/Domain）。
- `ruoyi-quartz`：定时任务模块。
- `ruoyi-generator`：代码生成模块。
- `ruoyi-common`：通用工具、基础对象、通用返回结构。

推荐分层流向：

- Controller -> Service -> Mapper -> DB
- Domain/Entity/VO 由 `system/common` 模块复用，不在 Controller 中直接写 SQL 或复杂业务。

# 编码与开发约定

## Java 与代码风格

- 保持 Java 8 兼容，不引入更高版本语法（如 `var`、`record`、`switch` 新语法）。
- 延续现有代码风格：4 空格缩进、大括号换行（K&R 变体，遵循仓库既有格式）。
- 优先复用现有通用能力（`BaseController`、`AjaxResult`、`TableDataInfo`、工具类）而非重复造轮子。
- 新功能命名遵循现有模式：
  - Controller：`XxxController`
  - Service 接口：`IXxxService`
  - Service 实现：`XxxServiceImpl`
  - Mapper：`XxxMapper`
  - 实体：`Xxx`

## 安全与权限

- 后台接口与页面入口应显式添加权限控制（`@RequiresPermissions`）。
- 涉及关键操作（新增、修改、删除、导出、授权）应添加操作日志注解（`@Log` + `BusinessType`）。
- 涉及用户/角色/部门数据时，遵循已有数据权限校验调用链（如 `checkUserDataScope`、`checkRoleDataScope`、`checkDeptDataScope`）。

## Web 与返回约定

- 列表查询统一分页：先 `startPage()`，再返回 `getDataTable(list)`。
- 增删改统一返回 `AjaxResult`，尽量使用 `toAjax(...)` 和 `success/error(...)`。
- Controller 保持“薄控制层”，复杂业务下沉到 Service。

## MyBatis 约定

- Mapper XML 路径遵循：`classpath*:mapper/**/*Mapper.xml`。
- 别名包：`com.ruoyi.**.domain`。
- 默认保持现有 MyBatis 配置（如 `mapUnderscoreToCamelCase` 当前注释关闭）除非有明确需求。

## 配置约定

- 主配置在 `ruoyi-admin/src/main/resources/application.yml`。
- 数据源配置在 `application-druid.yml`，默认 profile 为 `druid`。
- 本地环境修改数据库连接与上传目录等环境项时，不改动业务逻辑代码。

# OpenSpec 协作约定

- 需求变更先写变更提案（proposal/design/tasks），通过后再实现代码。
- tasks 拆分为可独立验证的小步骤，单步尽量在 0.5~2 小时内可完成。
- 每个变更至少说明：
  - 背景与目标
  - 影响模块
  - 数据/权限影响
  - 验证方式（手工或自动）
- 未经明确要求，不做大版本升级（Java、Spring Boot、Shiro、MyBatis 等）。

# 测试与验证约定

- 当前仓库几乎无 `src/test` 单元测试；变更默认提供可执行的手工验证步骤。
- 若新增关键业务逻辑，优先补充最小可行测试（若模块已有测试基础）。
- 提交前至少确保：
  - Maven 可编译通过（受影响模块）
  - 页面与接口基础流程可用
  - 权限与日志行为符合既有规范

# 非目标（默认）

- 不将本项目改造成前后端分离架构。
- 不在常规需求中重构底层安全框架或替换 ORM。
- 不引入与现有架构不兼容的基础设施（除非变更提案明确批准）。

