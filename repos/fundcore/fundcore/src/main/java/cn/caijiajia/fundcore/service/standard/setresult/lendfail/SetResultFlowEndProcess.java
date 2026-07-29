package cn.caijiajia.fundcore.service.standard.setresult.lendfail;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flow.BizFlowConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;


/**
 * 置结果：业务流置结束
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 20:09
 * @Version 1.0
 **/
@Slf4j
@Component
public class SetResultFlowEndProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private DistributedLock distributedLock;

    /**
     * 授信失败结果处理
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String bizSerial = lendTransBo.getBizSerial();
        BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(bizSerial, null);
        if (BizFlowStatus.SUCCESS.name().equals(bfFlowInfo.getExecStatus())) {
            context.addFact(DecisionInputConstant.FACT_CHECK_DATA_COMMON, StatusEnum.FAILED);
            return createSuccessProcessResult();
        }
        String lockKey = String.format(BizFlowConstant.FLOW_LOCK_PREFIX, bizSerial);
        boolean isLocked = distributedLock.tryLock(lockKey);
        if (!isLocked) {
            log.warn("卡单置失败,分布式锁获取失败，执行出错,lockKey={}", lockKey);
            return createPausedProcessResult("分布式锁获取失败");
        }
        try {
            context.addFact(DecisionInputConstant.FACT_CHECK_IS_FUND_STANDARD, bfFlowInfo.getBizKey().startsWith("fundcore_standard") ? YesNoEnum.YES : YesNoEnum.NO);
            bfFlowService.updateFlowStatusToSuc(Arrays.asList(bizSerial));
        } finally {
            distributedLock.unlock(lockKey);
        }
        return createSuccessProcessResult();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}