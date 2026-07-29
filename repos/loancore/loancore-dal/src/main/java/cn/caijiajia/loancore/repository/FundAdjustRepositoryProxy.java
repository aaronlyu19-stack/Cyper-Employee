package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.dto.SyncTermDTO;
import cn.caijiajia.loancore.repository.dto.SyncTermFundDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <pre>
 * 资金订单相关存储代理
 * </pre>
 */
@Service
public class FundAdjustRepositoryProxy {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    /**
     * 调整入账
     *
     */
    @Transactional(rollbackFor = Exception.class)
    public void income(SyncTermFundDTO syncTermDTO) {
        String adjustSerialNo = syncTermDTO.getAdjustSerialNo();
        // cls_loan_fund
        final List<LoanFundDO> loanFundList = syncTermDTO.getLoanDOList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanFundList), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, adjustSerialNo);
        daoFactory.getDao(ILoanFundDao.class).saveAll(loanFundList);
        // cls_term_fund
        final List<TermFundDO> termFundList = syncTermDTO.getTermList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termFundList), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, adjustSerialNo);
        daoFactory.getDao(ITermFundDao.class).saveAll(termFundList);
        // cls_loan_fund_log
        final List<LoanFundLogDO> loanFundLogList = syncTermDTO.getLoanLogDOList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanFundLogList), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, adjustSerialNo);
        daoFactory.getDao(ILoanFundLogDao.class).saveAll(loanFundLogList);
        // cls_term_fund_log
        final List<TermFundLogDO> termFundLogList = syncTermDTO.getTermLogDOList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termFundLogList), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, adjustSerialNo);
        daoFactory.getDao(ITermFundLogDao.class).saveAll(termFundLogList);
        // loan_code_fund
        final List<LoanCodeFundDO> loanCodeList = syncTermDTO.getLoanCodeDOList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanCodeList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, adjustSerialNo);
        daoFactory.getDao(ILoanCodeFundDao.class).saveAll(loanCodeList);
        //  ledger_seq_fund
        final List<LedgerSeqFundDO> ledgerSeqFundList = syncTermDTO.getLedgerSeqDOList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(ledgerSeqFundList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, adjustSerialNo);
        daoFactory.getDao(ILedgerSeqFundDao.class).saveAll(ledgerSeqFundList);
    }


}
