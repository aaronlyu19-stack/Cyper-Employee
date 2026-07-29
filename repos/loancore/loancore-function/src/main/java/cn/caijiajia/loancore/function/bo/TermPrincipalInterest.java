package cn.caijiajia.loancore.function.bo;

import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import lombok.*;

import java.math.BigDecimal;

/**
 * desc: 还款计划基本信息
 *
 * @author 1+7
 * @date 2024/7/30 9:38 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TermPrincipalInterest {
    /**
     * 期数
     */
    private int termNo;
    /**
     * 应还本金
     */
    private BigDecimal principal;
    /**
     * 应还利息
     */
    private BigDecimal interest;

    public BigDecimal amount(){
        return BigDecimalUtil.add(principal, interest);
    };

}
