package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/27 5:57 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayIncomeByDeductBO {
    /**
     * 扣款信息
     */
    private RepayDeductBO deductBO;
    /**
     * 待还数据，按场景分组
     */
    private Map<RepaySceneEnum, List<RepayLoanBO>> repaySceneEnumListMap;
    /**
     * 订单信息
     */
    private Map<String, LoanBO> loanMap;
    /**
     * 分期信息
     */
    private Map<String, List<TermBO>> termsMap;
    /**
     * 还款配置
     */
    private Map<String, RepayConfig> repayConfigMap;

    /**
     * 还款回灌的订单。
     */
    private List<RepayLoanBO> repayRechargeLoanBOList;
}
