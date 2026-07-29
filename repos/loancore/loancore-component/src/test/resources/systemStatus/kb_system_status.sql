-- zhxloancore_0.kb_system_status definition

CREATE TABLE `kb_system_status` (
                                    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
                                    `org` varchar(12) NOT NULL COMMENT '机构号',
                                    `business_date` date NOT NULL COMMENT '系统联机服务日期',
                                    `process_date` date NOT NULL COMMENT '批量处理日期',
                                    `last_process_date` date NOT NULL COMMENT '上一批量日期',
                                    `grace_time` datetime DEFAULT NULL COMMENT '宽限时间',
                                    `mtn_date` datetime DEFAULT NULL COMMENT '上次维护日期',
                                    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    `created_by` varchar(32) DEFAULT NULL COMMENT '创建人',
                                    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
                                    `updated_by` varchar(32) DEFAULT NULL COMMENT '最后修改人',
                                    `jpa_version` int(11) NOT NULL DEFAULT '0' COMMENT '乐观锁版本号'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统状态表';

INSERT INTO kb_system_status (id,org, business_date, process_date, last_process_date, grace_time, mtn_date, created_at, created_by, updated_at, updated_by, jpa_version)
VALUES(1,'ZHX', '2025-05-13', '2025-05-12', '2025-05-11', NULL, NULL, '2025-05-13 17:04:56', 'SYS_AUTO', '2025-05-13 18:18:09', 'SYS_AUTO', 1);