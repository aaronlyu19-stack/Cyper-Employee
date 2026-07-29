set session foreign_key_checks=0;

/* drop tables */

drop table if exists cls_bpm_process;
drop table if exists cls_bpm_process_his;




/* create tables */

-- bpm流程表
create table cls_bpm_process
(
	id bigint not null auto_increment comment '自增id',
	bpm_process_key varchar(100) not null comment 'bpm流程key',
	bpm_process_inst_cd varchar(100) not null comment 'bpm流程实例编码',
	-- ///@enumgen
	-- status_approving| 流程中
	-- status_approved| 已结案
	-- status_expired| 已过期
	-- status_rejected| 被踢退
	bpm_process_status varchar(100) not null comment 'bpm流程状态 : ///@enumgen
status_approving| 流程中
status_approved| 已结案
status_expired| 已过期
status_rejected| 被踢退',
	org varchar(12) default '000000000001' not null comment '机构号',
	-- ///@enumgen
	-- c| 新增
	-- u| 更新
	-- d| 删除
	-- f| 文件
	opt_type char(1) not null comment '操作类型 : ///@enumgen
c| 新增
u| 更新
d| 删除
f| 文件',
	content_new text comment '新参数内容',
	content_old text comment '原参数内容',
	-- ///@create
	created_at datetime not null comment '创建时间 : ///@create',
	created_by varchar(32) not null comment '创建人',
	-- ///@update
	updated_at datetime not null comment '最后更新时间 : ///@update',
	updated_by varchar(32) comment '最后更新人',
	jpa_version int not null comment 'jpa_version',
	primary key (id)
) comment = 'bpm流程表';


-- bpm流程历史表
create table cls_bpm_process_his
(
	id bigint not null auto_increment comment '自增id',
	bpm_process_inst_cd varchar(100) not null comment 'bpm流程实例编码',
	bpm_process_key varchar(100) not null comment 'bpm流程key',
	-- ///@enumgen
	-- status_approving| 流程中
	-- status_approved| 已结案
	-- status_expired| 已过期
	-- status_rejected| 被踢退
	bpm_process_status varchar(100) not null comment 'bpm流程状态 : ///@enumgen
status_approving| 流程中
status_approved| 已结案
status_expired| 已过期
status_rejected| 被踢退',
	org varchar(12) not null comment '机构号',
	-- ///@enumgen
	-- c| 新增
	-- u| 更新
	-- d| 删除
	-- f| 文件
	opt_type char(1) not null comment '操作类型 : ///@enumgen
c| 新增
u| 更新
d| 删除
f| 文件',
	content_new text comment '新参数内容',
	content_old text comment '原参数内容',
	-- ///@create
	created_at datetime not null comment '创建时间 : ///@create',
	created_by varchar(32) not null comment '创建人',
	-- ///@update
	updated_at datetime not null comment '最后更新时间 : ///@update',
	updated_by varchar(32) comment '最后更新人',
	jpa_version int not null comment 'jpa_version',
	primary key (id)
) comment = 'bpm流程历史表';



