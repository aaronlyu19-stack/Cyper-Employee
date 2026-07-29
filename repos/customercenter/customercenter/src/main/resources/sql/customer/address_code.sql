/*
 客户中心：省市区国标码信息表
*/

CREATE TABLE `address_code` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code_type` varchar(45) DEFAULT NULL COMMENT '代码类型（PROVINCE、CITY、AREA）',
  `code` varchar(45) DEFAULT NULL  COMMENT '编码',
  `address` varchar(45) DEFAULT NULL  COMMENT '地址',
  `parent_code` varchar(45) DEFAULT NULL  COMMENT '父级编码',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC  COMMENT='省市区国标码信息表';