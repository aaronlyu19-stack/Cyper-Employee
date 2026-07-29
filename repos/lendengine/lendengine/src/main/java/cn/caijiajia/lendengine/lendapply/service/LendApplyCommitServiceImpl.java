package cn.caijiajia.lendengine.lendapply.service;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.bo.LendAuditExtend;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.consumer.LoanAuditMsg;
import cn.caijiajia.lendengine.lendapply.ILendApplyCommitService;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyResumeInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyTerminateInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyCommitOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyResumeOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyTerminateOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.BizFlowConcurrencyIdempotentLock;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitor;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.LeLogMonitorEntranceKey;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.dto.EntranceExceptionTraceDto;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.service.EntranceExceptionTraceService;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.BfLendApplyFlowSelector;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.BizFlowIdentifierUtils;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.BxCallbackResultMsgResp;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.DockingNotifyResultMsgResp;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.LendAuditResultMsgResp;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.util.CutLineModeEnumUtil;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.riskbizcore.common.constant.ExecuteModeEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder.assembleOutputStatusCommon;
import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder.parseBlockSceneOutput;

/**
 * @author liMingLiang
 */
@Slf4j
@Service
public class LendApplyCommitServiceImpl implements ILendApplyCommitService {

    @Autowired
    private ILendBizCacheOperation lendBizCacheOperation;

    @Autowired
    private BizFlowConcurrencyIdempotentLock bizFlowConcurrencyIdempotentLock;

    @Autowired
    private LendPropertyValidator lendPropertyValidator;

    @Autowired
    private ILendBizFlowClient lendBizFlowClient;

    @Autowired
    private LendApplyProxyRepository lendApplyProxyRepository;

    @Autowired
    private FacadeLendApplyRepository facadeLendApplyRepository;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Override
    public LendApplyCommitOutput commit(LendApplyCommitInput input) {
        EntranceExceptionTraceDto exceptionTraceDto = EntranceExceptionTraceDto.of(LeLogMonitorEntranceKey.LEND_APPLY_COMMIT_ENTRANCE_EXCEPTION);
        return EntranceExceptionTraceService.trace(exceptionTraceDto,
                () -> bizFlowConcurrencyIdempotentLock.supplier(input.getBizSerial(),
                        () -> lendBizCacheOperation.clearAll(
                                () -> doCommit(input, exceptionTraceDto))));
    }


