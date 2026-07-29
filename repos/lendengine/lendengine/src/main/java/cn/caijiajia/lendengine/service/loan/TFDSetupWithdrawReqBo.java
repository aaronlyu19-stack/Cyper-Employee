package cn.caijiajia.lendengine.service.loan;

import cn.sunline.cls.param.enums.RepayMethod;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @program loan
 * @description:
 * @author: moruihai
 * @create: 2020/04/27 15:55
 */
@Data
public class TFDSetupWithdrawReqBo extends CreateOrderRequest {

    private String contractNo;

    private String productGroupCd;

    private String productCd;

    private String productSubCd;

    /**
     * 客户风险定价
     */
    private BigDecimal riskIntRate;
    /**
     * 资金方靠档利率
     */
    private BigDecimal fundDepIntRate;
    /**
     * 资金方成本利率
     */
    private BigDecimal fundCostIntRate;

    private RepayMethod repayMethod;

    /**
     * 协议利率
     */
    private BigDecimal interestRate;

    /**
     * 借款申请时间
     */
    private Date applyDate;

    /**
     * 一次性还本付息时 上送周期数值
     */
    private Integer cycleInterval;

    /**
     * 是否为联合贷
     * Y:是
     * N:否
     */
    private Boolean jointLoan;

}
