package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 借款订单表
 * Description: 借款订单表
 * Copyright: 数禾科技 Copyright(c) 2024-09-20
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "bus_lend_order")
public class LendOrder {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 渠道交易号
     */
    private String serial;
    /**
     * API渠道
     */
    private String channel;
    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 内部用户id
     */
    private String uid;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 额度
     */
    private Long amount;
    /**
     * 期数
     */
    private Integer stage;
    /**
     * 借款用途
     */
    private String purpose;
    /**
     * 借款状态
     */
    private String loanStatus;
    /**
     * 审核状态
     */
    private String auditStatus;
    /**
     * 失败描述
     */
    private String message;
    /**
     * 银行卡号
     */
    private String bankCardNo;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 借款日期
     */
    private Date lendDate;
    /**
     * 验证码
     */
    private String vcode;
    /**
     * 扩展属性
     */
    private String extInfo;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 放款时间
     */
    private Date lentTime;
    /**
     * 结清时间
     */
    private Date payOffTime;
    /**
     * 渠道订单号
     */
    private String channelOrderNo;
}
