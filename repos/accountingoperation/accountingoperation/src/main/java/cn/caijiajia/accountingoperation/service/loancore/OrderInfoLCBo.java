package cn.caijiajia.accountingoperation.service.loancore;

import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.sunline.cls.param.enums.RepayMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @program loan
 * @description:
 * @author: moruihai
 * @create: 2020/04/30 16:31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderInfoLCBo {

    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 资方
     */
    private String bank;
    /**
     * 本金
     */
    private Integer principal;

    /**
     * 期数
     */
    private Integer stage;

    /**
     * 用户Id
     */
    private String uid;

    /**
     * 订单渠道
     */
    private String channel;
    /**
     * 产品
     */
    private String product;
    /**
     * 年华利率
     */
    private BigDecimal annualFeeRate;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 起息日
     */
    private Date firstInterestDate;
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

    private CalculationMethodEnum calculationMethod;

    /**
     * 只有 S 是成功态
     */
    private String orderStatusForLC;

    private String assetId;

    private List<StagePlanNewBo> stagePlanNewBos;

    private String productId;

    private String groupId;

    /**
     * 协议利率
     */
    private BigDecimal interestRate;

    /**
     * 客户订单号
     */
    private String cusOrderNo;

    private String productGroupCd;

    private String productCd;

    private String productSubCd;

    private RepayMethod repayMethod;
}
