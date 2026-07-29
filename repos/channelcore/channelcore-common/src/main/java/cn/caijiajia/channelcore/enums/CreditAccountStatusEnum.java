package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 授信账户状态
 */
@Getter
@AllArgsConstructor
public enum CreditAccountStatusEnum {
    NO_EXIST("不存在的授信"),
    APPLYING("授信中"),
    REJECT("授信拒绝"),
    ACCEPTED("授信通过"),
    EXCEED("有逾期借款"),
    BLOCKED("被管制"),
    CANCELLATION("已注销"),
    EXPIRE("账户过期"),
    SUBMIT_FAIL("提交失败"),
    ;

    private String describe;
}