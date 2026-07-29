package cn.caijiajia.lendengine.common.preloan;

import lombok.Getter;

/**
 * 预借款失败原因
 *
 * @author: 郭永康
 * @date 2024-04-17 17:53
 */
public enum PreLoanFailReason {

    FAILED_BY_CARD_UNBIND("未绑卡"),
    FAILED_BY_CREDIT_LIMIT("授信额度不足"),
    FAILED_BY_EXPIRE("超过审核期限"),
    FAILED_BY_AUDIT_DENIED("审核拒绝"),
    FAILED_BY_ROUTE_ASSET("路由资方失败"),
    LOAN_FAILED_BY_BANK("资方原因失败"),
    FAILED_BY_UPDATE_CARD("授信成功更新卡失败"),
    FAILED_LOAN_BY_LIMIT_LESS("额度不足借款失败"),
    FAILED_LOAN_BY_LIMIT_EMPTY("获取额度为空失败"),
    FAILED_LOAN_BY_STAGE_AMOUNT("分期上下限不支持当前借款金额"),
    FAILED_LOAN_BY_MORE_THAN_AMOUNT("单笔借款金额超限"),
    FAILED_LOAN_BY_REPEAT_SUBMIT("重复提交拦截"),
    FAILED_LOAN_BY_CONNECT("HTTP调用内部异常"),
    FAILED_BY_SUBMIT_PRE_LOAN("提交借款失败")
    ;

    @Getter
    private String caption;

    PreLoanFailReason(String caption) {
        this.caption = caption;
    }
}
