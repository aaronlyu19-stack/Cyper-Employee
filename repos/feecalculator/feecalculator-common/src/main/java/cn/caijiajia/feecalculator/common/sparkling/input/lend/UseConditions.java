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
 * sparkling入参对应对象
 * Auto-generated: 2021-05-27 16:13:39
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UseConditions {

    /**
     * 优惠方式
     * 息费打折：RATEOUT
     * 额度免息：LIMITCUT
     * 期数免息：PERIODCUT
     * 天数免息：DAYSCUT
     */
    private String offerType;

    /**
     * 优惠期数类型（FRONT, BACK）
     */
    private String offerPeriodsType;

    /**
     * 优惠期数
     */
    private Integer offerPeriods;

    /**
     * 利率下限
     */
    private BigDecimal discountRatioLimitValue;

    /**
     * 免息额度，单位：分
     */
    private BigDecimal redeemLimitAmt;

    /**
     * 折扣,eg:0.25，打75折
     */
    private BigDecimal discountRatioValue;

    /**
     * 优惠券面额，单位：分
     */
    private BigDecimal redeemAmtMaxLimit;

    /**
     * 优惠券金额 (单位 元)
     */
    private BigDecimal fenToYuanValue;

    /**
     * 免息天数
     */
    private Integer freeDays;

    /**
     * 固定利率
     */
    private BigDecimal fixedRate;

    /**
     * 是否支持返现
     */
    private Boolean rebate;

    /**
     * 优惠券减免成分类型
     */
    private List<String> effectiveComponentList;

    /**
     * 息费券优惠上限类型；单期优惠上限：SINGLE 总优惠上限：TOTAL
     */
    private String redeemType;

}