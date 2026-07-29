package cn.caijiajia.loancore.function.bo.rule;

import lombok.*;

import java.util.List;

/**
 * desc: 账期制还款日规则
 *
 * @author 1+7
 * @date 2024/9/4 11:44 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StmtRepayDayRule {

    /**
     * 还款日调整规则
     */
    private List<StmtMappingRepayDayRule> stmtMappingRepayDays;
}
