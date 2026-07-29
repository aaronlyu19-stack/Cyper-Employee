package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 数据迁移任务
 * Description: 数据迁移任务
 * Copyright: 数禾科技 Copyright(c) 2024-11-27
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "data_migrate_task")
public class DataMigrateTask {
    /**
     * 主键id
     */
    @Id
    private Long id;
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
     * 创建人
     */
    private String createdBy;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 最后更新时间
     */
    private Date updatedAt;
    /**
     * 更新人
     */
    private String updatedBy;
    /**
     * 任务类型：ARCH_HBASE（归档hbase）、FIX_UID（修复uid）
     */
    private String taskType;
    /**
     * 分区
     */
    private String partition;
}
