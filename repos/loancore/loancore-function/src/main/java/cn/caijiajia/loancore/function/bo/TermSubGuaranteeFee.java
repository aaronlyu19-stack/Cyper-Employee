package cn.caijiajia.loancore.function.bo;

import lombok.*;

import java.math.BigDecimal;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/12 4:56 PM
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class TermSubGuaranteeFee {

    /**
     * 期数
     */
    private int termNo;
    /**
     * 切线内子担保费
     */
    private BigDecimal subGuaranteeFeeIn;
    /**
     * 切线外子担保费
     */
    private BigDecimal subGuaranteeFeeOut;

}
