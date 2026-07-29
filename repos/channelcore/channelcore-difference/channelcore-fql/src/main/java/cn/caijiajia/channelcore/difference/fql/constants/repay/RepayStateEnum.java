package cn.caijiajia.channelcore.difference.fql.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/3/24 15:37
 */
@Getter
@AllArgsConstructor
public enum RepayStateEnum {

    LENDING(1, "未还清"),

    EXCEED(10, "已逾期"),

    PAY_OFF(20, "已结清"),

    ;
    private final Integer code;
    private final String msg;
}
