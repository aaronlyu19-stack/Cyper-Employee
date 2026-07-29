package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.constant.MagicClientFaceConstants;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.base.BfLendApplyLendHoldReleaseCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Map;

import static cn.caijiajia.lendengine.common.util.DateUtil.PATTERN_ALL;

/**
 * push hold释放节点
 *
 * @author 付晓飞
 * @date 2025/8/25 14:34
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_PUSH_HOLD_RELEASE)
public class BfLendApplyPushHoldReleaseModule extends BfLendApplyLendHoldReleaseCommonModule {

    @Autowired
    private ILendHoldService lendHoldService;

    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private LendengineFunctions functions;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Override
    protected OrderHoldTypeEnum orderHoldType() {
        return OrderHoldTypeEnum.PUSH_HOLD;
    }

    @Override
    protected boolean canRelease(ProcessContext<LendApplyCommitContext> processContext) {
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.HOLD_DO_FAIL_POLLING);
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS);
        LendApplyCommitContext context = processContext.getRequestParam();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        // 执行推单hold逻辑（带白名单校验）
        Pair<LendHoldResult, String> holdResult = lendHoldService.pushHoldV2(input, lendApplyBo);
        if (holdResult != null && LendHoldResult.isContinueLend(holdResult.getKey())) {
            holdResult = lendHoldService.pushHoldByDecision(processContext);
            if (holdResult != null && LendHoldResult.isContinueLend(holdResult.getKey())) {
                // 策略结果不为空且可以继续放款，返回可以释放
                return true;
            }
        }
        // 执行小批量放款配置释放
        LendHoldResult lendHoldResult = lendHoldService.releaseOrderByReleaseConfig(lendApplyBo);
        log.info("小批量放款返回结果为：{}，借款流水号:{}", lendHoldResult, context.getInput().getBizSerial());
        if (LendHoldResult.isPushFail(lendHoldResult)) {
            // 更新借款结果原因
            lendApplyBo.setLendResultReason(LEConstants.releaseHoldToFailDesc);
            // 新增log表
            LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
            String actBizSerial = lendRecordData.getBizSerial();
            lendEngineLogSupport.saveForHoldFail(actBizSerial, lendApplyBo.getLendApplyNo(), LEConstants.releaseHoldToFailDesc);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HOLD_DO_FAIL_POLLING, Boolean.TRUE);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.FALSE);
            return true;
        }
        return LendHoldResult.isContinueLend(lendHoldResult);
    }

    @Override
    protected boolean releaseProcess(ProcessContext<LendApplyCommitContext> processContext, boolean timeout) {
        LendApplyCommitContext context = processContext.getRequestParam();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyCommitInput input = context.getInput();
        LendApply lendApply = lendApplyService.getByBizSerial(input.getBizSerial(), false);
        // 1. 更新extField
        Map<String, Object> extFieldMap = lendApplyBo.getExtField();
        extFieldMap.put(LendExtFieldEnum.PUSH_HOLD_END.getKey(), DateUtil.convert2Str(new Date(), PATTERN_ALL));
        facadeLendApplySpecialRepository.updateLendApplyExtensionBySerial(input.getBizSerial(), extFieldMap);
        // 2. 更新申请状态
        boolean isSend = lendApplyService.safeUpdateApplyStatus(input.getBizSerial(), LendApplyStatus.lending, lendApply.getApplyStatus(),
                "推至资方前hold帐结束", null, lendApply.getLendApplyNo(), lendRecordDataBo.getBizSerial());
        // 3. 推送总金额到redis
        if (lendHoldService.releaseOrderRedis(lendApply.getOrderNo(), lendApply.getAssetProductId()) && isSend) {
            functions.sendDataToMagic(lendRecordDataBo.getAssetId(), MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, new Date(),
                    (long) -BizFlowFieldGetter.lendAmount(input, lendApplyBo), true, null, account.getAccountType());
            return true;
        }
        return false;
    }
}
