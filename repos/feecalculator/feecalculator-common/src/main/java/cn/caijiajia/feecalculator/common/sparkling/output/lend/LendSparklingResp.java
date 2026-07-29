/**
  * Copyright 2021 bejson.com 
  */
package cn.caijiajia.feecalculator.common.sparkling.output.lend;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Auto-generated: 2021-06-02 14:50:10
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendSparklingResp {

    private List<TrialStagePlan> trialPlans;
    private Ext ext;
    private BigDecimal calcAnnualFeeRate;
    // 优惠券生效类型
    private String couponEffectiveType;

}