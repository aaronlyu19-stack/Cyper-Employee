package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * @Auther: houjun
 * @Date: 2018/6/15 13:13
 * @Description:
 */
public enum LendStatusCode {
    rejected("审核拒绝"),
    lent("已放款"),
    lendFailed("放款失败"),
    lending("放款中");

    @Getter
    private String caption;

    private LendStatusCode(String caption) {
        this.caption = caption;
    }

    public static boolean isRejected(String value) {
        return rejected.name().equals(value);
    }

    public static boolean isRejected(LendStatusCode value) {
        return rejected.equals(value);
    }

    public boolean isRejected() {
        return rejected.equals(this);
    }

    public static boolean isLent(String value) {
        return lent.name().equals(value);
    }

    public static boolean isLent(LendStatusCode value) {
        return lent.equals(value);
    }

    public boolean isLent() {
        return lent.equals(this);
    }

    public static boolean isLendFailed(String value) {
        return lendFailed.name().equals(value);
    }

    public static boolean isLendFailed(LendStatusCode value) {
        return lendFailed.equals(value);
    }

    public boolean isLendFailed() {
        return lendFailed.equals(this);
    }
}
