package cn.caijiajia.loancore.function.bo.input;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class CalcInterestBaseData {
    /**
     * 放款日期
     */
    private LocalDate lendingDate;
    /**
     * 贷款本金
     */
    private BigDecimal loanPrincipal;
    /**
     * 贷款期数
     */
    private int loanTerm;
}
