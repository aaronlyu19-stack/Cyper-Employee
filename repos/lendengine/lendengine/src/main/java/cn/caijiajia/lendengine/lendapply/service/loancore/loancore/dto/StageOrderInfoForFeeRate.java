package cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto;

import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author limingliang
 */
@Data
public class StageOrderInfoForFeeRate {

    /**
     * 分期计划列表
     */
    private List<StageOrderInfo.PlanInfo> planInfoList;
    /**
     * 资方
     */
    private String bank;
    /**
     * 资金包
     */
    private String assetId;

    /**
     * 利息部分期利率(不含保费)
     */
    private BigDecimal feeRate;
    /**
     * 订单实际年化费率
     * 资金方靠档利率
     * 接口返回 值为 loancoreAnnualFeeRate * 100
     */
    private BigDecimal annualFeeRate;
    /**
     * 借款时的用户年化费率
     * 值为 null 时和说明,和订单实际年化费率相等
     * 客户风险定价
     * 接口返回 值为 loancoreOriginAnnualFeeRate * 100
     *
     * @see #annualFeeRate
     */
    private BigDecimal originAnnualFeeRate;
    /**
     * 订单实际年化费率
     * 资金方靠档利率
     * 数据库实际存储值
     */
    private BigDecimal loancoreAnnualFeeRate;

    /**
     * 资金成本IRR
     * 资金方成本利率
     */
    private BigDecimal capitalIRR;

    /**
     * 本金
     */
    private Integer principal;
    /**
     * 分期数
     */
    private Integer stage;

    /**
     * 担保费
     */
    private Integer warrantyFee;
    /**
     * 待还担保费
     */
    private Integer leftWarrantyFee;

    /**
     * 算费方式
     * 计算期利率用,其他场景勿用
     */
    private String calculationMethodForFeeRate;

    private Date firstInterestDate;

}
