package cn.caijiajia.lendengine.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author limingliang
 */
@Setter
@Getter
public class LendAuditExtend {

    /**
     * lendengine流程版本号，bizFLow灰度使用
     */
    private String leFlowIdentifier;

    /**
     * lendengine流程业务流水号
     */
    private String leFlowBizSerial;

}
