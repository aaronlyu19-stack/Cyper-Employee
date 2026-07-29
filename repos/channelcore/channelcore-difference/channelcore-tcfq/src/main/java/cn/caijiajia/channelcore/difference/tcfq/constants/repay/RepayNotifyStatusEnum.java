package cn.caijiajia.channelcore.difference.tcfq.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款状态回调
 * APPROVING ：审核中， APPROVAL_SUCCESS：审核失败 APPROVAL_FAIL：审核失败
 *
 * @author wuxiaoxing
 * @date 2022/10/28 9:58
 */
@Getter
@AllArgsConstructor
public enum RepayNotifyStatusEnum {
    /**
     * 审核中
     */
    APPROVING("审核中"),
    /**
     * 审核成功
     */
    APPROVAL_SUCCESS("审核成功"),
    /**
     * 审核失败
     */
    APPROVAL_FAIL("审核失败"),
    ;
    private final String desc;
}
