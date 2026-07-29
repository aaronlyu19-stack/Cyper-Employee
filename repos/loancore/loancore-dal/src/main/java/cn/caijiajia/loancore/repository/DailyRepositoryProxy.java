package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * <pre>
 * 日切相关存储代理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/19
 */
@Service
public class DailyRepositoryProxy {

    @Value("${loancore.system.org}")
    private String org;
    @Autowired
    private DaoFactory daoFactory;

    /**
     * 保存系统状态
     *
     * @param systemStatusDO
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SystemStatusDO systemStatusDO) {
        systemStatusDO.setOrg(org);
        final ISystemStatusDao systemStatusDao = daoFactory.getDao(ISystemStatusDao.class);
        systemStatusDao.save(systemStatusDO);
    }

    public SystemStatusDO querySystemStatus() {
        final ISystemStatusDao systemStatusDao = daoFactory.getDao(ISystemStatusDao.class);
        return systemStatusDao.findSystemStatus(org);
    }

    /**
     * 获取当前业务日期
     *
     * @return 业务日期
     */
    public LocalDate getProcessDate() {
        SystemStatusDO systemStatusDO = querySystemStatus();
        ExceptionUtils.checkNotNull(systemStatusDO, "queryCutDayStatus error.");
        return systemStatusDO.getProcessDate();
    }

    /**
     * 根据pod查询日切信息
     *
     * @param pod 节点编码
     * @return 系统状态
     */
    public SystemStatusDO queryCutDayStatus(int pod) {
        final ISystemStatusDao systemStatusDao = daoFactory.getDao(ISystemStatusDao.class);
        int i = 0;
        while (true) {
            SystemStatusDO systemStatus = systemStatusDao.findSystemStatus(org);
            if (pod == 0) {
                return systemStatus;
            }
            if (LocalDate.now().equals(systemStatus.getBusinessDate())) {
                return systemStatus;
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            i++;
            // ~ 次数过大时终止
            if (i > 60) {
                throw new LoanBizException(ErrorResponseEnum.CUT_DAY_SYSTEM_STATUS_ERROR);
            }
        }


    }

    /**
     * 日切业务数据保存
     *
     * @param dbLoanList          借据
     * @param dbLoanExtDOCollect  订单 扩展信息
     * @param dbTermList          分期
     * @param dbLoanLogDOS        借据log
     * @param dbTermLogDOS        期供log
     * @param loanCodeDOS         交易码
     * @param ledgerSeqDOs        序列号
     * @param subLoanDOCollect    子借据
     * @param subTermDOCollect    子期供
     * @param subLoanLogDOCollect 子借据log
     * @param subTermLogDOCollect 子期供log
     */
    public void cutDay(List<LoanDO> dbLoanList, List<LoanExtDO> dbLoanExtDOCollect, List<TermDO> dbTermList,
                       List<LoanLogDO> dbLoanLogDOS, List<TermLogDO> dbTermLogDOS,
                       List<LoanCodeDO> loanCodeDOS, List<LedgerSeqDO> ledgerSeqDOs,
                       List<SubLoanDO> subLoanDOCollect, List<SubTermDO> subTermDOCollect,
                       List<SubLoanLogDO> subLoanLogDOCollect, List<SubTermLogDO> subTermLogDOCollect,
                       List<TermExtLogDO> termExtLogDOS, List<TermExtDO> termExtDOCollect) {
        ExceptionUtils.checkNotEmpty(dbLoanList, ErrorResponseEnum.CUT_DAY_ORDER_NULL);
        daoFactory.getDao(ILoanDao.class).saveAll(dbLoanList);
        if (CollectionUtils.isNotEmpty(dbLoanExtDOCollect)) {
            daoFactory.getDao(ILoanExtDao.class).saveAll(dbLoanExtDOCollect);
        }
        if (CollectionUtils.isNotEmpty(dbTermList)) {
            daoFactory.getDao(ITermDao.class).saveAll(dbTermList);
        }
        if (CollectionUtils.isNotEmpty(dbLoanLogDOS)) {
            daoFactory.getDao(ILoanLogDao.class).saveAll(dbLoanLogDOS);
        }
        if (CollectionUtils.isNotEmpty(dbTermLogDOS)) {
            daoFactory.getDao(ITermLogDao.class).saveAll(dbTermLogDOS);
        }
        if (CollectionUtils.isNotEmpty(termExtLogDOS)) {
            daoFactory.getDao(ITermExtLogDao.class).saveAll(termExtLogDOS);
        }
        if (CollectionUtils.isNotEmpty(loanCodeDOS)) {
            daoFactory.getDao(ILoanCodeDao.class).saveLoanCode(loanCodeDOS);
        }
        if (CollectionUtils.isNotEmpty(ledgerSeqDOs)) {
            ILedgerSeqDao ledgerSeqDao = daoFactory.getDao(ILedgerSeqDao.class);
            ledgerSeqDOs.forEach(ledgerSeqDao::save);
        }
        if (CollectionUtils.isNotEmpty(subLoanDOCollect)) {
            daoFactory.getDao(ISubLoanDao.class).saveAll(subLoanDOCollect);
        }
        if (CollectionUtils.isNotEmpty(subTermDOCollect)) {
            daoFactory.getDao(ISubTermDao.class).saveAll(subTermDOCollect);
        }
        if (CollectionUtils.isNotEmpty(subLoanLogDOCollect)) {
            daoFactory.getDao(ISubLoanLogDao.class).saveAll(subLoanLogDOCollect);
        }
        if (CollectionUtils.isNotEmpty(subTermLogDOCollect)) {
            daoFactory.getDao(ISubTermLogDao.class).saveAll(subTermLogDOCollect);
        }
        if (CollectionUtils.isNotEmpty(termExtDOCollect)) {
            daoFactory.getDao(ITermExtDao.class).saveAll(termExtDOCollect);
        }

    }

    public void skipRecord(BatchSkipRecordDO skipRecordDO) {
        IBatchSkipRecordDao skipRecordDao = daoFactory.getDao(IBatchSkipRecordDao.class);
        skipRecordDao.saveAll(Lists.newArrayList(skipRecordDO));
    }


}
