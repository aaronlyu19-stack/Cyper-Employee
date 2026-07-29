package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 数据迁移任务
 * Description: 数据迁移任务
 * Copyright: 数禾科技 Copyright(c) 2025-03-16
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "data_migrate_task")
public class DataMigrateTaskPo extends BasePo {
    /**
     * 数据来源：hive
     */
    private String dataSource;
    /**
     * 数据库名
     */
    private String dbName;
    /**
     * 数据表名
     */
    private String tableName;
    /**
     * 数据表列数据（逗号隔开）
     */
    private String fileds;
    /**
     * 执行状态：INIT（初始化）、PROCESSING（处理中）、SUCCESS（同步成功）、FAILED（同步失败）
     */
    private String handleStatus;
    /**
     * 执行时间
     */
    private Date handleTime;
    /**
     * 总条数
     */
    private Integer totalNumber;
    /**
     * 备注
     */
    private String comment;
    /**
     * 任务类型：ARCH_HBASE（归档hbase）、FIX_UID（修复uid）
     */
    private String taskType;

}
