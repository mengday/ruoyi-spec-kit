-- ----------------------------
-- 文章分类表
-- ----------------------------
drop table if exists sys_article_category;
create table sys_article_category (
  category_id   bigint(20)      not null auto_increment  comment '分类ID',
  category_name varchar(64)     not null                 comment '分类名称',
  status        char(1)         default '0'              comment '状态（0正常 1停用）',
  create_by     varchar(64)     default ''               comment '创建者',
  create_time   datetime                                 comment '创建时间',
  primary key (category_id)
) engine=innodb auto_increment=100 comment = '文章分类表';

insert into sys_article_category values(1, '公司新闻', '0', 'admin', sysdate());
insert into sys_article_category values(2, '行业动态', '0', 'admin', sysdate());
insert into sys_article_category values(3, '技术分享', '0', 'admin', sysdate());
insert into sys_article_category values(4, '产品公告', '0', 'admin', sysdate());

-- ----------------------------
-- 文章表
-- ----------------------------
drop table if exists sys_article;
create table sys_article (
  article_id    bigint(20)      not null auto_increment  comment '文章ID',
  title         varchar(100)    not null                 comment '文章标题',
  category_id   bigint(20)      not null                 comment '分类ID',
  cover_url     varchar(255)    default ''               comment '封面图',
  summary       varchar(500)    default ''               comment '摘要',
  content       longtext                                 comment '正文内容',
  status        int(1)          default 0                comment '状态（0草稿 1待发布 2已发布 3已下架）',
  sort          int(4)          default 0                comment '排序值',
  seo_keywords  varchar(255)    default ''               comment 'SEO关键词',
  author_id     bigint(20)      default null             comment '作者ID',
  deleted       int(1)          default 0                comment '删除标记（0未删除 1已删除）',
  create_by     varchar(64)     default ''               comment '创建者',
  create_time   datetime                                 comment '创建时间',
  update_by     varchar(64)     default ''               comment '更新者',
  update_time   datetime                                 comment '更新时间',
  primary key (article_id),
  key idx_status_update_time (status, update_time),
  key idx_category_update_time (category_id, update_time)
) engine=innodb auto_increment=100 comment = '文章表';

-- ----------------------------
-- 菜单 SQL
-- ----------------------------
-- 一级菜单：内容管理
insert into sys_menu values('2000', '内容管理', '0', '4', '#', 'menuItem', 'M', '0', '', 'fa fa-book', 'admin', sysdate(), '', null, '内容管理目录');

-- 二级菜单：文章管理
insert into sys_menu values('2001', '文章管理', '2000', '1', '/content/article', 'menuItem', 'C', '0', 'article:list', 'fa fa-file-text-o', 'admin', sysdate(), '', null, '文章管理菜单');

-- 文章管理按钮
insert into sys_menu values('2002', '文章查询', '2001', '1', '#', 'menuItem', 'F', '0', 'article:list',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2003', '文章新增', '2001', '2', '#', 'menuItem', 'F', '0', 'article:add',     '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2004', '文章修改', '2001', '3', '#', 'menuItem', 'F', '0', 'article:edit',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2005', '文章发布', '2001', '4', '#', 'menuItem', 'F', '0', 'article:publish', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2006', '文章删除', '2001', '5', '#', 'menuItem', 'F', '0', 'article:remove',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2007', '文章导出', '2001', '6', '#', 'menuItem', 'F', '0', 'article:export',  '#', 'admin', sysdate(), '', null, '');
