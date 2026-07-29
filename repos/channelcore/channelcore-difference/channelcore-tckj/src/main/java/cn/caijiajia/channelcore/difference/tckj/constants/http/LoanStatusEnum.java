package cn.caijiajia.channelcore.difference.tckj.constants.http;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:30
 */
@Getter
@AllArgsConstructor
public enum LoanStatusEnum {
    LENDING(0, "账单还款中"),
    PAY_OFF(1, "账单结清"),
    EXCEED(2, "账单逾期"),
    CLOSE(3, "账单关闭"),
            ;
    private Integer code;
    private String desc;
}
