package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 金额字段处理VO
 *
 * @author wuxiaoxing
 * @date 2023/4/26 16:27
 */
@Getter
@Setter
public class AmountFieldHandleVo {
    private String amount;

    private Double doubleAmount;

    private Integer integerAmount;

    private BigDecimal decimalAmount;
}
