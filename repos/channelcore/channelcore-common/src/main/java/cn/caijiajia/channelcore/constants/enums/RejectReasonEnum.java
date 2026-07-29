package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname RejectReasonEnum
 * @Description 借款拒绝原因
 */
@Getter
@AllArgsConstructor
public enum RejectReasonEnum {
    EXCEED(1,"有逾期借款"),
    BLOCKTIME(2,"在禁申期内"),
    BLOCKED(3,"被管制"),
    NOLIMIT(4,"额度不足"),
    FROZEN(5,"账户被冻结"),
    CANCELLATION(6,"注销"),
    OTHER(99,"其他");

    private Integer code;
    private String describe;
}