    private LendApplyCommitOutput doCommit(LendApplyCommitInput input, EntranceExceptionTraceDto exceptionTraceDto) {
        LendApplyCommitContext context = LendApplyEntranceBuilder.buildLendApplyCommitContext(input);
        context.getLendApplyBo().setParentBizSerial(input.getBizSerial());

        lendPropertyValidator.validate(context);
        BizFlowKeyEnum bizFlowKey = BfLendApplyFlowSelector.selectBizFlowEntranceKey(input.getBfLendApplyFlowEntranceEnum());
        exceptionTraceDto.setBizFlowKey(bizFlowKey);
        exceptionTraceDto.setBizFlowBizSerial(input.getBizSerial());
        BizflowResp<LendApplyCommitContext> bizFlowResp;
        if (BfLendApplyFlowEntranceEnum.LIGHT_ASSET.equals(input.getBfLendApplyFlowEntranceEnum())) {
            bizFlowResp = flowTraceProxyUtil.getBean(this.getClass()).doCommitLight(input, context, bizFlowKey);
        } else if (BfLendApplyFlowEntranceEnum.HEAVY_ASSET.equals(input.getBfLendApplyFlowEntranceEnum())) {
            bizFlowResp = flowTraceProxyUtil.getBean(this.getClass()).doCommitHeavy(input, context, bizFlowKey);
        } else {
            bizFlowResp = runCommit(input, context, bizFlowKey);
        }
        context = bizFlowResp.getRequestParam();
        LendApplyBo.LoanAudit loanAudit = context.getLendApplyBo().fetchLoanAudit();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = context.getLendApplyBo().fetchLendRecordDataBo();
        parseBlockSceneOutput(context.getBlockSceneOutput(), exceptionTraceDto);
        if (bizFlowResp.getResult() == BizFlowStatus.ERROR) {
            LELog.warn(log, null, () -> LogPayLoad.of(String.format(ErrorRspCode.BIZ_FLOW_EXECUTE_EXCEPTION.getMsg(), bizFlowResp.getMessage()), bizFlowResp));
            exceptionTraceDto.setEntranceKey(LeLogMonitorEntranceKey.LEND_APPLY_COMMIT_BIZ_FLOW_ERROR);
            throw ExceptionUtils.newClientException(ErrorRspCode.BIZ_FLOW_EXECUTE_EXCEPTION, bizFlowResp.getMessage());
        }

        LendApply lendApply = facadeLendApplyRepository.getLendApply(input.getBizSerial(), true);
        LendApplyCommitOutput output = new LendApplyCommitOutput();
        if (lendApply != null) {
            LendRecord lendRecord = lendApplyProxyRepository.fetchLendRecordByLendApply(lendApply).orElse(null);
            assembleOutputStatusCommon(output, lendApply, lendRecord);
            assembleOutputAmount(output, lendApply, context.getLendApplyBo());
            output.setStageOrderNo(lendApply.getOrderNo());
        }
        output.setLoanAuditStatusEnum(loanAudit.fetchAuditStatusBeforeDockingLend());
        output.setLendResultType(loanAudit.getLendResultType());
        output.setLendCardId(lendRecordDataBo.getLendCardId());
        if (lendApply != null) {
            output.setAnnualFeeRate(lendApply.getCustomerIrr());
            output.setActualAnnualFeeRate(lendApply.getLendFeeRate());
        }
        return output;
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_FUND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public BizflowResp<LendApplyCommitContext> doCommitHeavy(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitInput input, LendApplyCommitContext context, BizFlowKeyEnum bizFlowKey) {
        return runCommit(input, context, bizFlowKey);
    }


    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_FUND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public BizflowResp<LendApplyCommitContext> doCommitLight(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitInput input, LendApplyCommitContext context, BizFlowKeyEnum bizFlowKey) {
        return runCommit(input, context, bizFlowKey);
    }

    public BizflowResp<LendApplyCommitContext> runCommit(LendApplyCommitInput input, LendApplyCommitContext context, BizFlowKeyEnum bizFlowKey) {
        return lendBizFlowClient.simpleRun(bizFlowKey, input.getUid(), input.getBizSerial(), context);
    }

    private void assembleOutputAmount(LendApplyCommitOutput output, LendApply lendApply, LendApplyBo lendApplyBo) {
        output.setApplyLendAmount(lendApply.getLendAmount());
        output.setRealLendAmount(lendApply.getLendAmount());

        output.setApplyLendAmount(TradeUtils.nvl(lendApplyBo.fetchAmount().getApplyPrincipal(), output.getApplyLendAmount()));
        output.setRealLendAmount(TradeUtils.nvl(lendApplyBo.fetchAmount().getLendAmount(), output.getRealLendAmount()));
    }

    @Override
    public void receiveLoanAuditResultProceed(LoanAuditMsg loanAuditMsg) {
        EntranceExceptionTraceDto traceDto = EntranceExceptionTraceDto.of(LeLogMonitorEntranceKey.RECEIVE_MSG_AUDIT_RESULT_EXCEPTION);
        // 空跑消息直接返回
        if (ExecuteModeEnum.isDryrun(loanAuditMsg.getExecuteMode())) {
            return;
        }
        EntranceExceptionTraceService.trace(traceDto, () -> {
            LendAuditExtend lendAuditExtend = JSON.parseObject(loanAuditMsg.getExtInfo(), LendAuditExtend.class);
            // 非空跑并且是断直连模式，为数禾审核结果，否则为原审核结果
            LendBizCacheEnum lendAuditResultCacheEnum = CutLineModeEnumUtil.isCutLineMode(loanAuditMsg.getBusinessMode())
                    ? LendBizCacheEnum.LEND_AUDIT_INNER_RESULT : LendBizCacheEnum.LEND_AUDIT_RESULT;
            LendAuditResultMsgResp lendAuditResultMsgResp = LendAuditResultMsgResp.builder()
                    .loanAuditStatus(loanAuditMsg.getResult())
                    .bizSerial(lendAuditExtend.getLeFlowBizSerial())
                    .extendResult(loanAuditMsg.getExtendResult())
                    .resolved(Boolean.FALSE)
                    .cutLineCreditParam(loanAuditMsg.getCutLineCreditParam())
                    .build();
            bizFlowConcurrencyIdempotentLock.run(lendAuditResultMsgResp.getBizSerial(), () -> lendBizCacheOperation.clearAll(() -> {
                lendBizCacheOperation.save(lendAuditExtend.getLeFlowBizSerial(), lendAuditResultCacheEnum, lendAuditResultMsgResp.getBizSerial(), lendAuditResultMsgResp);
                resumeRunBizFlowForCallback(loanAuditMsg, lendAuditExtend.getLeFlowIdentifier(), lendAuditResultMsgResp.getBizSerial(), traceDto, false);
            }));
        });
    }

    @Override
    public void receiveDockingNotifyResultProceed(String lendRecordBizSerial, JSONObject receivedMessage, Map<String, Object> extInfo) {
        EntranceExceptionTraceDto traceDto = EntranceExceptionTraceDto.of(LeLogMonitorEntranceKey.RECEIVE_MSG_DOCKING_RESULT_EXCEPTION);
        EntranceExceptionTraceService.trace(traceDto, () -> {
            String leFlowIdentifier = MapUtils.getString(extInfo, BizFlowIdentifierUtils.fetchFieldKeyBizFlowIdentifier());
            String leFlowBizSerial = MapUtils.getString(extInfo, BizFlowIdentifierUtils.fetchFieldKeyFlowSerial());
            DockingNotifyResultMsgResp lendAuditResultMsgResp = DockingNotifyResultMsgResp.builder()
                    .bizSerial(leFlowBizSerial)
                    .lendRecordBizSerial(lendRecordBizSerial)
                    .receivedMsg(receivedMessage)
                    .resolved(Boolean.FALSE)
                    .build();

            bizFlowConcurrencyIdempotentLock.run(leFlowBizSerial, () -> lendBizCacheOperation.clearAll(() -> {
                lendBizCacheOperation.save(leFlowBizSerial, LendBizCacheEnum.DOCKING_NOTIFY_RESULT, lendRecordBizSerial, lendAuditResultMsgResp);
                resumeRunBizFlowForCallback(receivedMessage, leFlowIdentifier, leFlowBizSerial, traceDto, true);
            }));
        });
    }

    @Override
    public void receiveBxCallback(String lendRecordBizSerial, String status, Map<String, Object> extInfo) {
        EntranceExceptionTraceDto traceDto = EntranceExceptionTraceDto.of(LeLogMonitorEntranceKey.RECEIVE_MSG_BX_CALLBACK_EXCEPTION);
        EntranceExceptionTraceService.trace(traceDto, () -> {
            String leFlowIdentifier = MapUtils.getString(extInfo, BizFlowIdentifierUtils.fetchFieldKeyBizFlowIdentifier());
            String leFlowBizSerial = MapUtils.getString(extInfo, BizFlowIdentifierUtils.fetchFieldKeyFlowSerial());
            BxCallbackResultMsgResp bxCallbackResultMsgResp = BxCallbackResultMsgResp.builder()
                    .bizSerial(leFlowBizSerial)
                    .lendRecordBizSerial(lendRecordBizSerial)
                    .status(status)
                    .resolved(Boolean.FALSE)
                    .build();

            bizFlowConcurrencyIdempotentLock.run(leFlowBizSerial, () -> lendBizCacheOperation.clearAll(() -> {
                lendBizCacheOperation.save(leFlowBizSerial, LendBizCacheEnum.BX_CALLBACK_RESULT, lendRecordBizSerial, bxCallbackResultMsgResp);
                resolveBxCallback(bxCallbackResultMsgResp, leFlowIdentifier, leFlowBizSerial, traceDto);
            }));
        });
    }

    private void resolveBxCallback(BxCallbackResultMsgResp bxCallbackResult, String leFlowIdentifier, String leFlowBizSerial, EntranceExceptionTraceDto traceDto) {
        BizflowResp<?> bizFlowResp = resumeRunBizFlowForCallback(bxCallbackResult, leFlowIdentifier, leFlowBizSerial, traceDto, true);
        if (bizFlowResp.getRequestParam() instanceof LendApplyCommitContext) {
            LendApplyCommitContext context = (LendApplyCommitContext) bizFlowResp.getRequestParam();
            if (context.getLendApplyBo() != null) {
                if (BooleanUtils.isTrue(context.getLendApplyBo().fetchFlashPay().getCallbackResolved())) {
                    return;
                }
            }
        }
        LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.FLASH_PAY_BX_CALLBACK_RESOLVED_FAILED.getMsg(), bizFlowResp));
        throw ExceptionUtils.newClientException(ErrorRspCode.FLASH_PAY_BX_CALLBACK_RESOLVED_FAILED);
    }

    private BizflowResp<?> resumeRunBizFlowForCallback(Object msg, String leFlowIdentifier, String leFlowBizSerial, EntranceExceptionTraceDto traceDto, boolean factsSave) {
        BfLendApplyFlowEntranceEnum bfLendApplyFlowEntrance = BizFlowIdentifierUtils.safetySelectBfLendApplyFlowEntrance(leFlowIdentifier);
        BizFlowKeyEnum bizFlowKey = BfLendApplyFlowSelector.selectBizFlowEntranceKey(bfLendApplyFlowEntrance);

        traceDto.setBizFlowKey(bizFlowKey);
        traceDto.setBizFlowBizSerial(leFlowBizSerial);

        Map<String, Object> facts = new HashMap<>();
        if (msg != null && factsSave) {
            facts.put(BizFlowFactEnum.CALL_BACK_MSG.getKey(), JSON.toJSONString(msg));
        }
        BizflowResp<?> bizFlowResp = lendBizFlowClient.resumeRun(bizFlowKey, leFlowBizSerial, facts);
        if (bizFlowResp.getResult() == BizFlowStatus.ERROR) {
            LELog.warn(log, null, () -> LogPayLoad.of(String.format(ErrorRspCode.BIZ_FLOW_EXECUTE_EXCEPTION.getMsg(), bizFlowResp.getMessage()), msg));
            EntranceExceptionTraceDto dto = JSON.parseObject(JSON.toJSONString(traceDto), EntranceExceptionTraceDto.class);
            dto.setEntranceKey(LeLogMonitorEntranceKey.RECEIVE_MSG_BIZ_FLOW_ERROR);
            dto.setErrorCode(bizFlowResp.getCode());
            dto.setErrorMsg(bizFlowResp.getMessage());
            LeLogMonitor.entranceException(dto);
        }
        return bizFlowResp;
    }

    @Override
    public BizflowResp<?> resumeRunHeavyBizFlow(String leFlowBizSerial) {
        return bizFlowConcurrencyIdempotentLock.supplier(leFlowBizSerial, () ->
                lendBizCacheOperation.clearAll(() -> {
                    EntranceExceptionTraceDto traceDto = EntranceExceptionTraceDto.of(LeLogMonitorEntranceKey.RECEIVE_MSG_BX_CALLBACK_EXCEPTION);
                    traceDto.setBizFlowKey(BizFlowKeyEnum.LEND_APPLY_HEAVY_ASSET_COMMIT);
                    traceDto.setBizFlowBizSerial(leFlowBizSerial);
                    BizflowResp<?> bizFlowResp = lendBizFlowClient.resumeRun(BizFlowKeyEnum.LEND_APPLY_HEAVY_ASSET_COMMIT, leFlowBizSerial, null);
                    if (bizFlowResp.getResult() == BizFlowStatus.ERROR) {
                        LELog.warn(log, null, () -> LogPayLoad.of(String.format(ErrorRspCode.BIZ_FLOW_EXECUTE_EXCEPTION.getMsg(), bizFlowResp.getMessage()), leFlowBizSerial));
                        EntranceExceptionTraceDto dto = JSON.parseObject(JSON.toJSONString(traceDto), EntranceExceptionTraceDto.class);
                        dto.setEntranceKey(LeLogMonitorEntranceKey.RECEIVE_MSG_BIZ_FLOW_ERROR);
                        dto.setErrorCode(bizFlowResp.getCode());
                        dto.setErrorMsg(bizFlowResp.getMessage());
                        LeLogMonitor.entranceException(dto);
                    }
                    return bizFlowResp;
                }));
    }

    @Override
    public LendApplyResumeOutput resume(LendApplyResumeInput input) {
        return bizFlowConcurrencyIdempotentLock.supplier(input.getBizSerial(), () ->
                lendBizCacheOperation.clearAll(() -> {

                    LendApply lendApply = facadeLendApplyRepository.getLendApplyByStageOrderNo(input.getStageOrderNo(), true);
                    LendRecord lendRecord = lendApplyProxyRepository.safetyFetchLendRecordByLendApply(input.getBizSerial(), lendApply);
                    LendApplyCommitContext context;

                    BizflowResp<LendApplyCommitContext> bizFlowResp = lendBizFlowClient.resumeRun(BizFlowKeyEnum.LEND_APPLY_ASSET_ACCESS_RESUME, input.getBizSerial(), null);
                    context = bizFlowResp.getRequestParam();
                    parseBlockSceneOutput(context.getBlockSceneOutput(), new EntranceExceptionTraceDto());
                    LendApplyResumeOutput output = new LendApplyResumeOutput();
                    assembleOutputStatusCommon(output, lendApply, lendRecord);
                    output.setStageOrderNo(lendApply.getOrderNo());
                    return output;
                }));
    }

    @Override
    public LendApplyTerminateOutput terminate(LendApplyTerminateInput input) {
        return bizFlowConcurrencyIdempotentLock.supplier(input.getBizSerial(), () ->
                lendBizCacheOperation.clearAll(() -> {
                    LendApply lendApply;
                    LendRecord lendRecord;
                    LendApplyCommitContext context = null;
                    BizflowResp<LendApplyCommitContext> bizFlowResp = lendBizFlowClient.simpleRun(BizFlowKeyEnum.LEND_APPLY_ASSET_ACCESS_TERMINATE, input.getUid(), input.getBizSerial(), context);
                    context = bizFlowResp.getRequestParam();
                    parseBlockSceneOutput(context.getBlockSceneOutput(), new EntranceExceptionTraceDto());

                    lendApply = facadeLendApplyRepository.getLendApplyByStageOrderNo(input.getStageOrderNo(), true);
                    lendRecord = lendApplyProxyRepository.safetyFetchLendRecordByLendApply(input.getBizSerial(), lendApply);
                    LendApplyTerminateOutput output = new LendApplyTerminateOutput();
                    assembleOutputStatusCommon(output, lendApply, lendRecord);
                    output.setStageOrderNo(lendApply.getOrderNo());
                    return output;
                }));
    }
}
