package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import com.google.common.collect.Maps;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/27 3:08 PM
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SubRepayBO {

    /**
     * 还款业务对象
     */
    private RepayBO repayBO;

    /**
     * 子借据明细，key：主借据号
     */
    private Map<String, LoanBO> subLoanMap;
    /**
     * 子分期计划明细，key：子借据号
     */
    private Map<String, List<TermBO>> subTermMap;

    private Map<String, List<TermBO>> subJointCurrentTermMap;
    /**
     * 借款配置,by订单分组
     */
    private Map<String, LendConfig> subLendConfigMap = Maps.newHashMap();
    /**
     * 还款调账结果
     */
    private List<LoanChangeBO> subRepayAdjustResult;
    /**
     * 还款配置,by订单分组
     */
    private Map<String, RepayConfig> subRepayConfigMap = Maps.newHashMap();
    /**
     * 还款金额分配最终结果，按扣款流水号分组
     */
    private Map<String, List<LoanChangeBO>> subRepayIncomeResult;

}
