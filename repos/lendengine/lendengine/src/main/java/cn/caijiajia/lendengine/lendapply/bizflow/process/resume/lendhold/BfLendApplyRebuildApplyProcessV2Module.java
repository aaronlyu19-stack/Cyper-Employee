package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold;

import cn.caijiajia.applycenter.common.constant.FundFlowSceneEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.LeLogMonitorEntranceKey;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.dto.EntranceExceptionTraceDto;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.service.EntranceExceptionTraceService;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.BfLendApplyFlowSelector;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * 场景： 重建借款申请流程  / 导轻子流程
 * 都会进入
 *
 * @Auther: handian
 * @Date: 2021/11/17 11:07 上午
 * @Description:
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_REBUILD_APPLY_V2_PROCESS)
public class BfLendApplyRebuildApplyProcessV2Module extends AbstractLendApplyCommitBizFlowService {

    @Resource(name = "bizflowThreadPoolExecutor")
    private Executor threadPoolTaskExecutorForBizFlow;

    @Autowired
    private ILendBizFlowClient lendBizFlowClient;

    @Autowired
    private LendPropertyValidator lendPropertyValidator;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private LendengineProducer lendengineProducer;


    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        Boolean reselectBankSuccess = BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS).orElse(null);
        if (BooleanUtils.isNotTrue(reselectBankSuccess)) {
            LELog.warn(log, null, () -> LogPayLoad.of("借款hold帐重建订单前，未找到可用的资方", context.getLendApplyBo()));
            return createSuccessProcessResult();
        }
        String bizSerialNew = Preconditions.checkNotNull(lendApplyBo.fetchBankRoute().getBankInfo().getBizSerial(), "bizSerialNew");
        EntranceExceptionTraceDto exceptionTraceDto = EntranceExceptionTraceDto.of(LeLogMonitorEntranceKey.REBUILD_APPLY_COMMIT_EXCEPTION);


        EntranceExceptionTraceService.trace(exceptionTraceDto, () -> {
            try {
                loanMapService.heavyToLightSuccess(input.getUid(), null != context.getLendApplyBo() ? context.getLendApplyBo().getParentBizSerial() : input.getBizSerial());
                BizflowResp<LendApplyCommitContext> bizFlowResp = CompletableFuture.supplyAsync(() -> doCommit(input, lendApplyBo, bizSerialNew, exceptionTraceDto), threadPoolTaskExecutorForBizFlow).get();
                Boolean persistenceSuccess = MapUtils.getBoolean(bizFlowResp.getFacts(), BizFlowFactEnum.ORDER_PERSISTENCE_SUCCESS.getKey());
                if (BooleanUtils.isTrue(persistenceSuccess)) {
                    lendengineProducer.sendReBuildOrderRouteBankMsg(lendApplyBo.fetchBankRoute().getBankInfo(), input.getUid(), input.getBizSerial());
                }
                //重建订单持久化是否成功
                BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.REBUILD_ORDER_PERSISTENCE_SUCCESS, BooleanUtils.isTrue(persistenceSuccess));
            } catch (Exception e) {
                LELog.warn(log, e, () -> LogPayLoad.of("重建订单异常", context.getLendApplyBo()));
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        return createSuccessProcessResult();
    }

    private BizflowResp<LendApplyCommitContext> doCommit(LendApplyCommitInput input, LendApplyBo lendApplyBo, String bizSerialNew, EntranceExceptionTraceDto exceptionTraceDto) {
        LendApplyCommitContext contextNew = buildContextNew(input, lendApplyBo, bizSerialNew);
        lendPropertyValidator.validate(contextNew);

        LendApplyCommitInput inputNew = contextNew.getInput();
        BizFlowKeyEnum bizFlowKey = BfLendApplyFlowSelector.selectBizFlowEntranceKey(inputNew.getBfLendApplyFlowEntranceEnum());
        exceptionTraceDto.setBizFlowKey(bizFlowKey);
        exceptionTraceDto.setBizFlowBizSerial(inputNew.getBizSerial());
        return lendBizFlowClient.simpleRun(bizFlowKey, inputNew.getUid(), inputNew.getBizSerial(), contextNew, buildFactsForRebuildOrder(contextNew, lendApplyBo));
    }

    private LendApplyCommitContext buildContextNew(LendApplyCommitInput input, LendApplyBo lendApplyBo, String bizSerialNew) {
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = lendApplyBo.fetchBankRoute().getBankInfo();
        LendApplyCommitInput inputNew = JSON.parseObject(JSON.toJSONString(input), LendApplyCommitInput.class);
        inputNew.setBizSerial(bizSerialNew);
        inputNew.setBank(bankInfo.getBank());
        inputNew.setAssetId(bankInfo.getAssetId());
        inputNew.setFundLendMode(bankInfo.getFundLendMode());
        //重导轻-重置轻资产信息
        if (BooleanUtils.isTrue(lendApplyBo.getHeavyToLightHeavy())) {
            inputNew.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.LIGHT_ASSET);
            inputNew.setProductCd(null);
            inputNew.setBizType(BizTypeCode.CASH);
            inputNew.setAnnualFeeRate(null);
            inputNew.setBizTypeTag(null);
        }
        LendApplyCommitContext contextNew = LendApplyEntranceBuilder.buildLendApplyCommitContext(inputNew);
        LendApplyBo lendApplyBoNew = contextNew.getLendApplyBo();
        lendApplyBoNew.setParentBizSerial(lendApplyBo.getParentBizSerial());
        lendApplyBoNew.fetchTime().setApplyTime(lendApplyBo.fetchTime().getApplyTime());
        lendApplyBoNew.setPollingHold(Boolean.TRUE);
        //重导轻，说明是新订单是重资产重建出的轻资产订单
        if (BooleanUtils.isTrue(lendApplyBo.getHeavyToLightHeavy())) {
            lendApplyBoNew.setHeavyToLightLight(Boolean.TRUE);
        }
        lendApplyBoNew.setRequestParam(lendApplyBo.getRequestParam());
        if (BizTypeTagCode.hasReduceLend(inputNew.getBizTypeTag())) {
            inputNew.setLendAmount(lendApplyBo.fetchAmount().getLendAmount());
            inputNew.setBizTypeTag(BizTypeTagCode.removeReduceAble(inputNew.getBizTypeTag()));
            lendApplyBoNew.fetchAmount().setLendAmount(lendApplyBo.fetchAmount().getLendAmount());
            lendApplyBoNew.fetchAmount().setApplyPrincipal(lendApplyBo.fetchAmount().getApplyPrincipal());
            lendApplyBoNew.getExtField().put("applyPrincipal", lendApplyBo.fetchAmount().getApplyPrincipal());
        }
        return contextNew;
    }

    private Map<String, Object> buildFactsForRebuildOrder(LendApplyCommitContext contextNew, LendApplyBo lendApplyBo) {
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFlowFactEnum.REBUILD_ORDER.getKey(), Boolean.TRUE);
        if (null != contextNew && null != contextNew.getLendApplyBo()) {
            if (BooleanUtils.isTrue(contextNew.getLendApplyBo().getHeavyToLightLight())) {
                facts.put(BizFlowFactEnum.IS_HEAVY_TO_LIGHT.getKey(), Boolean.TRUE);
            }
            // 处理原重资产lendApplyBo
            buildH2LFailReasonFacts(lendApplyBo, facts);
        }
        return facts;
    }

    /**
     * 根据贷款申请状态构建H2L失败原因事实数据。
     * 此方法用于根据贷款申请的审计结果，确定贷款流程是从重到轻的失败原因。
     * 如果贷款申请被拒绝，则认为是重到轻的拒绝；否则，认为是重到轻的申请失败。
     *
     * @param lendApplyBo 贷款申请业务对象，包含贷款申请的相关信息。
     * @param facts       事实数据映射，用于存储构建的事实数据。
     */
    private void buildH2LFailReasonFacts(LendApplyBo lendApplyBo, Map<String, Object> facts) {
        try {
            // 判断贷款申请是否被拒绝，以确定失败原因。
            if (BizFlowFieldGetter.loanAuditRejected(lendApplyBo)) {
                // 如果贷款申请被拒绝，设置失败原因为重到轻的拒绝。
                facts.put(BizFlowFactEnum.HEAVY_TO_LIGHT_F_REASON.getKey(), FundFlowSceneEnum.LOAN_LIGHT_HEAVY_REJECTED.name());
            } else {
                // 如果贷款申请未被拒绝，设置失败原因为重到轻的申请失败。
                facts.put(BizFlowFactEnum.HEAVY_TO_LIGHT_F_REASON.getKey(), FundFlowSceneEnum.LOAN_LIGHT_HEAVY_LENDFIALED.name());
            }

            // 此时要拉起全新的轻资产借款申请流程，如果是重转轻场景进来，用户选择的重资产的利率需要传到轻资产流程中，在轻资产流程中，如果轮询到其他的资方，需要做利率校验
            if (StringUtils.isNotEmpty(lendApplyBo.getHeavyActualAnnualFeeRate())) {
                facts.put(BizFlowFactEnum.HEAVY_TO_LIGHT_H_RATE.getKey(), lendApplyBo.getHeavyActualAnnualFeeRate());
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("buildH2LFailReasonFacts异常", lendApplyBo));
        }
    }

}


