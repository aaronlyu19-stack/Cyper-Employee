/**
  * Copyright 2021 bejson.com 
  */
package cn.caijiajia.feecalculator.common.sparkling.input.lend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Auto-generated: 2021-05-27 16:13:39
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundConfigs {
    /**
     * 资方利率
     */
    private BigDecimal capitalIRR;

    /**
     * 还款计划回灌
     */
    private String rechargeType;

    /**
     * 是否有担保费
     */
    private Boolean containWarrantyFee;

    /**
     * 是否使用资方放款试算
     */
    private Boolean capitalLendTrial;

    /**
     * 对客还款日与对资还款日关系
     */
    private String repayDayRelationToGuest;

    /**
     * 放款优惠券生效余额成分
     */
    private List<String> couponEffectiveBalance;

    /**
     * 还款优惠券生效余额成分
     */
    private List<String> repayCouponEffectiveBalance;

    /**
     * 减一日息相关配置
     */
    private CustomerInterestConfig customerInterestConfig;

    /**
     * 月末放款调整配置
     */
    private RepayDaySetOfMonthEndConfig repayDaySetOfMonthEndConfig;

    /**
     * 还款方式
     */
    private String assetRepayChannel;


    /**
     * 资方收费上限
     */
    private BigDecimal maxRate;

    /**
     * 资方利率限制口径
     */
    private String rateCaliber;
}