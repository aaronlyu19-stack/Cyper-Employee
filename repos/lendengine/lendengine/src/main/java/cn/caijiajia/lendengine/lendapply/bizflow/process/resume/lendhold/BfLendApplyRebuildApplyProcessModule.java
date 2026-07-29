package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.LeLogMonitorEntranceKey;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.dto.EntranceExceptionTraceDto;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.service.EntranceExceptionTraceService;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.BfLendApplyFlowSelector;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import javax.annotation.Resource;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_REBUILD_APPLY_PROCESS)
public class BfLendApplyRebuildApplyProcessModule extends AbstractLendApplyCommitBizFlowService {

    @Resource(name = "bizflowThreadPoolExecutor")
    private Executor threadPoolTaskExecutorForBizFlow;

    @Autowired
    private ILendBizFlowClient lendBizFlowClient;

    @Autowired
    private LendPropertyValidator lendPropertyValidator;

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
                CompletableFuture.supplyAsync(() -> doCommit(input, lendApplyBo, bizSerialNew, exceptionTraceDto), threadPoolTaskExecutorForBizFlow).get(60, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new CjjClientException(HttpStatus.UNPROCESSABLE_ENTITY.value(), e.getMessage(), e);
            } catch (Exception e) {
                throw new CjjClientException(HttpStatus.UNPROCESSABLE_ENTITY.value(), e.getMessage(), e);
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
        LELog.info(log, () -> LogPayLoad.of("借款重建订单异步任务发起", inputNew));
        return lendBizFlowClient.simpleRun(bizFlowKey, input.getUid(), inputNew.getBizSerial(), contextNew);
    }

    private LendApplyCommitContext buildContextNew(LendApplyCommitInput input, LendApplyBo lendApplyBo, String bizSerialNew) {
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = lendApplyBo.fetchBankRoute().getBankInfo();
        LendApplyCommitInput inputNew = JSON.parseObject(JSON.toJSONString(input), LendApplyCommitInput.class);
        inputNew.setBizSerial(bizSerialNew);
        inputNew.setBank(bankInfo.getBank());
        inputNew.setAssetId(bankInfo.getAssetId());

        LendApplyCommitContext contextNew = LendApplyEntranceBuilder.buildLendApplyCommitContext(inputNew);
        LendApplyBo lendApplyBoNew = contextNew.getLendApplyBo();
        lendApplyBoNew.setParentBizSerial(lendApplyBo.getParentBizSerial());
        lendApplyBoNew.fetchTime().setApplyTime(lendApplyBo.fetchTime().getApplyTime());
        lendApplyBoNew.setPollingHold(Boolean.TRUE);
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
}


