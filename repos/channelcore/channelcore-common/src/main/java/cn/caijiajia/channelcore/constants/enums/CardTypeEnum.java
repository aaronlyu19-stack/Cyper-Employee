package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname AccountStatusEnum
 * @Description 账户状态
 */
@Getter
@AllArgsConstructor
public enum CardTypeEnum {
    CREDIT("信用卡"),
    DEBIT("储蓄"),
;
    private String describe;
}