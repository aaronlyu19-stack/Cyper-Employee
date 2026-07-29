package cn.caijiajia.repayengine.service.test.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/9/2
 */
@Getter
public enum ConfplusUDefineEnum {
    /**
     * 试算2.0全开启
     */
    FEE_CALCULATOR_TRIAL_V2_ENABLED("repayengine_gray_api_for_feecalculator_Trial", "repayengine_gray_api_for_feecalculator_Trial_all_enabled.json"),
    ;

    private final String fileName;
    private final String configName;

    ConfplusUDefineEnum(String configName, String fileName) {
        this.configName = configName;
        this.fileName = fileName;
    }
}
