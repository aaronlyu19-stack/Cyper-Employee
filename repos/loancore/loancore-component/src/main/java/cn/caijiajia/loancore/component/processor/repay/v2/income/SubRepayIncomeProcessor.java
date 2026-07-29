package cn.caijiajia.loancore.component.processor.repay.v2.income;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.repository.dto.SubRepayDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 根据TC列表，计算入账金额，并更新还款明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class SubRepayIncomeProcessor extends BaseRepayProcessor<RepayIncomeContextV2> {
    @Autowired
    private RepayUtilService repayUtilService;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContextV2 context) {
        // 全量账务码 账务调整账务码 + 还款入账账务码
        List<LoanCodeDO> allLoanCodes = LoanCodeUtils.mergeCode(context.getRepayAdjustLoanCodes(), context.getRepayLoanCodeByDeduct());
        // 入账相关参数封装
        SubRepayDTO subRepayDTO = repayUtilService.subRepayIncome(context.getRepayBO(), allLoanCodes, context.getRepayIncomeResult(),
                context.getBusinessDate(), context.getBusinessDateTime(), context.getLoanCodeConfigMap());
        context.setSubRepayDTO(subRepayDTO);
        return ExecuteStatus.CONTINUE;
    }


}
