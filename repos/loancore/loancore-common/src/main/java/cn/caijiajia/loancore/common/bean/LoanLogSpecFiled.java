package cn.caijiajia.loancore.common.bean;


import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * LoanLogSpecFiled
 */
/**
 * LoanLog 对象
 */
@Getter
@Setter
public class LoanLogSpecFiled {

    private Integer schRefundAmt;

    private Integer refundAmt;

    private String refundChannel;

    private String incomeSerial;

    private String batchNo;

    private Date transDate;

    private Integer instantDiscountUse;

    private Integer marketingRefundAmt;

    private String refundType;

    /**
     * 还款渠道
     */
    private String channel;

    /**
     * 订单还款总金额
     */
    private BigDecimal repayAmount;

    /**
     * 返现明细
     */
    private String rebateDetails;
    /**
     * 资方入账时间
     */
    private Date dockingIncomeDate;
    /**
     * 是否支持双担保
     * true表示支持，false表示不支持
     */
    private Boolean useDoubleGuarantee;

}
