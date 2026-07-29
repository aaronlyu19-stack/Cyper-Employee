package cn.caijiajia.channelcore.difference.skzx.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/12/14 14:49
 */
@Getter
@AllArgsConstructor
public enum LoanStatusEnum {
    LENDING("RP", "还款中"),
    EXCEED("OD", "逾期中"),
    PAY_OFF("FP", "结清"),
    ;
    private String code;

    private String desc;
}
