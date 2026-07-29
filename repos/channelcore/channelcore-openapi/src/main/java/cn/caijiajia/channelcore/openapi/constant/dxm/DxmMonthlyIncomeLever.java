package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author wuxiaoxing
 * @date 2023/7/27 14:37
 */
@Getter
@AllArgsConstructor
public enum DxmMonthlyIncomeLever {

    /**
     * 月收入
     */
    LEVEL_1("01", "无稳定收入"),
    LEVEL_2("02", "3k以下"),
    LEVEL_3("03", "3-5k"),
    LEVEL_4("04", "5-10k"),
    LEVEL_5("05", "10-20k"),
    LEVEL_6("06", "20-30k"),
    LEVEL_7("07", "30k以上"),

    ;
    private final String code;
    private final String desc;

    public static DxmMonthlyIncomeLever valueFrom(String code) {
        return Arrays.stream(DxmMonthlyIncomeLever.values())
                .filter(education -> education.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

}
