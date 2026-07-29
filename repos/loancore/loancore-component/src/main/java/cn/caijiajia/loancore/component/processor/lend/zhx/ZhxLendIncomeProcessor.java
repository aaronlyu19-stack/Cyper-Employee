package cn.caijiajia.loancore.component.processor.lend.zhx;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import cn.caijiajia.loancore.repository.LoanRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 根据放款申请时生成的业务对象和放款tc,保存借据相关对象
 * 贷款订单支付流水: cls_order
 * 借据相关: cls_loan, cls_term, cls_term_ext
 * 台账相关: cls_loan_log, cls_term_log, cls_ledger_seq
 * 账务码: loan_code
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class ZhxLendIncomeProcessor extends BaseLendProcessor<LendIncomeContext> {

    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private LoanRepositoryProxy loanRepositoryProxy;
    @Autowired
    private OrderManager orderManager;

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
        final OrderDO order = orderManager.newWithdrawOrder(org, context.getRechargeWithdrawDate() != null ? context.getRechargeWithdrawDate() : context.getBusinessDateTime(), loanBO);
        order.setCreatedAt(LocalDateTime.of(businessDate, LocalTime.now()));
        // 初始化订单
        final LoanDO loan = loanManager.newLoan(businessDate, order, loanBO, lendConfig);
        // 赋值担保信息
        loanManager.fillGuaranteeInfo(loanBO, lendConfig, loan);
        // 初始化分期
        final List<TermDO> termList = currentTermList.stream().map(term -> termManager.newTerm(lendConfig, loan, term)).collect(Collectors.toList());
        loan.setTermNo(1);
        loan.setPmtDueDate(termList.stream().map(TermDO::getPmtDueDate).min(Comparator.naturalOrder()).orElseThrow(RuntimeException::new));
        loan.setGraceDate(termList.stream().map(TermDO::getGraceDate).min(Comparator.naturalOrder()).orElseThrow(RuntimeException::new));

        // 通过账务码更新业务对象
        LoanCodeOperationService accountingCodeOperationService = new LoanCodeOperationService();
        LoanWithCode loanWithAccountingCode = new LoanWithCode();
        loanWithAccountingCode.setClsLoan(loan);
        loanWithAccountingCode.setClsTermList(termList);
        loanWithAccountingCode.setLoanCodeDOS(accountingCodeList);
        loanWithAccountingCode.setLoanCodeConfigMap(loanCodeConfigMap);
        accountingCodeOperationService.updateLoanByLoanCode(loanWithAccountingCode);

        // 统计分期状态
        termList.forEach(term -> termManager.statTerm(term, businessDate,null));
        // 统计订单
        loanManager.statLoan(loan, termList);

        // 订单校验
        loanCheckManager.checkLoan(loan, termList);

        // 生成变更流水
        final LedgerSeqDO ledgerSeq = ledgerManager.getNextLedgerSeq(loan.getUid(), loan.getBillNo());
        final List<Integer> termNos = termList.stream().map(TermDO::getTermNo).collect(Collectors.toList());
        final LoanLogDO loanLog = ledgerManager.generateLoanLog(LoanEventEnum.CREATION, null, loan, ledgerSeq, order, termNos);
        final List<TermLogDO> termLogList = termList.stream().map(term -> ledgerManager.generateTermLog(loanLog, null, term, null,
                null, null,context.getRechargeWithdrawDate())).collect(Collectors.toList());

        // 保存订单
        LoanSaveDTO loanSaveDTO = new LoanSaveDTO()
                .setExBizOrderId(loanBO.getExBizOrderId())
                .setOrder(order)
                .setLoan(loan)
                .setTermList(termList)
                .setLoanLog(Lists.newArrayList(loanLog))
                .setTermLogList(termLogList)
                .setAccountingCodeList(accountingCodeList)
                .setLedgerSeq(ledgerSeq);
        loanRepositoryProxy.saveLoan(loanSaveDTO);
        return ExecuteStatus.CONTINUE;
    }


}
