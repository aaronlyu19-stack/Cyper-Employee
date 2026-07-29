package cn.caijiajia.lendengine.configuration;

import lombok.Getter;
import lombok.Setter;

/**
 * @author limingliang
 */
@Getter
@Setter
public class CreditAgreementConfig {

    /**
     * 协议生成接口调用超时熔断时间(毫秒)
     */
    private Integer productContractCreateFuseTimeoutTime = 500;

    /**
     * 协议补签阶段
     */
    private String productScenes;

}
