package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 回调类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdNotifyType {
    /**
     * 申请结果回调
     */
    APPLY("申请结果回调"),
    /**
     * 绑卡签约结果回调
     */
    SIGN("绑卡签约结果回调"),
    /**
     * 确认借款结果回调
     */
    CONFIRM("确认借款结果回"),
    /**
     * 放款结果回调
     */
    PAYMENT("放款结果回调"),
    /**
     * 还款计划变更回调
     */
    REPAYMENT("还款计划变更回调"),

    ;
    private final String msg;
}
