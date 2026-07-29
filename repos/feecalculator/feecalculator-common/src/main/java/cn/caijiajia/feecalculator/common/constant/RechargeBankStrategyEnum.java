package cn.caijiajia.feecalculator.common.constant;

import org.apache.commons.lang3.EnumUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-11-18.
 */
public enum RechargeBankStrategyEnum {

    /**
     * 调用commonRepayTrial
     */
    STRATEGY_A_GET_BANK_TRIAL_PLAN(10, "QUERY_BANK_PLAN_LIST","获取资方回灌计划"),// 分润类commonRepayTrial、PACFC
    STRATEGY_B_REPAY_PLAN_NOS(20,"MAPPING_PLAN_NOS","还款分期号优化"),// 逾期纵向入账
    /**
     * 只调一次资方试算，下次直接从配置map中获取
     */
    STRATEGY_C_CONFIG_BANK_TRIAL_PLAN(30,"CONFIG_BANK_TRIAL_PLAN","配置返回回灌计划"),// 海尔消金commonRepayTrial 取configMap

    STRATEGY_D_CALL_PF_REPAY_TRAIL(40,"FUNDCORE_TRIAL","调资方本息试算"),
    STRATEGY_E_GET_BANK_TRIAL_PLAN(50,"QUERY_BANK_PLAN_LIST_BY_AMOUNT","获取资方回灌计划"),// 富民灵活还款commonRepayTrial
    STRATEGY_F_EARLY_SETTLE_INCOME_LONGITUDINAL(60,"EARLY_SETTLE_INCOME_LONGITUDINAL","提前结清纵向入账"),// 振兴纵向入账
    ;

    RechargeBankStrategyEnum(Integer order, String key, String desc) {
        this.order = order;
        this.key = key;
        this.desc = desc;
    }

    public static List<String> getEnumKeys() {
        List<String> enumKeys = new ArrayList<>();
        for(RechargeBankStrategyEnum enumTemp : EnumUtils.getEnumList(RechargeBankStrategyEnum.class)) {
            enumKeys.add(enumTemp.getKey());
        }
        return enumKeys;
    }

    public static RechargeBankStrategyEnum getEnumByKey(String key) {
        for(RechargeBankStrategyEnum enumTemp : EnumUtils.getEnumList(RechargeBankStrategyEnum.class)) {
             if(enumTemp.getKey().equals(key)){
                 return enumTemp;
             }
        }
        return null;
    }


    private Integer order;
    private String key;
    private String desc;

    public Integer getOrder() {
        return order;
    }

    public String getKey() {
        return key;
    }

    public String getDesc() {
        return desc;
    }

}
