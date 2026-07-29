package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 数据迁移明细
 * Description: 数据迁移明细
 * Copyright: 数禾科技 Copyright(c) 2024-11-21
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "data_migrate_detail")
public class DataMigrateDetail {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 任务id
     */
    private Long taskId;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 业务主键
     */
    private String bizKey;
    /**
     * 动态列数据
     */
    private String dynamicFields;
    /**
     * 执行状态：INIT（初始化）、PROCESSING（处理中）、SUCCESS（同步成功）、FAILED（同步失败）
     */
    private String handleStatus;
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
}
