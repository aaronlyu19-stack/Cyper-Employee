package cn.caijiajia.channelcoreapi.constants.riskaccount;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 额度变更类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/1
 */
@Getter
@AllArgsConstructor
public enum LimitChangeType {

    // ~ 调额
    LIMIT_CHANGE("调额"),

    // ~ 额度同步
    LIMIT_SYNC("额度同步"),

    LEND_TRY("借款冻结额度"),
    LEND_CONFIRM("借款使用额度"),
    LEND_CANCEL("借款冻结撤销"),
    LEND_REVERSE("退汇"),
    REPAY("还款"),
    REPAY_REVERSE("还款冲销"),
    REFUND("退货"),
    LIMIT_EXPIRE("额度到期"),
    LIMIT_INVALID("额度失效"),

    MANE_REFRESH("手动刷新"),

    // ~ 额度使用 无法区分借款还是还款冲销
    LIMIT_USE("额度使用"),
    // ~ 额度恢复 无法区分还款、退货还是退汇
    LIMIT_RECOVER("额度恢复"),
    ;

    private final String desc;
}
