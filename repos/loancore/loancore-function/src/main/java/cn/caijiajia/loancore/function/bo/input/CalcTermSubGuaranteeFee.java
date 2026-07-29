package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.function.bo.TermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.enums.SubGuaranteeFeeCalcMethod;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/12 2:53 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CalcTermSubGuaranteeFee {
    /**
     * 子担保费收取方式
     */
    @NotNull(message = "subGuaranteeFeeCalcMethod not null")
    private SubGuaranteeFeeCalcMethod subGuaranteeFeeCalcMethod;
    /**
     * 担保费信息
     */
    @NotNull(message = "termGuaranteeFees not null")
    private List<TermGuaranteeFee> termGuaranteeFees;

    /**
     * 分期还款计划基本信息(以保费切线计)
     */
    @NotNull(message = "termPrincipalInterests not null")
    private List<TermPrincipalInterest> termPrincipalInterests;

    /**
     * 子保费切线
     */
    private BigDecimal subGuaranteeCutLine;
    /**
     * 本息计算参数
     */
    private CalcTermPrincipalInterestBase calcTermPrincipalInterest;
}
