package cn.sunline.cls.param.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 资金标签
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/1/12
 */
@Getter
@AllArgsConstructor
public enum FundTag {

    /**
     * hold账
     */
    HOLD(true),
    /**
     * 回购不推资方
     */
    IGNORE(true),
    /**
     * 正常
     */
    NORMAL(false);

    /**
     * 是否终态,不再更新
     */
    final private boolean isTerminal;

    public static FundTag valueFrom(String tag) {
        return Arrays.stream(FundTag.values()).filter(fundTag -> fundTag.name().equals(tag)).findFirst()
                .orElse(null);
    }

    /**
     * 是否终态
     * @param tag 订单标识
     * @return 是否终态
     */
    public static boolean isTerminal(String tag) {
        FundTag fundTag = valueFrom(tag);
        return fundTag != null && fundTag.isTerminal;
    }

}
