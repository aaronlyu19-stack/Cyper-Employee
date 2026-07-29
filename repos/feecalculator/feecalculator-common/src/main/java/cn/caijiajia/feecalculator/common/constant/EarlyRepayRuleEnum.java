package cn.caijiajia.feecalculator.common.constant;


import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * @author 1+7
 * @date 2024/1/18 下午8:31
 */
@AllArgsConstructor
@Getter
public enum EarlyRepayRuleEnum {

    BY_FULL("全收",false),
    BY_CUST_IRR("按定价按日计息",true),
    BY_HIGHEST_IRR("按挡板按日计息",true),
    ;

    private String desc;
    private boolean calcByDay;

    /**
     * 按日计息规则
     *
     * @return
     */
    public static List<String> calcByDayRule() {
        return Lists.newArrayList(BY_CUST_IRR.name(), BY_HIGHEST_IRR.name());
    }
}
