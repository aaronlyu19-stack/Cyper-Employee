package cn.caijiajia.loancore.component.processor.repay.v2.income;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * desc: 常规订单入账流程
 *
 * @author 1+7
 * @date 2025/5/20 4:53 PM
 */
@Component
public class BuildRepayIncomeResultProcessor extends BaseRepayProcessor<RepayIncomeContextV2> {
    @Autowired
    private RepayUtilService repayUtilService;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContextV2 contextV2) {
        RepayBO repayBO = contextV2.getRepayBO();
        // 入账相关参数封装
        // 账务调整账务码
        List<LoanCodeDO> repayAdjustLoanCodes = contextV2.getRepayAdjustLoanCodes();
        // 还款入账账务码
        Map<String, List<LoanCodeDO>> repayLoanCodeByDeduct = contextV2.getRepayLoanCodeByDeduct();
        List<LoanCodeDO> allLoanCodes = LoanCodeUtils.mergeCode(repayAdjustLoanCodes, repayLoanCodeByDeduct);
        RepayDTO repayDTO = repayUtilService.repayIncome(repayBO, allLoanCodes, contextV2.getRepayIncomeResult(),
                contextV2.getBusinessDate(), contextV2.getBusinessDateTime(), contextV2.getLoanCodeConfigMap());
        contextV2.setRepayDTO(repayDTO);
        return ExecuteStatus.CONTINUE;
    }
}
