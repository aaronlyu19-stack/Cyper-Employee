package cn.caijiajia.accountingoperation.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 挂帐信息修改工单表
 * Description: 挂帐信息修改工单表
 * Copyright: 数禾科技 Copyright(c) 2024-10-23
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "charge_up_info_update_work_order")
public class ChargeUpInfoUpdateWorkOrder {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 工单号
     */
    private String workOrderNo;
    /**
     * 任务号
     */
    private String taskNo;
    /**
     * 修改总条数
     */
    private Integer updateCount;
    /**
     * 状态
     */
    private String status;
    /**
     * 踢退原因
     */
    private String rejectReason;
    /**
     * 操作人
     */
    private String operator;
    /**
     * 操作日期
     */
    private Date operateDate;
    /**
     * 审核人
     */
    private String auditor;
    /**
     * 审核日期
     */
    private Date auditDate;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 文件路径
     */
    private String pathList;
    /**
     * 请求场景
     */
    private String requestScene;
}
