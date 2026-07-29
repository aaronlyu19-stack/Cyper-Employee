package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.dto.LoanFundSaveDTO;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import cn.caijiajia.loancore.repository.dto.SubLoanSaveDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 订单相关存储代理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/19
 */
@Service
public class LoanRepositoryProxy {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;

    /**
     * 保存订单对象
     *
     * @param loanSaveDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveLoan(LoanSaveDTO loanSaveDTO) {
        // 新增借据相关信息表
        final LoanDO loan = loanSaveDTO.getLoan();
        ExceptionUtils.checkArgumentWithExtraMsg(loan != null, ErrorResponseEnum.LEND_LOAN_NULL, loanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ILoanDao.class).save(loan);
        Optional.ofNullable(loanSaveDTO.getOrder()).ifPresent(order -> daoFactory.getDao(IOrderDao.class).save(order));
        Optional.ofNullable(loanSaveDTO.getLoanReg()).ifPresent(loanReg -> daoFactory.getDao(ILoanRegDao.class).save(loanReg));
        Optional.ofNullable(loanSaveDTO.getLoanDef()).ifPresent(loanDef -> daoFactory.getDao(ILoanDefDao.class).save(loanDef));
        Optional.ofNullable(loanSaveDTO.getLoanExt()).ifPresent(loanExt -> daoFactory.getDao(ILoanExtDao.class).save(loanExt));
        // 新增分期相关信息表
        final List<TermDO> termList = loanSaveDTO.getTermList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termList), ErrorResponseEnum.LEND_TERM_NULL, loanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ITermDao.class).saveAll(termList);
        // 保存分期扩展信息
        Optional.ofNullable(loanSaveDTO.getTermExtDOList()).ifPresent(termExtDOList -> daoFactory.getDao(ITermExtDao.class).saveAll(termExtDOList));
        // 保存分期扩展log信息
        Optional.ofNullable(loanSaveDTO.getTermExtLogDOList()).ifPresent(termExtDOList -> daoFactory.getDao(ITermExtLogDao.class).saveAll(termExtDOList));
        // 新增台账相关信息表
        final List<LoanLogDO> loanLogs = loanSaveDTO.getLoanLog();
        ExceptionUtils.checkArgumentWithExtraMsg( CollectionUtils.isNotEmpty(loanLogs), ErrorResponseEnum.LEND_LEDGER_NULL, loanSaveDTO.getExBizOrderId());
        loanLogs.forEach(
                loanLog -> daoFactory.getDao(ILoanLogDao.class).save(loanLog)
        );
        // 保存分期台账信息
        Optional.ofNullable(loanSaveDTO.getTermLogList())
                .filter(CollectionUtils::isNotEmpty)
                .ifPresent(termLogList -> daoFactory.getDao(ITermLogDao.class).saveAll(termLogList));
        final LedgerSeqDO ledgerSeq = loanSaveDTO.getLedgerSeq();
        ExceptionUtils.checkArgumentWithExtraMsg(ledgerSeq != null, ErrorResponseEnum.LEND_LEDGER_NULL, loanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ILedgerSeqDao.class).save(ledgerSeq);
        // 保存账务码信息
        final List<LoanCodeDO> accountingCodeList = loanSaveDTO.getAccountingCodeList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(accountingCodeList), ErrorResponseEnum.LEND_ACCOUNTING_CODE_NULL, loanSaveDTO.getExBizOrderId());
        loanCodeRepositoryProxy.saveLoanCode(accountingCodeList);
        // 信贷账户统计
        accountRepositoryProxy.statAccount(loan.getUid(), loan.getLoanAcctNo());
        accountRepositoryProxy.statCustomerSummary(loan.getUid(), loan.getCustId());
    }

    /**
     * 保存订单对象（LoanDO和TermDO的空值字段也会更新到数据库）
     *
     * @param loanSaveDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveLoanWithNull(LoanSaveDTO loanSaveDTO) {
        // 新增借据相关信息表（包含空值字段）
        final LoanDO loan = loanSaveDTO.getLoan();
        ExceptionUtils.checkArgumentWithExtraMsg(loan != null, ErrorResponseEnum.LEND_LOAN_NULL, loanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ILoanDao.class).saveWithNull(loan);
        Optional.ofNullable(loanSaveDTO.getOrder()).ifPresent(order -> daoFactory.getDao(IOrderDao.class).save(order));
        Optional.ofNullable(loanSaveDTO.getLoanReg()).ifPresent(loanReg -> daoFactory.getDao(ILoanRegDao.class).save(loanReg));
        Optional.ofNullable(loanSaveDTO.getLoanDef()).ifPresent(loanDef -> daoFactory.getDao(ILoanDefDao.class).save(loanDef));
        Optional.ofNullable(loanSaveDTO.getLoanExt()).ifPresent(loanExt -> daoFactory.getDao(ILoanExtDao.class).save(loanExt));
        // 新增分期相关信息表（包含空值字段）
        final List<TermDO> termList = loanSaveDTO.getTermList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termList), ErrorResponseEnum.LEND_TERM_NULL, loanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ITermDao.class).saveAllWithNull(termList);
        // 保存分期扩展信息
        Optional.ofNullable(loanSaveDTO.getTermExtDOList()).ifPresent(termExtDOList -> daoFactory.getDao(ITermExtDao.class).saveAll(termExtDOList));
        // 保存分期扩展log信息
        Optional.ofNullable(loanSaveDTO.getTermExtLogDOList()).ifPresent(termExtDOList -> daoFactory.getDao(ITermExtLogDao.class).saveAll(termExtDOList));
        // 新增台账相关信息表
        final List<LoanLogDO> loanLogs = loanSaveDTO.getLoanLog();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanLogs), ErrorResponseEnum.LEND_LEDGER_NULL, loanSaveDTO.getExBizOrderId());
        loanLogs.forEach(
                loanLog -> daoFactory.getDao(ILoanLogDao.class).save(loanLog)
        );
        // 保存分期台账信息
        Optional.ofNullable(loanSaveDTO.getTermLogList())
                .filter(CollectionUtils::isNotEmpty)
                .ifPresent(termLogList -> daoFactory.getDao(ITermLogDao.class).saveAll(termLogList));
        final LedgerSeqDO ledgerSeq = loanSaveDTO.getLedgerSeq();
        ExceptionUtils.checkArgumentWithExtraMsg(ledgerSeq != null, ErrorResponseEnum.LEND_LEDGER_NULL, loanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ILedgerSeqDao.class).save(ledgerSeq);
        // 保存账务码信息
        final List<LoanCodeDO> accountingCodeList = loanSaveDTO.getAccountingCodeList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(accountingCodeList), ErrorResponseEnum.LEND_ACCOUNTING_CODE_NULL, loanSaveDTO.getExBizOrderId());
        loanCodeRepositoryProxy.saveLoanCode(accountingCodeList);
        // 信贷账户统计
        accountRepositoryProxy.statAccount(loan.getUid(), loan.getLoanAcctNo());
        accountRepositoryProxy.statCustomerSummary(loan.getUid(), loan.getCustId());
    }

    @Transactional
    public void saveLoanWithSubLoan(LoanSaveDTO mainLoanSaveDTO, List<SubLoanSaveDTO> subLoanSaveDTOS) {
        // 主借据信息保存
        saveLoan(mainLoanSaveDTO);
        // 子借据信息保存
        subLoanSaveDTOS.forEach(this::saveSubLoan);
    }

    /**
     * 保存子借据对象
     *
     * @param subLoanSaveDTO 子借据信息
     */
    private void saveSubLoan(SubLoanSaveDTO subLoanSaveDTO) {
        // 新增借据相关信息表
        final SubLoanDO subLoan = subLoanSaveDTO.getSubLoan();
        ExceptionUtils.checkArgumentWithExtraMsg(subLoan != null, ErrorResponseEnum.LEND_LOAN_NULL, subLoanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ISubLoanDao.class).save(subLoan);

        final LedgerSeqDO ledgerSeq = subLoanSaveDTO.getNextLedgerSeq();
        ExceptionUtils.checkArgumentWithExtraMsg(ledgerSeq != null, ErrorResponseEnum.LEND_LEDGER_NULL, subLoanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ILedgerSeqDao.class).save(ledgerSeq);
        // 新增分期相关信息表
        final List<SubTermDO> termList = subLoanSaveDTO.getSubTermList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termList), ErrorResponseEnum.LEND_TERM_NULL, subLoanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ISubTermDao.class).saveAll(termList);
        // 新增账务流水相关信息表
        final SubLoanLogDO loanLog = subLoanSaveDTO.getSubLoanLog();
        ExceptionUtils.checkArgumentWithExtraMsg(loanLog != null, ErrorResponseEnum.LEND_LEDGER_NULL, subLoanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ISubLoanLogDao.class).save(loanLog);
        final List<SubTermLogDO> termLogList = subLoanSaveDTO.getSubTermLogList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termLogList), ErrorResponseEnum.LEND_LEDGER_NULL, subLoanSaveDTO.getExBizOrderId());
        daoFactory.getDao(ISubTermLogDao.class).saveAll(termLogList);
        // 保存账务码信息
        final List<LoanCodeDO> accountingCodeList = subLoanSaveDTO.getAccountingCodeList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(accountingCodeList), ErrorResponseEnum.LEND_ACCOUNTING_CODE_NULL, subLoanSaveDTO.getExBizOrderId());
        loanCodeRepositoryProxy.saveLoanCode(accountingCodeList);
    }
    /**
     * 保存资金订单对象
     *
     * @param loanFundSaveDTO 资金订单保存相关业务对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveLoanFund(LoanFundSaveDTO loanFundSaveDTO) {
        final String exBizOrderId = loanFundSaveDTO.getExBizOrderId();
        // 新增借据相关信息表
        final LoanFundDO loanFund = loanFundSaveDTO.getLoanFund();
        ExceptionUtils.checkArgumentWithExtraMsg(loanFund != null, ErrorResponseEnum.LEND_LOAN_NULL, exBizOrderId);
        daoFactory.getDao(ILoanFundDao.class).save(loanFund);
        Optional.ofNullable(loanFundSaveDTO.getOrderFund()).ifPresent(orderFund -> daoFactory.getDao(IOrderFundDao.class).save(orderFund));
        // 新增分期相关信息表
        final List<TermFundDO> termFundList = loanFundSaveDTO.getTermFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termFundList), ErrorResponseEnum.LEND_TERM_NULL, exBizOrderId);
        daoFactory.getDao(ITermFundDao.class).saveAll(termFundList);
        // 新增台账相关信息表
        final LoanFundLogDO loanFundLog = loanFundSaveDTO.getLoanFundLog();
        ExceptionUtils.checkArgumentWithExtraMsg(loanFundLog != null, ErrorResponseEnum.LEND_LEDGER_NULL, exBizOrderId);
        daoFactory.getDao(ILoanFundLogDao.class).save(loanFundLog);
        final List<TermFundLogDO> termFundLogList = loanFundSaveDTO.getTermFundLogList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termFundLogList), ErrorResponseEnum.LEND_LEDGER_NULL, exBizOrderId);
        daoFactory.getDao(ITermFundLogDao.class).saveAll(termFundLogList);
        final LedgerSeqFundDO ledgerSeqFund = loanFundSaveDTO.getLedgerSeqFund();
        ExceptionUtils.checkArgumentWithExtraMsg(ledgerSeqFund != null, ErrorResponseEnum.LEND_LEDGER_NULL, exBizOrderId);
        daoFactory.getDao(ILedgerSeqFundDao.class).save(ledgerSeqFund);
        // 保存账务码信息
        final List<LoanCodeFundDO> loanCodeFundList = loanFundSaveDTO.getLoanCodeFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanCodeFundList), ErrorResponseEnum.LEND_ACCOUNTING_CODE_NULL, exBizOrderId);
        daoFactory.getDao(ILoanCodeFundDao.class).saveAll(loanCodeFundList);
    }

}
