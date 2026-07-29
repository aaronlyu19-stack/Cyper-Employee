package cn.caijiajia.hbloandeal.bo.constant.preloan;

import lombok.Getter;

/**
 * @author shehong
 * @date 2019/6/17
 */
public enum PreLoanFailReason {

    FAILED_BY_CARD_UNBIND("未绑卡"),
    FAILED_BY_SUBMIT_PRE_LOAN("提交借款失败"),
    FAILED_BY_CREDIT_LIMIT("授信额度不足"),
    FAILED_BY_EXPIRE("超过审核期限"),
    FAILED_BY_AUDIT_DENIED("审核拒绝"),
    FAILED_BY_ROUTE_ASSET("路由资方失败"),
    LOAN_FAILED_BY_BANK("资方原因失败"),
    FAILED_BY_UPDATE_CARD("授信成功更新卡失败");

    @Getter
    private String caption;

    PreLoanFailReason(String caption) {
        this.caption = caption;
    }
}
