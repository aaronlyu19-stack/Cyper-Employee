package cn.caijiajia.loancore.function.bo;

import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterest;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/8 10:35 AM
 */
@Getter
@Setter
public class CalcTermPrincipalInterestInner {
    /**
     *
     */
    private final CalcTermPrincipalInterest calcTermPrincipalInterest;

    /**
     * 月利率
     */
    private BigDecimal monthRate;
    /**
     * 日利率
     */
    private BigDecimal dayRate;
    /**
     * 期利率
     */
    private BigDecimal termRate;

    public CalcTermPrincipalInterestInner(CalcTermPrincipalInterest calcTermPrincipalInterest) {
        this.calcTermPrincipalInterest = calcTermPrincipalInterest;
    }


}
