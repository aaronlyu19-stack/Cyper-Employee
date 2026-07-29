package cn.caijiajia.loancore.component.processor.lend.fund;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanFundWithCode;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.component.mapper.LoanCodeMapper;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import cn.caijiajia.loancore.repository.LoanRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.LoanFundSaveDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 根据放款申请时生成的业务对象和放款tc,保存借据相关对象
 * 贷款订单支付流水: cls_order_fund
 * 借据相关: cls_loan_fund, cls_term_fund
 * 台账相关: cls_loan_fund_log, cls_term_fund_log, cls_ledger_fund
 * 账务码: cls_loan_code_fund
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class FundLendIncomeProcessor extends BaseLendProcessor<LendIncomeContext> {

    @Autowired
    private LoanFundManager loanFundManager;
    @Autowired
    private TermFundManager termFundManager;
    @Autowired
    private LedgerFundManager ledgerFundManager;
    @Autowired
    private LoanFundCheckManager loanFundCheckManager;
    @Autowired
    private LoanRepositoryProxy loanRepositoryProxy;
    @Autowired
    private OrderFundManager orderFundManager;

    @Override
    protected ExecuteStatus doProcess(LendIncomeContext context) {
        final String org = ObjectUtil.getWithoutNull(context.getOrg());
        final LocalDate businessDate = ObjectUtil.getWithoutNull(context.getBusinessDate());
        final LoanBO loanBO = ObjectUtil.getWithoutNull(context.getLoan());
        final LendConfig lendConfig = ObjectUtil.getWithoutNull(context.getLendConfig());
        final List<LoanCodeDO> accountingCodeList = ObjectUtil.getWithoutNull(context.getLendLoanCodeList());
        final Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = ObjectUtil.getWithoutNull(context.getLoanCodeConfigMap());
        final List<TermWihBigDecimalBO> currentTermList = ObjectUtil.getWithoutNull(context.getCurrentTermList());
        // 创建贷款订单支付流水
        LocalDateTime rechargeWithdrawDate = context.getRechargeWithdrawDate();
        LocalDateTime transTime = rechargeWithdrawDate == null ? context.getBusinessDateTime() : rechargeWithdrawDate;
        final OrderFundDO orderFund = orderFundManager.newWithdrawOrderFund(org, transTime, loanBO, null);
        orderFund.setCreatedAt(LocalDateTime.of(businessDate, LocalTime.now()));
        // 初始化订单
        final LoanFundDO loanFund = loanFundManager.newLoanFund(orderFund, loanBO, lendConfig);
        // 赋值担保信息
        loanFundManager.fillGuaranteeInfo(loanBO, lendConfig, loanFund);
        // 初始化分期
        final List<TermFundDO> termFundList = currentTermList.stream().map(term -> termFundManager.newTermFund(lendConfig, loanFund, term)).collect(Collectors.toList());
        // 通过账务码更新业务对象
        LoanCodeOperationService accountingCodeOperationService = new LoanCodeOperationService();
        LoanFundWithCode loanWithAccountingCode = new LoanFundWithCode();
        loanWithAccountingCode.setLoanFund(loanFund);
        loanWithAccountingCode.setTermFundList(termFundList);
        loanWithAccountingCode.setLoanCodeDOS(accountingCodeList);
        loanWithAccountingCode.setLoanCodeConfigMap(loanCodeConfigMap);
        accountingCodeOperationService.updateLoanFundByLoanCode(loanWithAccountingCode);
        // 统计分期状态
        termFundList.forEach(term -> termFundManager.statTermFund(term, businessDate, null));
        // 统计订单
        loanFundManager.statLoanFund(loanFund, termFundList);
        // 订单校验
        loanFundCheckManager.checkLoanFund(loanFund, termFundList);
        // 生成变更流水
        final LedgerSeqFundDO ledgerSeqFund = ledgerFundManager.getNextLedgerSeq(loanFund.getUid(), loanFund.getBillNo());
        final List<Integer> termNos = termFundList.stream().map(TermFundDO::getTermNo).collect(Collectors.toList());
        final LoanFundLogDO loanFundLog = ledgerFundManager.generateLoanFundLog(LoanEventEnum.LEND, null, loanFund, ledgerSeqFund, orderFund, termNos);
        final List<TermFundLogDO> termFundLogList = termFundList.stream().map(term -> ledgerFundManager.generateTermFundLog(loanFundLog, null, term, null, transTime)).collect(Collectors.toList());

        // 保存资金订单
        List<LoanCodeFundDO> loanCodeFundList = LoanCodeMapper.INSTANCE.convertLoanCodeFund(accountingCodeList);
        LoanFundSaveDTO loanFundSaveDTO = new LoanFundSaveDTO()
                .setExBizOrderId(loanBO.getExBizOrderId())
                .setOrderFund(orderFund)
                .setLoanFund(loanFund)
                .setLoanFundLog(loanFundLog)
                .setLedgerSeqFund(ledgerSeqFund)
                .setTermFundList(termFundList)
                .setTermFundLogList(termFundLogList)
                .setLoanCodeFundList(loanCodeFundList);
        loanRepositoryProxy.saveLoanFund(loanFundSaveDTO);
        return ExecuteStatus.CONTINUE;
    }


}
