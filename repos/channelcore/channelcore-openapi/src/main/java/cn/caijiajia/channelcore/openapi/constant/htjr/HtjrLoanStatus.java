package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 鉴权结果
 *
 * @author wuxiaoxing
 * @date 2024/7/4 17:49
 */
@Getter
@AllArgsConstructor
public enum HtjrLoanStatus {
    APPLYING("申请中"),
    PAYING("正常还款中"),
    OVERDUE("已逾期"),
    PAYOFF("已结清"),
    FAIL("失败"),

    ;
    private String desc;
}
