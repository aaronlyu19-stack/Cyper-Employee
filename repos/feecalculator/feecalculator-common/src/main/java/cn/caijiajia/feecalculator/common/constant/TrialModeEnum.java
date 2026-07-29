package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TrialModeEnum {

    NORMAL("按原始还款试算方式计算"),
    SHUHE_TRIAL("按数禾还款试算方式计算"),
    RECHARGE_TRIAL("按资方回灌计划计算");

    private String desc;

    public static TrialModeEnum getTrialModeEnum(String trialMode) {
        for (TrialModeEnum trialModeEnum : TrialModeEnum.values()) {
            if (trialModeEnum.name().equals(trialMode)) {
                return trialModeEnum;
            }
        }
        return null;
    }
}
