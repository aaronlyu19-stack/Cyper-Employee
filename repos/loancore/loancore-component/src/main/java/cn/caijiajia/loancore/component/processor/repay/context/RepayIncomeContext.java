package cn.caijiajia.loancore.component.processor.repay.context;

import cn.caijiajia.loancore.common.resp.RepayIncomeLoanDetail;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import cn.caijiajia.loancore.repository.dto.SubRepayDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款入账上下文对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class RepayIncomeContext extends RepayContext {
    /**
     * 还款调整账务码
     */
    private List<LoanCodeDO> repayAdjustLoanCodes;
    /**
     * 还款入账账务码，按扣款流水分组
     */
    private Map<String, List<LoanCodeDO>> repayLoanCodeByDeduct;

    /**
     * 账务码配置
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;

    /**
     * 还款入账响应
     */
    private Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap;

    /**
     * 还款入账上下文对象
     */
    private RepayDTO repayDTO;

    /**
     * 子借据还款入账上下文对象
     */
    private SubRepayDTO subRepayDTO;

}
