/**
 * Copyright 2021 bejson.com
 */
package cn.caijiajia.feecalculator.common.sparkling.input.lend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Auto-generated: 2021-05-27 16:5:40
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Lend {
    private String bizSerial;
    private String uid;
    private Integer principal;
    private BigDecimal annualFeeRate;
    private Integer totalStage;
    private Date lendDate;
    private String bank;
    private String assetId;
    private String businessType;
    private String lendTrialScene;

    /**
     * 优惠券
     */
    private Coupon coupon;

    /**
     * 资方还款计划，若有值则不再计算直接返回
     */
    private List<BankStagePlans> bankStagePlans;

    /**
     * 账户配置信息
     */
    private AccountConfigs accountConfigs;

    /**
     * 资方配置
     */
    private FundConfigs fundConfigs;

    /**
     * 产品配置
     */
    private ProductConfigs productConfigs;
}