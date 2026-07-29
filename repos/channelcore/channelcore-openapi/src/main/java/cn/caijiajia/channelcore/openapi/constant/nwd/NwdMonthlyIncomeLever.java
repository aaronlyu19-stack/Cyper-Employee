package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 月收入
 * 0 ：无收入，
 * 1 ：0-3000元，
 * 2 ：3000-6000元，
 * 3 ：6000-10000元，
 * 4 ：10000-15000元，
 * 5 ： 15000元以上，
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdMonthlyIncomeLever {
    /**
     * 月收入
     */
    LEVEL_0("0", "无收入"),
    LEVEL_1("1", "0-3000元"),
    LEVEL_2("2", "5001-10000元"),
    LEVEL_3("3", "6000-10000元"),
    LEVEL_4("4", "10000-15000元"),
    LEVEL_5("5", "15000元以上"),

    ;
    private final String code;
    private final String desc;

    /**
     * string转换为收入类型枚举
     * @param code code
     * @return NwdMonthlyIncomeLever
     */
    public static NwdMonthlyIncomeLever valueFrom(String code) {
        return Arrays.stream(NwdMonthlyIncomeLever.values())
                .filter(education -> education.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
