package cn.caijiajia.lendengine.service.lend.bo;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class LendHoldConfigExplicit {

    /**
     * 需要借款hold帐
     */
    private boolean lendHoldNeeded;

    public static LendHoldConfigExplicit needHold() {
        return of(true);
    }

    public static LendHoldConfigExplicit notHold() {
        return of(false);
    }

    private static LendHoldConfigExplicit of(boolean lendHoldNeeded) {
        LendHoldConfigExplicit result = new LendHoldConfigExplicit();
        result.lendHoldNeeded = lendHoldNeeded;
        return result;
    }
}
