package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 策略出参-撞库类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/9/19
 */
@Getter
@AllArgsConstructor
public enum AccessTypeStrategy {

    /**
     * 轻资产撞库
     */
    LIGHT_ACCESS("0"),
    /**
     * 重资产撞库
     */
    HEAVY_ACCESS("1")
    ;

    private final String code;
}
