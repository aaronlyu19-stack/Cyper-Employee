package cn.caijiajia.lendengine.service.lend.bo;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class LendHoldDecisionResult {

    /**
     * 需要借款hold帐
     */
    private boolean lendHoldNeeded;

    public static LendHoldDecisionResult needHold() {
        return of(true);
    }

    public static LendHoldDecisionResult notHold() {
        return of(false);
    }

    private static LendHoldDecisionResult of(boolean lendHoldNeeded) {
        LendHoldDecisionResult result = new LendHoldDecisionResult();
        result.lendHoldNeeded = lendHoldNeeded;
        return result;
    }
}
