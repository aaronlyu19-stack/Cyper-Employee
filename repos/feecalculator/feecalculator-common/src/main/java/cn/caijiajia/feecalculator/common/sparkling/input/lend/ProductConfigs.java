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
public class ProductConfigs {
    /**
     * 产品类型；"D|订单制", "Z|账单制"
     */
    private String productGroupType;

    /**
     * 还款方式； "AP|等额本金", "AI|等额本息","AI_BY_DAY|等额本息",
     * "XF|等本等费", "IF|先息后本", "OT|一次性还本付息"
     */
    private String repayMethod;

    /**
     * 还款免息标识；"Y|是", "N|否"
     */
    private String repayFreeIntInd;

    /**
     * 免息期数列表，空则默认全部免息
     */
    private List<Integer> freeFeeStages;

    /**
     * 周期间隔天数
     */
    private Integer cycleIntervalDays;

    /**
     * 等额本息调整规则；"A|首期调整"
     */
    private String adjustmentRules;
}