/**
 * Copyright 2021 bejson.com
 */
package cn.caijiajia.feecalculator.common.sparkling.input.lend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class AccountConfigs {

    /**
     * 出账日
     */
    private Integer outAccountDay;

    /**
     * 用户账单制还款日
     */
    private Integer repayDay;
}