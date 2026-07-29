package cn.caijiajia.loancore.function.bo.rule;

import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * desc:账期制还款映射规则
 *
 * @author 1+7
 * @date 2024/9/4 11:38 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StmtMappingRepayDayRule {
    /**
     * 账单还款日
     */
    @NotNull(message = "repayDays not null")
    private List<Integer> repayDays;

    /**
     * 调整还款日
     */
    @NotNull(message = "adjustRepayDay not null")
    private Integer adjustRepayDay;


}
