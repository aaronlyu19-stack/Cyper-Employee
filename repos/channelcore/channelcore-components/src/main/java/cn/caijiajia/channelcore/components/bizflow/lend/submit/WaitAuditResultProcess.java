package cn.caijiajia.channelcore.components.bizflow.lend.submit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.domain.lend.LendSyncAuditResultBO;
import cn.caijiajia.channelcore.components.service.lend.LendConverter;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.notify.NotifyIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.BizFact;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.channelfront.FunctionCodeEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.constants.enums.ScenePeriod;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.FactsUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 功能描述：发起借款
 *
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class WaitAuditResultProcess extends BaseProcess<LendContext> {


    @Autowired
    private NotifyIntegrationService notifyIntegrationService;

    @Autowired
    private LendConverter lendConverter;

    @Autowired
    private LendDbService lendDbService;

    @Override
    public String getName() {
        return "发起借款";
    }

    /**
     * 处理授信审核处理中
     *
     * @param processContext 流程上下文
     * @param context        提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<LendContext> processContext, LendContext context) {
        LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
        lendApplyInfoBo.setChannel(Constants.HB_ROUTENAME);
        // 获取申请结果
        LendSubmitStatusEnum lendSubmitStatusEnum = lendDbService.getApplyResultStatus(lendApplyInfoBo);
        return handleAuditStatus(lendSubmitStatusEnum, lendApplyInfoBo, processContext);
    }

    @Override
    protected boolean retryOnException(ProcessContext<LendContext> processContext, LendContext bizData, CjjServerException exception) {
        return true;
    }

    /**
     * 处理审核状态
     *
     * @param lendSubmitStatusEnum 借款申请状态
     * @param lendApplyInfoBo      借款申请业务对象
     * @param processContext       上下文对象
     * @return ProcessResult
     */
    public ProcessResult handleAuditStatus(LendSubmitStatusEnum lendSubmitStatusEnum, LendApplyInfoBo lendApplyInfoBo, ProcessContext<LendContext> processContext) {
        lendApplyInfoBo.setSubmitStatus(lendSubmitStatusEnum);
        LendContext lendContext = processContext.getRequestParam();
        // 审核结果处理
        if (lendSubmitStatusEnum == LendSubmitStatusEnum.AUDITING) {
            // 通知借款结果
            notifyIntegrationService.notifyChannelMessage(lendApplyInfoBo, lendContext.getConfigBo(), FunctionCodeEnum.LEND_RESULT.getCode(), (LendApplyInfoBo k) -> lendConverter.convertNotify(k));
            return createCallbackProcessResult(ChannelBusinessErrorEnum.LEND_SUBMIT_HANDLE.getMsg());
        }
        LendSyncAuditResultBO syncAuditResultBO = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.SYNC_RESULT_REQUEST.getCode(), new TypeToken<LendSyncAuditResultBO>() {
        });
        lendApplyInfoBo.setLendSyncAuditResultBO(syncAuditResultBO);
        if (syncAuditResultBO == null || Objects.isNull(syncAuditResultBO.getLendFeeRate())) {
            return createCallbackProcessResult(ChannelBusinessErrorEnum.LEND_SUBMIT_HANDLE.getMsg());
        }
        lendApplyInfoBo.setUserCardInfo(syncAuditResultBO.getUserCardInfo());
        lendApplyInfoBo.setContractSnapshots(syncAuditResultBO.getContractSnapshots());
        lendApplyInfoBo.setSceneCode(Constants.LOAN_STEP);
        lendApplyInfoBo.setScenePeriod(ScenePeriod.CREDIT_PRODUCT.name());
        return createSuccessProcessResult();
    }
}
