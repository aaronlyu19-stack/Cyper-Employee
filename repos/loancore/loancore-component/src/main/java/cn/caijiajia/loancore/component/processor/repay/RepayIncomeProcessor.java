package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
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
public class RepayIncomeProcessor extends BaseRepayProcessor<RepayIncomeContext> {
    @Autowired
    private RepayRepositoryProxy repayRepositoryProxy;
    @Autowired
    private RepayMapperProxy repayMapperProxy;
    @Autowired
    private RepayUtilService repayUtilService;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContext context) {
        RepayBO repayBO = context.getRepayBO();
        // 全量账务码 账务调整账务码 + 还款入账账务码
        List<LoanCodeDO> allLoanCodes = LoanCodeUtils.mergeCode(context.getRepayAdjustLoanCodes(), context.getRepayLoanCodeByDeduct());
        // 入账处理
        RepayDTO repayDTO = repayUtilService.repayIncome(repayBO, allLoanCodes, context.getRepayIncomeResult(),
                context.getBusinessDate(), context.getBusinessDateTime(), context.getLoanCodeConfigMap());
        // 还款入账数据库操作
        repayRepositoryProxy.repayIncome(repayDTO);
        // 响应封装
        context.setRepayIncomeLoanMap(repayMapperProxy.convertRepayIncomeLoanMap(context.getRepayBO().getUid(), repayDTO.getTermLogList()));
        return ExecuteStatus.CONTINUE;
    }


}
