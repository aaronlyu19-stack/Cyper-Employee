package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.dto.FundReverseDTO;
import cn.caijiajia.loancore.repository.dto.ReverseDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 冲销入账处理
 *
 * @description: ReverseRepositoryProxy
 * @author: zfl
 * @create: 2025-10-27 16:54
 **/
@Service
public class ReverseRepositoryProxy {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    @Transactional(rollbackFor = Exception.class)
    public void repayIncome(ReverseDTO reverseDto) {
        String bizSerial = reverseDto.getBizSerial();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getLoanCodeDOS()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, bizSerial);
        daoFactory.getDao(ILoanCodeDao.class).saveLoanCode(reverseDto.getLoanCodeDOS());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getLoanList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ILoanDao.class).saveAll(reverseDto.getLoanList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getTermList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ITermDao.class).saveAll(reverseDto.getTermList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getTermLogList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ITermLogDao.class).saveAll(reverseDto.getTermLogList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getLoanLogDOS()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ILoanLogDao.class).saveAll(reverseDto.getLoanLogDOS());
        ExceptionUtils.checkArgumentWithExtraMsg(MapUtils.isNotEmpty(reverseDto.getLedgerSeqDOMap()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, bizSerial);
        ILedgerSeqDao ledgerSeqDao = daoFactory.getDao(ILedgerSeqDao.class);
        reverseDto.getLedgerSeqDOMap().values().forEach(ledgerSeqDao::save);

        // 信贷账户统计信息更新
        accountRepositoryProxy.updateAccountAndCustomer(reverseDto.getLoanList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void repayIncome(FundReverseDTO reverseDto) {
        String bizSerial = reverseDto.getBizSerial();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getLoanCodeDOS()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, bizSerial);
        daoFactory.getDao(ILoanCodeFundDao.class).saveAll(reverseDto.getLoanCodeDOS());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getLoanList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ILoanFundDao.class).saveAll(reverseDto.getLoanList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getTermList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ITermFundDao.class).saveAll(reverseDto.getTermList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getTermLogList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ITermFundLogDao.class).saveAll(reverseDto.getTermLogList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(reverseDto.getLoanLogDOS()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ILoanFundLogDao.class).saveAll(reverseDto.getLoanLogDOS());
        ExceptionUtils.checkArgumentWithExtraMsg(MapUtils.isNotEmpty(reverseDto.getLedgerSeqDOMap()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, bizSerial);
        ILedgerSeqFundDao ledgerSeqDao = daoFactory.getDao(ILedgerSeqFundDao.class);
        reverseDto.getLedgerSeqDOMap().values().forEach(ledgerSeqDao::save);

    }


}
