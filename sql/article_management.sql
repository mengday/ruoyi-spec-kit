-- ----------------------------
-- 文章管理初始化脚本（增量）
-- ----------------------------

-- 1. 文章表
create table if not exists sys_article (
  article_id      bigint(20)      not null auto_increment comment '文章ID',
  title           varchar(100)    not null                comment '文章标题',
  category_id     varchar(64)     not null                comment '文章分类ID',
  cover_url       varchar(255)    default ''              comment '封面图URL',
  summary         varchar(255)    default ''              comment '摘要',
  tags            varchar(255)    default ''              comment '标签',
  content         longtext                                comment '正文',
  status          char(1)         default '0'             comment '发布状态（0草稿 1待发布 2已发布 3已下架）',
  sort            int(11)         default 0               comment '排序值',
  author_id       bigint(20)      default null            comment '作者ID',
  seo_keywords    varchar(255)    default ''              comment 'SEO关键词',
  deleted         char(1)         default '0'             comment '删除标记（0存在 2删除）',
  create_by       varchar(64)     default ''              comment '创建者',
  create_time     datetime                                comment '创建时间',
  update_by       varchar(64)     default ''              comment '更新者',
  update_time     datetime                                comment '更新时间',
  remark          varchar(500)    default null            comment '备注',
  primary key (article_id),
  key idx_article_status (status),
  key idx_article_category (category_id),
  key idx_article_deleted (deleted),
  key idx_article_create_time (create_time)
) engine=innodb comment='文章管理表';

-- 2. 字典类型
insert into sys_dict_type(dict_name, dict_type, status, create_by, create_time, remark)
select '文章状态', 'sys_article_status', '0', 'admin', sysdate(), '文章发布状态'
where not exists (select 1 from sys_dict_type where dict_type = 'sys_article_status');

insert into sys_dict_type(dict_name, dict_type, status, create_by, create_time, remark)
select '文章分类', 'sys_article_category', '0', 'admin', sysdate(), '文章分类字典'
where not exists (select 1 from sys_dict_type where dict_type = 'sys_article_category');

-- 3. 字典数据-文章状态
insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, list_class, is_default, status, create_by, create_time, remark)
select 1, '草稿', '0', 'sys_article_status', 'info', 'Y', '0', 'admin', sysdate(), '草稿状态'
where not exists (select 1 from sys_dict_data where dict_type = 'sys_article_status' and dict_value = '0');

insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, list_class, is_default, status, create_by, create_time, remark)
select 2, '待发布', '1', 'sys_article_status', 'warning', 'N', '0', 'admin', sysdate(), '待发布状态'
where not exists (select 1 from sys_dict_data where dict_type = 'sys_article_status' and dict_value = '1');

insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, list_class, is_default, status, create_by, create_time, remark)
select 3, '已发布', '2', 'sys_article_status', 'primary', 'N', '0', 'admin', sysdate(), '已发布状态'
where not exists (select 1 from sys_dict_data where dict_type = 'sys_article_status' and dict_value = '2');

insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, list_class, is_default, status, create_by, create_time, remark)
select 4, '已下架', '3', 'sys_article_status', 'danger', 'N', '0', 'admin', sysdate(), '已下架状态'
where not exists (select 1 from sys_dict_data where dict_type = 'sys_article_status' and dict_value = '3');

-- 4. 字典数据-文章分类（示例）
insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, list_class, is_default, status, create_by, create_time, remark)
select 1, '公司新闻', 'news', 'sys_article_category', 'primary', 'Y', '0', 'admin', sysdate(), '公司新闻'
where not exists (select 1 from sys_dict_data where dict_type = 'sys_article_category' and dict_value = 'news');

insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, list_class, is_default, status, create_by, create_time, remark)
select 2, '产品动态', 'product', 'sys_article_category', 'success', 'N', '0', 'admin', sysdate(), '产品动态'
where not exists (select 1 from sys_dict_data where dict_type = 'sys_article_category' and dict_value = 'product');

insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, list_class, is_default, status, create_by, create_time, remark)
select 3, '运营活动', 'operation', 'sys_article_category', 'warning', 'N', '0', 'admin', sysdate(), '运营活动'
where not exists (select 1 from sys_dict_data where dict_type = 'sys_article_category' and dict_value = 'operation');

-- 5. 菜单与按钮权限（article:*）
insert into sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
select 2100, '文章管理', 1, 10, '/system/article', '', 'C', '0', '1', 'article:view', 'fa fa-file-text-o', 'admin', sysdate(), '文章管理菜单'
where not exists (select 1 from sys_menu where menu_id = 2100);

insert into sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
select 2101, '文章查询', 2100, 1, '#', '', 'F', '0', '1', 'article:list', '#', 'admin', sysdate(), ''
where not exists (select 1 from sys_menu where menu_id = 2101);

insert into sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
select 2102, '文章新增', 2100, 2, '#', '', 'F', '0', '1', 'article:add', '#', 'admin', sysdate(), ''
where not exists (select 1 from sys_menu where menu_id = 2102);

insert into sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
select 2103, '文章修改', 2100, 3, '#', '', 'F', '0', '1', 'article:edit', '#', 'admin', sysdate(), ''
where not exists (select 1 from sys_menu where menu_id = 2103);

insert into sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
select 2104, '文章发布', 2100, 4, '#', '', 'F', '0', '1', 'article:publish', '#', 'admin', sysdate(), ''
where not exists (select 1 from sys_menu where menu_id = 2104);

insert into sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
select 2105, '文章删除', 2100, 5, '#', '', 'F', '0', '1', 'article:remove', '#', 'admin', sysdate(), ''
where not exists (select 1 from sys_menu where menu_id = 2105);

insert into sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
select 2106, '文章导出', 2100, 6, '#', '', 'F', '0', '1', 'article:export', '#', 'admin', sysdate(), ''
where not exists (select 1 from sys_menu where menu_id = 2106);
