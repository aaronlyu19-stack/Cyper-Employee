package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
public class LoanLogDO extends BaseDO {
    private String uid;
    private String billNo;
    private Integer eventId;
    private String logUnionId;
    private String adjustId;
    private LoanEventEnum adjustType;
    private AdjustStatus adjustStatus;
    private OverDueStage preOverdueStatus;
    private OverDueStage postOverdueStatus;
    private LoanStatus preLoanStatus;
    private LoanStatus postLoanStatus;
    private OverDueStage preCutdayExceedStatus;
    private OverDueStage postCutdayExceedStatus;
    private String orderId;
    private Integer loanPrin;
    private String bizType;
    private String bank;
    private String productCd;
    private Integer initTerm;
    private BigDecimal intRate;
    /**
     * 资金方成本利率(保费切线)
     */
    private BigDecimal fundCostIntRate;
    private LocalDate lendingDate;
    private LocalDateTime orderCreateTime;
    private String assetId;
    private String lendFundId;
    private Integer refundedAmount;
    private String refundChannel;
    private Integer depositBal;
    private Integer repayAmount;
    private String channel;
    private String inComeserial;
    private String workOrderType;
    private Integer overdueDays;
    private String batchNo;
    private String coupInfo;
    private LocalDate transDate;
    private String extInfo;
    private String refundType;
    private String rebateDetails;
    private LocalDateTime dockingIncomeDate;
    private String adjustTerm;
    /**
     * 结清类型
     */
    private PaidOutType paidOutType;
    /**
     * 借款期数
     */
    private Integer loanTerm;

    /**
     * 原业务流水号
     */
    private String oriBizSerial;
}
