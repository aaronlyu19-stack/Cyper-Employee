package cn.caijiajia.lendengine.service.lendapply;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 10:52
 * @Description:
 */
public enum LendApplyStatus {

    /**
     * lendApplyStatus
     */
    init("初始"),
    confirmed("已确认"),
    canceled("已取消"),
    crediting("授信中"),
    audited("审核通过"),
    rejected("审核拒绝"),
    signing("签约中"),
    auditing("审核中"),
    equityHold("权益hold账"),
    lent("已放款"),
    lending("放款中"),
    lendFailed("放款失败"),
    pushHold("推单hold帐"),
    lendHold("借款hold帐"),
    payoff("结清"),
    ;
    @Getter
    private String caption;

    private LendApplyStatus(String caption) {
        this.caption = caption;
    }

    /**
     * 获取所有非终态状态
     *
     * @return 所有非终态借款申请状态
     */
    public static List<String> getNonFinalStatuses() {
        List<LendApplyStatus> finalStatuses = Arrays.asList(rejected, lent, lendFailed);
        return Arrays.stream(LendApplyStatus.values())
                .filter(status -> !finalStatuses.contains(status))
                .map(LendApplyStatus::name)
                .collect(Collectors.toList());
    }


    public static boolean isInit(String value) {
        return init.name().equals(value);
    }

    public static boolean isInit(LendApplyStatus value) {
        return init.equals(value);
    }

    public static boolean isConfirmed(String value) {
        return confirmed.name().equals(value);
    }

    public static boolean isConfirmed(LendApplyStatus value) {
        return confirmed.equals(value);
    }

    public static boolean isCanceled(String value) {
        return canceled.name().equals(value);
    }

    public static boolean isCanceled(LendApplyStatus value) {
        return canceled.equals(value);
    }

    public static boolean isAudited(String value) {
        return audited.name().equals(value);
    }

    public static boolean isAudited(LendApplyStatus value) {
        return audited.equals(value);
    }

    public static boolean isRejected(String value) {
        return rejected.name().equals(value);
    }

    public static boolean isRejected(LendApplyStatus value) {
        return rejected.equals(value);
    }

    public static boolean isAuditing(String value) {
        return auditing.name().equals(value);
    }

    public static boolean isAuditing(LendApplyStatus value) {
        return auditing.equals(value);
    }

    public static boolean isSigning(String value) {
        return signing.name().equals(value);
    }

    public static boolean isSigning(LendApplyStatus value) {
        return signing.equals(value);
    }

    public static boolean isLent(String value) {
        return lent.name().equals(value);
    }

    public static boolean isLent(LendApplyStatus value) {
        return lent.equals(value);
    }

    public static boolean isPayOff(LendApplyStatus value) {
        return payoff.equals(value);
    }

    public static boolean isPayOff(String value) {
        return payoff.name().equals(value);
    }

    public static boolean isLending(String value) {
        return lending.name().equals(value);
    }

    public static boolean isLending(LendApplyStatus value) {
        return lending.equals(value);
    }

    public static boolean isLendFailed(String value) {
        return lendFailed.name().equals(value);
    }

    public static boolean isLendFailed(LendApplyStatus value) {
        return lendFailed.equals(value);
    }

    public static boolean isLendHold(String value) {
        return lendHold.name().equals(value);
    }

    public static boolean isLendHold(LendApplyStatus value) {
        return lendHold.equals(value);
    }

    public static boolean isPushHold(String value) {
        return pushHold.name().equals(value);
    }

    public static boolean isPushHold(LendApplyStatus value) {
        return pushHold.equals(value);
    }

    public static boolean isCrediting(String value) {
        return crediting.name().equals(value);
    }

    public static boolean isCrediting(LendApplyStatus value) {
        return crediting.equals(value);
    }

    public static boolean isEquityHold(String value) {
        return equityHold.name().equals(value);
    }

    public static boolean isEquityHold(LendApplyStatus value) {
        return equityHold.equals(value);
    }
}
