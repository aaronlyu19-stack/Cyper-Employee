package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.hbloandeal.bo.SwitchEnum;
import lombok.*;

import java.util.Map;

/**
 * @ClassName SwitchConfig
 * @Author wangzhenbin
 * @Date 2019/3/20 9:32 AM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwitchConfig {

    private Map<String, String> functionSwitch;

    private static final String ON = "on";

    /**
     * @param switchEnum 功能名称
     * @return 返回true 为打开
     */
    public static boolean onOff(SwitchEnum switchEnum, Configs configs) {
        SwitchConfig switchConfig = configs.getSwitchConfig();
        if (switchConfig == null || switchConfig.getFunctionSwitch() == null) {
            return false;
        }
        String val = switchConfig.getFunctionSwitch().get(switchEnum.getFuncName());
        if (ON.equals(val)) {
            return true;
        }
        return false;
    }
}
