
package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;


@SwitchConf
@Getter
public class EventSdkSwitchConfigs {

    /**
     * hbloandeal.exchange.repayMsgWithScene开关处理
     */
    @SwitchElement(name = "hbloandeal_repay_result_event_switch")
    private Integer repayMsgEventSwitch = 1;
}
