package cn.caijiajia.loancore.function.bo;

import lombok.*;

import java.math.BigDecimal;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/7/31 9:46 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TermGuaranteeFee {

    /**
     * 期数
     */
    private int termNo;

    /**
     * 担保费
     */
    private BigDecimal guaranteeFee;

}
