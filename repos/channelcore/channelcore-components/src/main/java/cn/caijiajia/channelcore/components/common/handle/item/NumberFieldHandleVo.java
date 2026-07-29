package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 数字字段处理
 *
 * @author wuxiaoxing
 * @date 2023/6/14 16:58
 */
@Getter
@Setter
public class NumberFieldHandleVo {
    /**
     * 被除数
     */
    private BigDecimal dividend;
    /**
     * 除数
     */
    private BigDecimal divisor;
    /**
     * 小数点后保留位数
     */
    private Integer reserve;
    /**
     * 舍入模式 默认 四舍五入
     */
    private String roundingMode;


    private BigDecimal multiply1;
    private BigDecimal multiply2;

    /**
     * 相加数1
     */
    private BigDecimal sum1;
    /**
     * 相加数2
     */
    private BigDecimal sum2;
    /**
     * 相加数3
     */
    private BigDecimal sum3;
    /**
     * 相加数4
     */
    private BigDecimal sum4;

    /**
     * 数集合
     */
    private List<BigDecimal> numList;
}
