package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.type.GuaranteeFeeCalcMethod;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/2 7:09 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CalcTermGuaranteeFee {
    /**
     * 担保费收取方式
     */
    @NotNull(message = "guaranteeFeeCalcMethod not null")
    private GuaranteeFeeCalcMethod guaranteeFeeCalcMethod;

    /**
     * 分期还款计划基本信息(以保费切线计)
     */
    @NotNull(message = "termPrincipalInterests not null")
    private List<TermPrincipalInterest> termPrincipalInterests;

    /**
     * 借据利率
     */
    private BigDecimal annualRate;
    /**
     * 本息计算参数
     */
    private CalcTermPrincipalInterestBase calcTermPrincipalInterest;
}
