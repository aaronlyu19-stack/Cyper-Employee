package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import cn.caijiajia.loancore.repository.dto.SubRepayDTO;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * <pre>
 * 订单相关存储代理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/19
 */
@Service
public class RepayRepositoryProxy {
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;

    /**
     * 保存还款申请
     *
     * @param repayDTO 还款对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void repayApply(RepayDTO repayDTO) {
        // 新增订单交易记录
        final List<OrderDO> orderList = repayDTO.getOrderList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayDTO.getRepaySerialNo());
        daoFactory.getDao(IOrderDao.class).saveAll(orderList);
        // 更新分期支付状态
        final List<TermDO> termList = repayDTO.getTermList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termList), ErrorResponseEnum.REPAY_APPLY_TERM_NULL, repayDTO.getRepaySerialNo());
        daoFactory.getDao(ITermDao.class).saveAll(termList);
    }


    /**
     * 还款解锁
     *
     * @param repayDTO 还款对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void repayClear(RepayDTO repayDTO) {
        // 新增订单交易记录
        final List<OrderDO> orderList = repayDTO.getOrderList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayDTO.getRepaySerialNo());
        daoFactory.getDao(IOrderDao.class).saveAll(orderList);
        // 更新分期支付状态
        final List<TermDO> termList = repayDTO.getTermList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termList), ErrorResponseEnum.REPAY_APPLY_TERM_NULL, repayDTO.getRepaySerialNo());
        daoFactory.getDao(ITermDao.class).saveAll(termList);
        // 更新订单
        final List<LoanDO> loanList = repayDTO.getLoanList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanList), ErrorResponseEnum.REPAY_APPLY_LOAN_NULL, repayDTO.getRepaySerialNo());
    }

    /**
     * 还款入账
     *
     * @param repayDTO 还款相关数据库对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void repayIncome(RepayDTO repayDTO) {
        String repayApplyNo = repayDTO.getRepaySerialNo();
        IOrderDao orderDao = daoFactory.getDao(IOrderDao.class);
        orderDao.saveAll(repayDTO.getOrderList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getOrderList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getLoanList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ILoanDao.class).saveAll(repayDTO.getLoanList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getTermList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ITermDao.class).saveAll(repayDTO.getTermList());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getLoanLogDOS()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ILoanLogDao.class).saveAll(repayDTO.getLoanLogDOS());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getTermLogList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ITermLogDao.class).saveAll(repayDTO.getTermLogList());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getLoanCodeDOS()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayApplyNo);
        daoFactory.getDao(ILoanCodeDao.class).saveLoanCode(repayDTO.getLoanCodeDOS());

        ExceptionUtils.checkArgumentWithExtraMsg(MapUtils.isNotEmpty(repayDTO.getLedgerSeqDOMap()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayApplyNo);
        ILedgerSeqDao ledgerSeqDao = daoFactory.getDao(ILedgerSeqDao.class);
        repayDTO.getLedgerSeqDOMap().values().forEach(ledgerSeqDao::save);

        // 信贷账户统计信息更新
        accountRepositoryProxy.updateAccountAndCustomer(repayDTO.getLoanList());
    }


    /**
     * 批量还款入账
     *
     * @param repayDTO    借据对象
     * @param subRepayDTO 子借据对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void repayIncome(RepayDTO repayDTO, SubRepayDTO subRepayDTO) {
        repayIncome(repayDTO);
        if (subRepayDTO != null) {
            repayIncome(subRepayDTO);
        }
    }

    private void repayIncome(SubRepayDTO repayDTO) {
        if (repayDTO == null) {
            return;
        }
        String repayApplyNo = repayDTO.getRepaySerialNo();

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getLoanList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ISubLoanDao.class).saveAll(repayDTO.getLoanList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getTermList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ISubTermDao.class).saveAll(repayDTO.getTermList());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getLoanLogDOS()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ISubLoanLogDao.class).saveAll(repayDTO.getLoanLogDOS());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getTermLogList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ISubTermLogDao.class).saveAll(repayDTO.getTermLogList());

        ExceptionUtils.checkArgumentWithExtraMsg(MapUtils.isNotEmpty(repayDTO.getLedgerSeqDOMap()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayApplyNo);
        ILedgerSeqDao ledgerSeqDao = daoFactory.getDao(ILedgerSeqDao.class);
        repayDTO.getLedgerSeqDOMap().values().forEach(ledgerSeqDao::save);

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayDTO.getLoanCodeDOS()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayApplyNo);
        daoFactory.getDao(ILoanCodeDao.class).saveLoanCode(repayDTO.getLoanCodeDOS());


    }

    /**
     * 修复中禾信的还款时间
     *
     * @param fixRepayTimeDo 修复参数
     */
    @Transactional(rollbackFor = Exception.class)
    public void fixRepayTime(FixRepayTimeDo fixRepayTimeDo) {
        ITermLogDao dao = daoFactory.getDao(ITermLogDao.class);
        List<TermLogDO> termLogDOS = dao.findByAdjustId(fixRepayTimeDo.getUid(), fixRepayTimeDo.getAdjustId());
        if (CollectionUtils.isEmpty(termLogDOS)) {
            return;
        }
        termLogDOS.forEach(
                termLogDO -> {
                    termLogDO.setTransTime(DateUtil.toLocalDateTime(fixRepayTimeDo.getTransTime()));
                    if (termLogDO.getPostTermStatus() == TermStatus.S) {
                        ITermDao termDao = daoFactory.getDao(ITermDao.class);
                        TermDO term = termDao.findTerm(fixRepayTimeDo.getUid(), termLogDO.getTermId());
                        term.setPaidOutTime(DateUtil.toLocalDateTime(fixRepayTimeDo.getTransTime()));
                        termDao.save(term);
                    }
                }
        );
        dao.saveAll(termLogDOS);
        ILoanLogDao loanLogDao = daoFactory.getDao(ILoanLogDao.class);
        List<LoanLogDO> loanLogList = loanLogDao.findLoanLogList(fixRepayTimeDo.getUid(), fixRepayTimeDo.getAdjustId());
        loanLogList.forEach(loanLogDO -> {
            if (loanLogDO.getPostLoanStatus() == LoanStatus.S) {
                ILoanDao loanDao = daoFactory.getDao(ILoanDao.class);
                LoanDO loan = loanDao.findLoan(fixRepayTimeDo.getUid(), loanLogDO.getBillNo());
                loan.setPaidOutTime(DateUtil.toLocalDateTime(fixRepayTimeDo.getTransTime()));
                loanDao.save(loan);
            }
        });
        // 更新tc
        ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        List<LoanCodeDO> loanCodeDOS = loanCodeDao.findByUidBizSerial(fixRepayTimeDo.getUid(), fixRepayTimeDo.getAdjustId());
        loanCodeDOS.forEach(loanCodeDO -> loanCodeDO
                .setTradeDate(DateUtil.toLocalDateTime(fixRepayTimeDo.getTransTime())));
        loanCodeDao.saveLoanCode(loanCodeDOS);

        // ~ 更新termFundLog
        ITermFundLogDao termFundLogDao = daoFactory.getDao(ITermFundLogDao.class);
        List<TermFundLogDO> fundTermLogDOS = termFundLogDao
                .findByUid(fixRepayTimeDo.getUid(), fixRepayTimeDo.getAdjustId());
        if (CollectionUtils.isEmpty(fundTermLogDOS)) {
            return;
        }
        fundTermLogDOS.forEach(
                termFundLogDO -> {
                    termFundLogDO.setTransTime(DateUtil.toLocalDateTime(fixRepayTimeDo.getTransTime()));
                    if (termFundLogDO.getPostTermStatus() == TermStatus.S) {
                        termFundLogDO.setPaidOutTime(DateUtil.toLocalDateTime(fixRepayTimeDo.getTransTime()));
                        ITermFundDao termFundDao = daoFactory.getDao(ITermFundDao.class);
                        TermFundDO term = termFundDao.findTerm(fixRepayTimeDo.getUid(), termFundLogDO.getTermId());
                        term.setPaidOutTime(DateUtil.toLocalDateTime(fixRepayTimeDo.getTransTime()));
                        termFundDao.saveAll(Lists.newArrayList(term));
                    }
                }
        );
        termFundLogDao.saveAll(fundTermLogDOS);

        ILoanCodeFundDao loanCodeFundDao = daoFactory.getDao(ILoanCodeFundDao.class);
        List<LoanCodeFundDO> loanCodeFundDOS = loanCodeFundDao.findByUid(fixRepayTimeDo.getUid(), fixRepayTimeDo.getAdjustId());
        loanCodeFundDOS.forEach(loanCodeDO -> loanCodeDO
                .setTradeDate(DateUtil.toLocalDateTime(fixRepayTimeDo.getTransTime())));
        loanCodeFundDao.saveAll(loanCodeFundDOS);
        ILoanFundLogDao loanFundLogDao = daoFactory.getDao(ILoanFundLogDao.class);
        List<LoanFundLogDO> loanFundLogDOList = loanFundLogDao.findByUid(fixRepayTimeDo.getUid(), fixRepayTimeDo.getAdjustId());
        loanFundLogDOList.forEach(loanLogDO -> {
            if (loanLogDO.getPostLoanStatus() == LoanStatus.S) {
                ILoanFundDao loanFundDao = daoFactory.getDao(ILoanFundDao.class);
                LoanFundDO loanFund = loanFundDao.findLoanFund(fixRepayTimeDo.getUid(), loanLogDO.getBillNo());
                loanFund.setPaidOutTime(DateUtil.toLocalDateTime(fixRepayTimeDo.getTransTime()));
                loanFundDao.save(loanFund);
            }
        });
    }

    /**
     * 修复逾期天数
     *
     * @param uid    用户id
     * @param billNo 单据号
     */
    @Transactional(rollbackFor = Exception.class)
    public void fixOverDueDays(String uid, String billNo) {
        ILoanDao loanDao = daoFactory.getDao(ILoanDao.class);
        LoanDO loan = loanDao.findLoan(uid, billNo);
        ITermDao termDao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList = termDao.findTermList(uid, billNo);
        // 获取系统时间
        SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        termList.forEach(term -> {
            LocalDate endDate = term.getPaidOutTime() != null ? term.getPaidOutTime().toLocalDate() : systemStatusDO.getBusinessDate();
            // 计算逾期天数
            int days = Math.max(LocalDateUtil.betweenDay(term.getPmtDueDate(), endDate), 0);
            term.setOverdueDays(days);
            term.setHstMaxOverdueDays( days);
            term.setHstMaxOverdueStage(OverDueStage.calOverDueStage(days));
        });
        loan.setOverdueDays(termList.stream().mapToInt(value -> IntegerUtil.null2Zero(value.getOverdueDays())).max().orElse(0));
        loanDao.save(loan);
        termDao.saveAll(termList);
    }
}
