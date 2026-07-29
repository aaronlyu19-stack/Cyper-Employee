package cn.caijiajia.loancore.component.service.sync;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.sync.context.SyncTermContext;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.enums.processor.lend.JointLendTrialProcessorType;
import cn.caijiajia.loancore.function.enums.processor.sync.FundSyncTermProcessorType;
import cn.caijiajia.loancore.function.enums.processor.sync.SyncTermProcessorType;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SyncTermService {
    @Autowired
    private ProcessorChain processorChain;
    @Autowired
    @Setter
    private DailyRepositoryProxy dailyRepositoryProxy;

    /**
     * 同步调整客户账分期计划
     * @param syncTermBO 分期同步对象
     * @return 同步后的分期列表
     */
    @DistLock(lockKeyPreFix = "loancore:syncAdjust:", lockKey = {"#syncTermBO.uid"})
    public List<TermBO> syncAdjust(SyncTermBO syncTermBO) {
        // 获取系统日期
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        syncTermBO.setBusinessDate(systemStatusDO.getBusinessDate());
        SyncTermContext context = new SyncTermContext()
                .setSyncTermBO(syncTermBO);
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(syncTermBO.getBusinessDate());
        // 执行调用处理器链
        processorChain.doProcess(context, SyncTermProcessorType.getProcessorList());
        return context.getCurrentTermMap().get(syncTermBO.getBillNo());
    }

    /**
     * 同步调整资金账分期计划
     * @param syncTermBO 分期同步对象
     * @return 同步后的分期列表
     */
    @DistLock(lockKeyPreFix = "loancore:syncFundAdjust:", lockKey = {"#syncTermBO.uid"})
    public List<TermBO> syncFundAdjust(SyncTermBO syncTermBO) {
        // 获取系统日期
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        syncTermBO.setBusinessDate(systemStatusDO.getBusinessDate());
        SyncTermContext context = new SyncTermContext()
                .setSyncTermBO(syncTermBO);
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(syncTermBO.getBusinessDate());
        // 执行调用处理器链
        processorChain.doProcess(context, FundSyncTermProcessorType.getProcessorList());
        return context.getCurrentTermMap().get(syncTermBO.getBillNo());
    }
}
