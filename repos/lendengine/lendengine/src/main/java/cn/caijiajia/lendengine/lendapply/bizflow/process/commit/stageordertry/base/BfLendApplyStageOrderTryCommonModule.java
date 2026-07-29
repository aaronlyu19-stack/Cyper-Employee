package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.base;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.lendengine.bo.TnqBillInfo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowResponseUtils;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.LoanCoreStageOrderTryService;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.TnqBillGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liMingLiang
 */
@Slf4j
public abstract class BfLendApplyStageOrderTryCommonModule extends AbstractLendApplyCommitBizFlowService {

    /**
     * 直接透传错误信息的错误码
     */
    private static final List<Integer> PASS_THROUGH_ERROR_CODE = new ArrayList<>();

    static {
        PASS_THROUGH_ERROR_CODE.add(ErrorRspCode.LEND_LIMIT_TRANSFINITE.getCode());
    }

    @Autowired
    protected LoanCoreStageOrderTryService loanCoreStageOrderTryService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();

        try {
            boolean b = stageOrderTryForStageOrder(input, lendApplyBo);
            if (!b) {
                BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.LOAN_AUDIT_SUCCESS);
                return createPausedProcessResult("创建核心订单中");
            }
            TnqBillInfo tnqBillInfo = lendBizCacheProxyService.safetyTnqBillInfo(input.getBizSerial(), TnqBillGatherReq.builder()
                    .uid(input.getUid())
                    .stageOrderNo(lendApplyBo.getStageOrderNo())
                    .build(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE);
            if (StringUtils.equals(StageOrderStatus.LEND_FAIL.name(), tnqBillInfo.getLendStatus())) {
                throw ExceptionUtils.newClientException(ErrorRspCode.REPEAT_LEND_CONFIRM);
            }
        } catch (HttpClientException e) {
            lendApplyBo.updateLendResultReason("创建订单远端API异常置失败");
            LELog.warn(log, e, () -> LogPayLoad.of(ErrorRspCode.STAGE_ORDER_TRY_ERROR.getMsg(), input.getBizSerial()));
            BizFlowResponseUtils.assembleSceneForBlock(context, e);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.STAGE_ORDER_LOCK_SUCCESS, Boolean.FALSE);
            return createSuccessProcessResult();
        } catch (CjjClientException e) {
            lendApplyBo.updateLendResultReason("创建订单业务异常置失败");
            LELog.warn(log, e, () -> LogPayLoad.of(ErrorRspCode.STAGE_ORDER_TRY_ERROR.getMsg(), input.getBizSerial()));
            BlockScenePayload blockScenePayload;
            if (PASS_THROUGH_ERROR_CODE.contains(e.getCode())) {
                blockScenePayload = MonitorAdaptorUtils.createBlockScenePayload(e.getCode(), e.getMessage());
            } else {
                blockScenePayload = MonitorAdaptorUtils.createBlockScenePayload(e.getCode(), ErrorRspCode.STAGE_ORDER_TRY_ERROR.getMsg(), e.getMessage());
            }
            BizFlowResponseUtils.assembleSceneForBlock(context, blockScenePayload);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.STAGE_ORDER_LOCK_SUCCESS, Boolean.FALSE);
            return createSuccessProcessResult();
        } catch (Exception e) {
            lendApplyBo.updateLendResultReason("创建订单未知异常置失败");
            LELog.warn(log, e, () -> LogPayLoad.of(ErrorRspCode.STAGE_ORDER_TRY_ERROR.getMsg(), input.getBizSerial()));
            BlockScenePayload blockScenePayload = MonitorAdaptorUtils.createBlockScenePayload(ErrorRspCode.STAGE_ORDER_TRY_ERROR, e.getMessage());
            BizFlowResponseUtils.assembleSceneForBlock(context, blockScenePayload);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.STAGE_ORDER_LOCK_SUCCESS, Boolean.FALSE);
            return createSuccessProcessResult();
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.STAGE_ORDER_LOCK_SUCCESS, Boolean.TRUE);
        return createSuccessProcessResult();
    }

    /**
     * 客户账订单Try及校验
     *
     * @param input       input
     * @param lendApplyBo lendApplyBo
     * @return 是否创建成功
     */
    protected abstract boolean stageOrderTryForStageOrder(LendApplyCommitInput input, LendApplyBo lendApplyBo);
}
