package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname AccountStatusEnum
 * @Description 账户状态
 */
@Getter
@AllArgsConstructor
public enum AccountStatusEnum {
    NORMAL("正常"),
    EXCEED("有逾期借款"),
    BLOCKED("被管制"),
    CANCELLATION("已注销"),
    FROZEN("账户被冻结"),
    OTHER("其他");

    private String describe;
}