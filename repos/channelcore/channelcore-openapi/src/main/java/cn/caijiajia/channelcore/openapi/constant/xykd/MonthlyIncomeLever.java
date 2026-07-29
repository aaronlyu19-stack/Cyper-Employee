package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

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
    LEVEL_1("1", "2000-5000元"),
    LEVEL_2("2", "5001-10000元"),
    LEVEL_3("3", "10001-15000元"),
    LEVEL_4("4", "15001-20000元"),
    LEVEL_5("5", "20001-25000元"),
    LEVEL_6("6", "25001-30000元"),
    LEVEL_7("7", "30000元以上"),

    ;
    private final String code;
    private final String desc;

    public static MonthlyIncomeLever valueFrom(String code) {
        return Arrays.stream(MonthlyIncomeLever.values())
                .filter(education -> education.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
