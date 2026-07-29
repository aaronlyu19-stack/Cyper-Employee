package cn.caijiajia.channelcoreapi.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 月收入
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum MonthlyIncomeLever {
    /**
     * 月收入
     */
    MONTH_LEVEL_1("1千以下"),
    MONTH_LEVEL_2("1-3千"),
    MONTH_LEVEL_3("3-5千"),
    MONTH_LEVEL_4("5千-1万"),
    MONTH_LEVEL_5("1-2万"),
    MONTH_LEVEL_6("2万以上"),

    ;
    private final String desc;

}
