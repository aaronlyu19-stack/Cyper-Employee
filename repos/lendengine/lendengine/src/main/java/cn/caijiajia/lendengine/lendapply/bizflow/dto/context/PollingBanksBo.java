package cn.caijiajia.lendengine.lendapply.bizflow.dto.context;

import lombok.Getter;
import lombok.Setter;

/**
 * 轮询资金包
 *
 * @author gyk
 * @date 2024/5/29 8:59 PM
 */
@Getter
@Setter
public class PollingBanksBo {

    /**
     * 资方code
     */
    private String bank;


    /**
     * 资产code
     */
    private String assetId;

    /**
     * 是否已经轮询过
     * true 轮询过 false 未轮询过
     */
    private boolean isPolling;


}

