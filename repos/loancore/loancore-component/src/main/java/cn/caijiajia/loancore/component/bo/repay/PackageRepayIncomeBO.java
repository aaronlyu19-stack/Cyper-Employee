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
 * @date 2024/9/25 11:06 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PackageRepayIncomeBO {

    /**
     * 剩余待入账金额
     */
    private int leftRepayAmt;

    /**
     * 还款入账规则，按订单号分组
     */
    private Map<String, RepayConfig> repayIncomeRuleMap;

    /**
     * 还款借据
     */
    private List<RepayLoanBO> repayLoanBOList;

    /**
     * 借据信息
     */
    private Map<String, LoanBO> loanMap;
    /**
     * 分期信息
     */
    private Map<String, List<TermBO>> termMap;

}
