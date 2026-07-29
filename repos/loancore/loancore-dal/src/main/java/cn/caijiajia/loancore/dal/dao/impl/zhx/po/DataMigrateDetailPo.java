package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * Title: 数据迁移明细
 * Description: 数据迁移明细
 * Copyright: 数禾科技 Copyright(c) 2025-03-16
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "data_migrate_detail")
public class DataMigrateDetailPo extends BasePo {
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
}
