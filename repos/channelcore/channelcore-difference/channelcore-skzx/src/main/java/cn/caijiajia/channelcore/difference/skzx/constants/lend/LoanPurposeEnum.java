package cn.caijiajia.channelcore.difference.skzx.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 16:15
 */
@Getter
@AllArgsConstructor
public enum LoanPurposeEnum {
    CODE_01("01", "装修房屋"),
    CODE_02("02", "购置大宗消费品"),
    CODE_03("03", "支付教育支出"),
    CODE_04("04", "支付医疗支出"),
    CODE_05("05", "支付旅游支出"),
    CODE_06("06", "支付其他消费款"),
    ;
    private String code;

    private String desc;
}
