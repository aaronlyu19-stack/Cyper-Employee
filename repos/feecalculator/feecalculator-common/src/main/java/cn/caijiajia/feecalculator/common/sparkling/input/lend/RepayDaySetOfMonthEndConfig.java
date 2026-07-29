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
public class RepayDaySetOfMonthEndConfig {

    /**
     * 还款日类型
     */
    private String type;

    /**
     * 还款日
     */
    private Integer repayDay;

    /**
     * 放款日
     */
    private List<String> loanDay;
}