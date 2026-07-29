package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import cn.caijiajia.loancore.repository.dto.RepayFundDTO;
import cn.caijiajia.loancore.repository.dto.SubRepayDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 订单相关存储代理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/19
 */
@Service
public class FundRepayRepositoryProxy {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    /**
     * 资金账-保存还款申请
     *
     * @param repayFundDTO 资方还款对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void repayFundApply(RepayFundDTO repayFundDTO) {
        // 新增订单交易记录
        final List<OrderFundDO> orderFundList = repayFundDTO.getOrderFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderFundList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayFundDTO.getRepaySerialNo());
        daoFactory.getDao(IOrderFundDao.class).saveAll(orderFundList);
        // 更新分期支付状态
        final List<TermFundDO> termFundList = repayFundDTO.getTermFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termFundList), ErrorResponseEnum.REPAY_APPLY_TERM_NULL, repayFundDTO.getRepaySerialNo());
        daoFactory.getDao(ITermFundDao.class).saveAll(termFundList);
    }

    /**
     * 资金账-还款解锁
     *
     * @param repayFundDTO 资方还款对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void repayFundClear(RepayFundDTO repayFundDTO) {
        // 新增订单交易记录
        final List<OrderFundDO> orderFundList = repayFundDTO.getOrderFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderFundList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayFundDTO.getRepaySerialNo());
        daoFactory.getDao(IOrderFundDao.class).saveAll(orderFundList);
        // 更新分期支付状态
        final List<TermFundDO> termFundList = repayFundDTO.getTermFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termFundList), ErrorResponseEnum.REPAY_APPLY_TERM_NULL, repayFundDTO.getRepaySerialNo());
        daoFactory.getDao(ITermFundDao.class).saveAll(termFundList);
    }

    /**
     * 还款入账
     *
     * @param repayFundDTO 资方还款对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void repayFundIncome(RepayFundDTO repayFundDTO) {
        final String repayApplyNo = repayFundDTO.getRepaySerialNo();
        // cls_order_fund
        final List<OrderFundDO> orderFundList = repayFundDTO.getOrderFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderFundList), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(IOrderFundDao.class).saveAll(orderFundList);
        // cls_loan_fund
        final List<LoanFundDO> loanFundList = repayFundDTO.getLoanFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanFundList), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ILoanFundDao.class).saveAll(loanFundList);
        // cls_term_fund
        final List<TermFundDO> termFundList = repayFundDTO.getTermFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termFundList), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ITermFundDao.class).saveAll(termFundList);
        // cls_loan_fund_log
        final List<LoanFundLogDO> loanFundLogList = repayFundDTO.getLoanFundLogList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanFundLogList), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ILoanFundLogDao.class).saveAll(loanFundLogList);
        // cls_term_fund_log
        final List<TermFundLogDO> termFundLogList = repayFundDTO.getTermFundLogList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termFundLogList), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, repayApplyNo);
        daoFactory.getDao(ITermFundLogDao.class).saveAll(termFundLogList);
        // loan_code_fund
        final List<LoanCodeFundDO> loanCodeList = repayFundDTO.getLoanCodeList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanCodeList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayApplyNo);
        daoFactory.getDao(ILoanCodeFundDao.class).saveAll(loanCodeList);
        //  ledger_seq_fund
        final List<LedgerSeqFundDO> ledgerSeqFundList = repayFundDTO.getLedgerSeqFundList();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(ledgerSeqFundList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayApplyNo);
        daoFactory.getDao(ILedgerSeqFundDao.class).saveAll(ledgerSeqFundList);
    }
}
