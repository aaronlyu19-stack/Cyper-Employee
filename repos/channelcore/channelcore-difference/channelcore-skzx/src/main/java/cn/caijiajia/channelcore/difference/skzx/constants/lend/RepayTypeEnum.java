package cn.caijiajia.channelcore.difference.skzx.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/12/19 13:48
 */
@Getter
@AllArgsConstructor
public enum RepayTypeEnum {
    BY_STAGE("1", "按期还款"),
    EARLY_PAY_OFF("2", "提前结清"),
    BY_AMOUNT("3", "按金额还款"),
    COMPENSATION("4", "代偿还款"),
            ;
    private String code;

    private String desc;
}
