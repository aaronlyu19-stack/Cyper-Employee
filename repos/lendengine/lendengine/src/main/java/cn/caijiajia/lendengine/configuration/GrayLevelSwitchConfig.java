package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.lendengine.constant.LendEngineGraySwitchFuncName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GrayLevelSwitchConfig {

    /**
     * 开关名称定义{@link LendEngineGraySwitchFuncName}
     */
    private Map<String, Boolean> grayLevelSwitchMap = new HashMap<>();
    ;

    /**
     * 是否打开新功能
     *
     * @param funcName
     * @return
     */
    public static Boolean isOn(String funcName, Configs configs) {
        try {
            GrayLevelSwitchConfig grayLevelSwitchConfig = configs.getGrayLevelSwitchConfig();
            if (grayLevelSwitchConfig == null) {
                return false;
            }
            if (grayLevelSwitchConfig.getGrayLevelSwitchMap() != null
                    && grayLevelSwitchConfig.getGrayLevelSwitchMap().containsKey(funcName)) {
                return grayLevelSwitchConfig.getGrayLevelSwitchMap().get(funcName);
            }
        } catch (Exception e) {
            log.warn("GrayLevelSwitchConfig配置发生异常...funcName :" + funcName, e);
        }
        return false;
    }
}
