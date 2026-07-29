package cn.caijiajia.accountingoperation.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 挂帐流水信息更改表
 * Description: 挂帐流水信息更改表
 * Copyright: 数禾科技 Copyright(c) 2024-10-24
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "charge_up_info_update_pending")
public class ChargeUpInfoUpdatePending {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 银行流水号
     */
    private String bankSerial;
    /**
     * 转账金额
     */
    private Integer transAmount;
    /**
     * 摘要
     */
    private String abstr;
    /**
     * 付方名称
     */
    private String paymentName;
    /**
     * 付方账号
     */
    private String paymentAccount;
    /**
     * 还款渠道
     */
    private String channel;
    /**
     * 状态
     */
    private String status;
    /**
     * 挂账日期
     */
    private Date chargeUpDate;
    /**
     * 工单号
     */
    private String workNo;
    /**
     * 溢缴款金额
     */
    private Integer overFlowAmount;
    /**
     * 预约匹配备注类型
     */
    private String newMatchRemarkType;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 预约匹配备注
     */
    private String matchRemark;
    /**
     * 修改后预约匹配备注
     */
    private String newMatchRemark;
    /**
     * 还款人uid
     */
    private String repayUid;
    /**
     * 修改后还款人uid
     */
    private String newRepayUid;
    /**
     * 请求体
     */
    private String request;
}
