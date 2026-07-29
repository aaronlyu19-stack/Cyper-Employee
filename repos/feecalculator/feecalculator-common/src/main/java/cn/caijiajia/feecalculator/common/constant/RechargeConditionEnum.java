package cn.caijiajia.feecalculator.common.constant;

import org.apache.commons.lang3.EnumUtils;

import java.util.ArrayList;
import java.util.List;


/**
 * <pre>
 * 回灌资方：没有条件时-走回灌逻辑
 *         有条件时：必须满足条件-走回灌逻辑
 * 非回灌资方：满足回灌条件即可-走回灌逻辑
 * </pre>
 * Created by maxinyu on 2021-11-18.
 */
public enum RechargeConditionEnum {

    CONDITION_IS_EARLY_SETTLE("isEarlySettle","提前结清"),
    CONDITION_IS_PRE_BUY_BACK("isPreBuyBack","是否回购前"),
    CONDITION_IS_OVER_DUE("isOverDue","是否逾期"),
    CONDITION_IS_EARLY_SINGLE("EARLY_SINGLE_FULL","提前还当期"),
    CONDITION_IS_NOT_HOLDING("isNotHolding","是否hold账"),
    CONDITION_REQUEST_PARAM_IS_NULL("reqParamIsNull","请求参数为空");

    RechargeConditionEnum(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }

    public static List<String> getEnumKeys() {
        List<String> enumKeys = new ArrayList<>();
        for(RechargeConditionEnum enumTemp : EnumUtils.getEnumList(RechargeConditionEnum.class)) {
            enumKeys.add(enumTemp.getKey());
        }
        return enumKeys;
    }

    public static RechargeConditionEnum getEnumByKey(String key) {
        for(RechargeConditionEnum enumTemp : EnumUtils.getEnumList(RechargeConditionEnum.class)) {
             if(enumTemp.getKey().equals(key)){
                 return enumTemp;
             }
        }
        return null;
    }


    private String key;
    private String desc;

    public String getKey() {
        return key;
    }

    public String getDesc() {
        return desc;
    }

}
