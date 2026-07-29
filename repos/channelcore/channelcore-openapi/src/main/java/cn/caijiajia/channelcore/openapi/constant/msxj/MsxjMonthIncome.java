package cn.caijiajia.channelcore.openapi.constant.msxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 月收入
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjMonthIncome {

    INCOME_1("1", "3000及以下"),
    INCOME_2("2", "3001-5000"),
    INCOME_3("3", "5001-10000"),
    INCOME_4("4", "10000以上");

    private final String code;
    private final String msg;
}
