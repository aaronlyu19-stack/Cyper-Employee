package cn.caijiajia.loancore.component.processor.repay.fund;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.manager.LedgerFundManager;
import cn.caijiajia.loancore.component.mapper.RepayFundMapperProxy;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.component.service.repay.FundRepayUtilService;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqFundDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.repository.FundRepayRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.RepayFundDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 根据TC列表，计算入账金额，并更新还款明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class FundRepayIncomeProcessor extends BaseRepayProcessor<RepayIncomeContext> {
    @Autowired
    private FundLoanQueryService fundLoanQueryService;
    @Autowired
    private TermFundQueryService termFundQueryService;
    @Autowired
    private LedgerFundManager ledgerFundManager;
    @Autowired
    private FundRepayRepositoryProxy repayRepositoryProxy;
    @Autowired
    private RepayFundMapperProxy repayFundMapperProxy;
    @Autowired
    private FundRepayUtilService fundRepayUtilService;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContext context) {
        RepayBO repayBO = context.getRepayBO();
        // 本次实际变更借据、分期
        List<String> allRepayBillNos = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        // 加载最新借据、分期数据、变更序列号
        Map<String, LoanFundDO> incomeLoanFundMap = fundLoanQueryService.loadLoanDOMap(repayBO.getUid(), allRepayBillNos);
        Map<String, List<TermFundDO>> termFundMap = termFundQueryService.loadTermBOByBillNosMap(repayBO.getUid(), allRepayBillNos);
        Map<String, LedgerSeqFundDO> ledgerSeqFundMap = ledgerFundManager.getCurrentLedgerSeqFundMap(repayBO.getUid(), allRepayBillNos);
        RepayFundDTO repayFundDTO = fundRepayUtilService.transferRepayDTO(context, incomeLoanFundMap, termFundMap, ledgerSeqFundMap,repayBO.getRechargeRepayTime());
        repayRepositoryProxy.repayFundIncome(repayFundDTO);
        // 转换还款入账响应
        context.setRepayIncomeLoanMap(repayFundMapperProxy.convertRepayIncomeLoanMap(context.getRepayBO().getUid(), repayFundDTO.getTermFundLogList()));
        return ExecuteStatus.CONTINUE;
    }

}
