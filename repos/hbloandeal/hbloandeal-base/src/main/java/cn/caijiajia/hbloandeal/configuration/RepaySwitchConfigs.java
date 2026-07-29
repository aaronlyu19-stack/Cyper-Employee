package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

@SwitchConf
@Getter
public class RepaySwitchConfigs {

    /**
     * 重新签约开关处理
     */
    @SwitchElement(name = "hbloandeal_resign_new_switch")
    private Integer resignNewSwitch = 1;

    /**
     * api渠道获取方式开关
     */
    @SwitchElement(name = "apiChannelFilterNewMethodSwitch")
    private Boolean apiChannelFilterNewMethodSwitch = false;
}
