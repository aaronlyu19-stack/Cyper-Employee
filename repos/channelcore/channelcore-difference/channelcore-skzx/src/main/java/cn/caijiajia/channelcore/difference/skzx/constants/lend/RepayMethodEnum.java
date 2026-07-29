package cn.caijiajia.channelcore.difference.skzx.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/12/14 14:27
 */
@Getter
@AllArgsConstructor
public enum RepayMethodEnum {
    EQUAL_PRINCIPAL("00", "等额本金"),
    EQUAL_PRINCIPAL_INTEREST("01", "等额本息"),
    INTEREST_THEN_PRINCIPAL("02", "先息后本"),
    EQUAL_PRINCIPAL_EQUAL_INTEREST("03", "等本等息"),
    ;
    private String code;

    private String desc;
}
