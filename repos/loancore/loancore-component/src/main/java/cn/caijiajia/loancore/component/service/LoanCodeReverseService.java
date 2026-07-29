package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.req.LoanCodeReverseReq;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeContext;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeFundContext;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.enums.processor.ReverseLoanCodeFundProcessType;
import cn.caijiajia.loancore.function.enums.processor.ReverseLoanCodeProcessType;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 冲销方法
 *
 * @description: ReverseServvice
 * @author: zfl
 * @create: 2025-10-22 17:26
 **/
@Service
public class LoanCodeReverseService {

    @Autowired
    private ProcessorChain processorChain;
    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;

    /**
     * 冲销
     * @param req  req
     */
    @DistLock(lockKeyPreFix = "loancode:reverse:", lockKey = {"#req.uid"})
    public void reverse(LoanCodeReverseReq req) {
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(req.getUid()), "uid");
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(req.getBizSerial()), "流水号不能为空");
        final SystemStatusDO systemStatus = dailyRepositoryProxy.querySystemStatus();
        ExceptionUtils.checkArgument(systemStatus != null, "系统状态为空");
        ReverseLoanCodeContext context = new ReverseLoanCodeContext();
        context.setOrg(systemStatus.getOrg());
        context.setBusinessDate(systemStatus.getBusinessDate());
        context.setUid(req.getUid());
        context.setBizSerial(req.getBizSerial());
        // 执行调用处理器链
        processorChain.doProcess(context, ReverseLoanCodeProcessType.getProcessorList());
    }

    /**
     * 冲销资金
     * @param req  req
     */
    @DistLock(lockKeyPreFix = "loancode:fundReverse:", lockKey = {"#req.uid"})
    public void fundReverse(LoanCodeReverseReq req) {
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(req.getUid()), "uid");
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(req.getBizSerial()), "流水号不能为空");
        final SystemStatusDO systemStatus = dailyRepositoryProxy.querySystemStatus();
        ExceptionUtils.checkArgument(systemStatus != null, "系统状态为空");
        ReverseLoanCodeFundContext context = new ReverseLoanCodeFundContext();
        context.setOrg(systemStatus.getOrg());
        context.setBusinessDate(systemStatus.getBusinessDate());
        context.setUid(req.getUid());
        context.setBizSerial(req.getBizSerial());
        // 执行调用处理器链
        processorChain.doProcess(context, ReverseLoanCodeFundProcessType.getProcessorList());
    }
}
