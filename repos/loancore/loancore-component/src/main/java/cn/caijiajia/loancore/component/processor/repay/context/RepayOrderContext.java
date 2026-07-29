package cn.caijiajia.loancore.component.processor.repay.context;

import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.List;


@Setter
@Getter
@ToString
@Accessors(chain = true)
public class RepayOrderContext extends FeeFunctionContext {
    /**
     * 放款配置
     */
    private LendConfig lendConfig;

    /**
     * 还款配置
     */
    private RepayConfig repayConfig;
    /**
     * 还款日期
     */
    private LocalDate repayDay;

    /**
     * 原始订单信息
     */
    private LoanBO loanBO;

    /**
     * 提交的订单分期信息
     */
    private RepayLoanBO repayLoanBO;

    /**
     * 变更后的分期
     */
    private List<TermBO> currentTermBOList;

}
