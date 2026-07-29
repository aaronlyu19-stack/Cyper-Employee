package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

/**
 * 开关配置
 *
 * @author 付晓飞
 * @date 2022/11/18 2:20 下午
 */
@SwitchConf
@Getter
public class LESwitchConfig {

    /**
     * 断直连灰度开关（借款）
     * true:打开断直连灰度
     * false:关闭断直连灰度
     */
    @SwitchElement(name = "lendCutLineSwitch")
    private Boolean lendCutLineSwitch = false;

    /**
     * 断直连灰度开关
     * true:打开断直连灰度
     * false:关闭断直连灰度
     */
    @SwitchElement(name = "applyCutLineSwitch")
    private Boolean applyCutLineSwitch = false;

    /**
     * lendengine.exchange.lendResult开关处理
     */
    @SwitchElement(name = "lendengine_event_sdk_switch")
    private Integer leEventSdkSwitch = 1;

    /**
     * lendengine手动添加uid,loanLifeToken
     */
    @SwitchElement(name = "lendengine_add_flow_node_manual_switch")
    private Integer leManualAddFlowNo = 1;

}
