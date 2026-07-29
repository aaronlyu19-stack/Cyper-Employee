package cn.caijiajia.lendengine.service.lendapply;

import lombok.Getter;

/**
 * 借款申请hold账枚举
 *
 * @author gyk
 * @date 2024/08/20 10:53 AM
 */
public enum LendHoldResult {

    continueLend("继续放款"),

    pushHold("推单hold帐"),

    pushFail("置为失败"),
    ;
    @Getter
    private String caption;

    private LendHoldResult(String caption) {
        this.caption = caption;
    }


    public static boolean isPushHold(LendHoldResult value) {
        return pushHold.equals(value);
    }

    public static boolean isContinueLend(LendHoldResult value) {
        return continueLend.equals(value);
    }

    public static boolean isPushFail(LendHoldResult value) {
        return pushFail.equals(value);
    }
}
