package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lend.ILimitService;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Random;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DO_LEND_PREVIOUS)
public class BfLendApplyDoLendPreviousModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private ILendHoldService iLendHoldService;

    @Autowired
    private ILimitService limitService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.HOLD_DO_FAIL_POLLING);
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS);

        // 推单hold帐
        LendHoldResult holdResult = iLendHoldService.pushHoldV2Process(input, lendApplyBo);

        if (LendHoldResult.isPushHold(holdResult)) {
            return createPausedProcessResult("推单hold帐");
        }
        // hold账置失败后轮询
        if (LendHoldResult.isPushFail(holdResult)) {
            // 更新借款结果原因
            lendApplyBo.setLendResultReason(LEConstants.releaseHoldToFailDesc);
            // 新增log表
            LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
            String actBizSerial = lendRecordData.getBizSerial();
            lendEngineLogSupport.saveForHoldFail(actBizSerial, lendApplyBo.getLendApplyNo(), LEConstants.releaseHoldToFailDesc);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HOLD_DO_FAIL_POLLING, Boolean.TRUE);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.FALSE);
            return createSuccessProcessResult();
        }


        boolean flag = limitService.saveOrUpdateRateLimiterAndAcquire(lendApplyBo);
        Random random = new Random();
        int i = 0;
        while (!flag && i++ < configs.getLendLimitTokenRetryTimes()) {
            // 随机休眠 0 到 3000 毫秒
            int sleepTime = random.nextInt(3000);
            try {
                Thread.sleep(sleepTime);
            } catch (InterruptedException e) {
                log.info("", e);
            }
            flag = limitService.saveOrUpdateRateLimiterAndAcquire(lendApplyBo);

        }
        if (!flag) {
            return createPausedProcessResult("放款限流new");
        }
        return createSuccessProcessResult();
    }
}
