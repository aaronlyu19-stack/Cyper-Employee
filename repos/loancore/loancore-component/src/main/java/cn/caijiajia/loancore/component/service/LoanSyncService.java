package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.dto.TermExtLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import cn.caijiajia.loancore.common.resp.LoanSyncResp;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.TaskStatus;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanSyncManager;
import cn.caijiajia.loancore.component.mapper.LoanSyncMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.dal.dao.ILoanLogSyncTaskDao;
import cn.caijiajia.loancore.dal.dao.ILoanSyncSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanSyncSeqDO;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.enums.processor.LogIncomeProcessorFactory;
import cn.caijiajia.loancore.function.exception.RetryableException;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 账务同步服务
 *
 * @author wangzhicheng
 **/
@Slf4j
@Service
public class LoanSyncService {

    @Autowired
    private ProcessorChain processorChain;

    @Autowired
    private LedgerManager ledgerManager;

    @Autowired
    private LoanSyncManager loanSyncManager;

    @Autowired
    private DaoFactory daoFactory;

    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;

    @Autowired
    private Configs configs;

    /**
     * 账务同步
     *
     * @param loanSyncReq 账务同步请求
     * @return 账务同步响应
     */
    public LoanSyncResp syncLoan(LoanSyncReq loanSyncReq) {
        // 数据映射
        Integer shardingTotal = configs.getSyncLoanShardingTotal();
        LoanLogSyncTaskDO loanLogSyncTaskDO = LoanSyncMapper.INSTANCE.convertToLoanLogSyncTaskDO(loanSyncReq, shardingTotal);

        // 幂等性检查：根据 adjustId 和 billNo 查询是否已存在相同任务
        String adjustId = loanLogSyncTaskDO.getAdjustId();
        String billNo = loanLogSyncTaskDO.getBillNo();
        List<LoanLogSyncTaskDO> existingTasks = daoFactory.getDao(ILoanLogSyncTaskDao.class)
                .findByAdjustIdAndBillNo(adjustId, billNo);

        // 如果已存在相同的任务，则直接返回成功，不重复保存
        if (existingTasks != null && !existingTasks.isEmpty()) {
            return LoanSyncResp.newSuccessResp(new LoanSyncResp());
        }

        // 保存账务同步任务
        daoFactory.getDao(ILoanLogSyncTaskDao.class).save(loanLogSyncTaskDO);
        return LoanSyncResp.newSuccessResp(new LoanSyncResp());
    }

    /**
     * 处理账务同步任务
     *
     * @param loanLogSyncTaskDO 账务同步任务
     */
    public void handleLoanSyncTask(LoanLogSyncTaskDO loanLogSyncTaskDO) {
        try {

            // 获取借据同步序列号
            LoanSyncSeqDO loanSyncSeq = loanSyncManager.getNextLoanSyncSeq(
                loanLogSyncTaskDO.getUid(),
                loanLogSyncTaskDO.getBillNo()
            );
            int currentEventId = loanSyncSeq.getEventId();

            int syncEventId = Integer.parseInt(loanLogSyncTaskDO.getShEventId());

            TaskStatus newStatus = TaskStatus.SUCCESS;
            // 事件ID相同，执行同步逻辑
            if (syncEventId == currentEventId) {
                logSyncIncome(loanLogSyncTaskDO);
                // 保存账务同步序列日志
                daoFactory.getDao(ILoanSyncSeqDao.class).save(loanSyncSeq);
            } else {
                // 事件ID不匹配，更新任务状态
                newStatus = syncEventId < currentEventId
                    ? TaskStatus.IGNORE
                    : TaskStatus.RETRY;
            }
            loanLogSyncTaskDO.setHandleStatus(newStatus.name());
        } catch (RetryableException e) {
            log.warn("任务需要重试，billNo={}, adjustId={}, reason={}",
                    loanLogSyncTaskDO.getBillNo(), loanLogSyncTaskDO.getAdjustId(), e.getMessage());
            loanLogSyncTaskDO.setHandleStatus(TaskStatus.RETRY.name());
            loanLogSyncTaskDO.setFailReason(StringUtils.left(e.getMessage(), 200));
        } catch (Exception e) {
            log.error("处理账务同步任务失败，billNo={}, adjustId={}",
                    loanLogSyncTaskDO.getBillNo(), loanLogSyncTaskDO.getAdjustId(), e);
            loanLogSyncTaskDO.setHandleStatus(TaskStatus.FAILED.name());
            // 保存失败信息并截取长度
            loanLogSyncTaskDO.setFailReason(StringUtils.left(e.getMessage(), 200));
        }
        daoFactory.getDao(ILoanLogSyncTaskDao.class).save(loanLogSyncTaskDO);
    }

    /**
     * 同步账务
     *
     * @param loanLogSyncTaskDO 账务同步任务
     */
    public void logSyncIncome(LoanLogSyncTaskDO loanLogSyncTaskDO) {
        // 构建同步上下文
        LogIncomeContext context = buildContext(loanLogSyncTaskDO);
        // 获取同步处理器列表
        List<String> processorList = LogIncomeProcessorFactory.getProcessorList(context.getLoanEventEnum().name());
        // 执行处理器链
        processorChain.doProcess(context, processorList);
    }

    private LogIncomeContext buildContext(LoanLogSyncTaskDO loanLogSyncTaskDO) {
        LogIncomeContext context = LoanSyncMapper.INSTANCE.convertContext(loanLogSyncTaskDO);
        SystemStatusDO systemStatus = dailyRepositoryProxy.querySystemStatus();
        context.setOrg(systemStatus.getOrg());
        context.setBusinessDate(systemStatus.getBusinessDate());
        // todo 小贷事件映射
        context.setLoanEventEnum(LoanEventEnum.valueFrom(loanLogSyncTaskDO.getLoanLog().getAdjustType()));
        context.setTermLog(ClsCollectionUtil.sortByFieldWithOrder(context.getTermLog(), TermLogDTO::getTermNo, true));
        context.setTermExtLog(ClsCollectionUtil.sortByFieldWithOrder(context.getTermExtLog(), TermExtLogDTO::getTermId, true));
        return context;
    }

}
