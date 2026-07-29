/**
  * Copyright 2021 bejson.com 
  */
package cn.caijiajia.feecalculator.common.sparkling.input.lend;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class CustomerInterestConfig {

    /**
     * 利率范围，最小值
     */
    private Double interestRateRangeMin;

    /**
     * 利率范围，最大值
     */
    private Double interestRateRangeMax;

    /**
     * 是否调减首期
     */
    private Boolean firstStageAdjust;

    /**
     * 调减成分，保费：WARRANTY_FEE  手续费：FEE
     */
    private List<String> adjustIngredientPart;
}