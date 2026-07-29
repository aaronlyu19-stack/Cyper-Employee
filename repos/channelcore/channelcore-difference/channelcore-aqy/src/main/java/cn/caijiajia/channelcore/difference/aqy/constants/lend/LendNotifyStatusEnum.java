package cn.caijiajia.channelcore.difference.aqy.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ⽤信状态回调
 * APPROVING ：审核中， APPROVAL_SUCCESS：审核失败 APPROVAL_FAIL：审核失败
 *
 * @author wuxiaoxing
 * @date 2023/02/07
 */
@Getter
@AllArgsConstructor
public enum LendNotifyStatusEnum {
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
