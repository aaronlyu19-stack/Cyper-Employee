package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/24 7:55 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayIncomeProcessResult {

    private Map<String,LoanBO> loanBOMap;

    private Map<String,List<TermBO>> termBOMap;

    private int leftRepayAmt;





}
