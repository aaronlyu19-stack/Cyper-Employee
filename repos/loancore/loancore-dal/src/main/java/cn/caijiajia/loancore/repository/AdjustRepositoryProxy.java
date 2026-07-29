package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import cn.caijiajia.loancore.repository.dto.RepayFundDTO;
import cn.caijiajia.loancore.repository.dto.SubRepayDTO;
import cn.caijiajia.loancore.repository.dto.SyncTermDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 订单相关存储代理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/19
 */
@Service
public class AdjustRepositoryProxy {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    /**
     * 调整入账
     *
     */
    @Transactional(rollbackFor = Exception.class)
    public void income(SyncTermDTO syncTermDTO) {
        String adjustSerialNo = syncTermDTO.getAdjustSerialNo();
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(syncTermDTO.getLoanDOList()),
                ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, adjustSerialNo);
        daoFactory.getDao(ILoanDao.class).saveAll(syncTermDTO.getLoanDOList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(syncTermDTO.getTermList()),
                ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, adjustSerialNo);
        daoFactory.getDao(ITermDao.class).saveAll(syncTermDTO.getTermList());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(syncTermDTO.getTermLogDOList()),
                ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, adjustSerialNo);
        daoFactory.getDao(ILoanLogDao.class).saveAll(syncTermDTO.getLoanLogDOList());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(syncTermDTO.getTermList()),
                ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, adjustSerialNo);
        daoFactory.getDao(ITermLogDao.class).saveAll(syncTermDTO.getTermLogDOList());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(syncTermDTO.getTermList()),
                ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, adjustSerialNo);
        daoFactory.getDao(ILoanCodeDao.class).saveLoanCode(syncTermDTO.getLoanCodeDOList());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(syncTermDTO.getLedgerSeqDOList()),
                ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, adjustSerialNo);
        ILedgerSeqDao ledgerSeqDao = daoFactory.getDao(ILedgerSeqDao.class);
        syncTermDTO.getLedgerSeqDOList().forEach(ledgerSeqDao::save);

        // 信贷账户统计信息更新
        accountRepositoryProxy.updateAccountAndCustomer(syncTermDTO.getLoanDOList());
    }


}
