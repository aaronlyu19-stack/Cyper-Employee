package cn.caijiajia.lendengine.service.lendrecord;

import lombok.Getter;

/**
 * @Auther: houjun
 * @Date: 2018/5/31 14:03
 * @Description:
 */
public enum LendStatus {

    /**
     * lendStatus
     */
    init("初始化"),
    dockingAuditing("资方审核中"),
    dockingAudited("资方审核通过"),
    dockingRejected("资方审核拒绝"),
    lent("已放款"),
    lending("放款中"),
    lendFailed("放款失败");

    @Getter
    private String caption;

    private LendStatus(String caption) {
        this.caption = caption;
    }

    public static boolean isLent(String value) {
        return lent.name().equals(value);
    }

    public static boolean isLent(LendStatus value) {
        return lent.equals(value);
    }

    public static boolean isLending(String value) {
        return lending.name().equals(value);
    }

    public static boolean isLending(LendStatus value) {
        return lending.equals(value);
    }

    public static boolean isLendFailed(String value) {
        return lendFailed.name().equals(value);
    }

    public static boolean isLendFailed(LendStatus value) {
        return lendFailed.equals(value);
    }

    public boolean isLent() {
        return lent.equals(this);
    }

    public boolean isLending() {
        return lending.equals(this);
    }

    public boolean isLendFailed() {
        return lendFailed.equals(this);
    }
}
