package cn.caijiajia.accountingoperation.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 线下还款流水关系表
 * Description: 线下还款流水关系表
 * Copyright: 数禾科技 Copyright(c) 2025-02-21
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "offline_repay_charge_relation")
public class OfflineRepayChargeRelation {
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
     * 预约号
     */
    private String reserveNo;
    /**
     * 还款组
     */
    private String groupNo;
    /**
     * RE扣款单号
     */
    private String deductNo;
    /**
     * 还款单下流水匹配顺序
     */
    private Integer sequence;
    /**
     * 非空 扣款单对应唯一交易流水号
     */
    private String bankSerial;
    /**
     * 还款金额
     */
    private Integer repayAmount;
    /**
     * 状态
     */
    private String status;
    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 入账金额
     */
    private Integer deductAmount;
}
