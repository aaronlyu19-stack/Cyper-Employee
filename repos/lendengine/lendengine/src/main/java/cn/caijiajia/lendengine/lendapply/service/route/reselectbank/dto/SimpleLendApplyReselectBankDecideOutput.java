package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class SimpleLendApplyReselectBankDecideOutput {
    /**
     * 停止轮询的原因
     */
    private String stopPollingReason;

    /**
     * 停止轮询
     */
    private boolean stopPolling;

    public static SimpleLendApplyReselectBankDecideOutput of(boolean stopPolling, String stopPollingReason) {
        SimpleLendApplyReselectBankDecideOutput output = new SimpleLendApplyReselectBankDecideOutput();
        output.stopPolling = stopPolling;
        output.stopPollingReason = stopPollingReason;
        return output;
    }
}
