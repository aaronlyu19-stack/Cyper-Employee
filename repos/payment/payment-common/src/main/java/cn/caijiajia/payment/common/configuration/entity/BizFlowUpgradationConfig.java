package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BizFlowUpgradationConfig {

    /**
     * bizflow 1.5 key
     */
    private String bizFlowKey;

    /**
     * 灰度开关
     */
    private FunSwitchCode funSwitchCode;

}
