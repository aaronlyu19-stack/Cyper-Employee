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
public enum HtjrTermStatus {
    PAYOFF("已结清"),
    OVERDUE("逾期"),
    PAYING("待还款"),
    PART_PAID("部分已还"),

    ;
    private String desc;
}
