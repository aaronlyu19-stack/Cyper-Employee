package cn.caijiajia.channelcore.components.bizflow.credit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.domain.credit.SyncAuditResultBO;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.constants.channelfront.BizFact;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.FactsUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.tradengine.apply.common.resp.AccountSyncResp;
import com.alibaba.fastjson.JSON;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 功能描述：授信-授信结果同步
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class HandleDeductResultProcess07 extends BaseProcess<CreditContext> {

    @Autowired
    private TradeEngineProxy tradeEngineProxy;
    @Resource
    private ConfigIntegrationService configIntegrationService;

    @Autowired
    private CreditDbService creditDbService;
    @Override
    public String getName() {
        return "授信-获取授信结果";
    }

    /**
     * 处理授信审核处理中
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<CreditContext> processContext, CreditContext context) {
        try {
            CreditApplyInfoBo creditApplyInfoBo = context.getCreditApplyInfoBo();
            SyncAuditResultBO syncAuditResultBO = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.SYNC_RESULT_REQUEST.getCode(), new TypeToken<SyncAuditResultBO>() {
            });
            // 异步流程刷新配置
            if (context.getConfigBo() == null) {
                ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(context.getChannel());
                context.setConfigBo(channelConfigBo);
            }
            log.info("creditApply syncAuditResultBO[{}]", JSON.toJSONString(syncAuditResultBO));
            if (syncAuditResultBO == null) {
                creditApplyInfoBo.setCreditStatus(SubmitStatusEnum.AUDITING);
                creditDbService.updateApplyLogStatus(creditApplyInfoBo.getApplyNo(), creditApplyInfoBo.getChannel(), null, SubmitStatusEnum.AUDITING, SubmitStatusEnum.AUDITING.getDesc(), ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getCode());
                return createCallbackProcessResult(ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getMsg());
            }
            creditApplyInfoBo.setSyncAuditResultBO(syncAuditResultBO);
            // 同步结果到ac
            AccountSyncResp accountSyncResp = tradeEngineProxy.syncAuditResult(creditApplyInfoBo, context.getConfigBo());
            return creditDbService.handleSyncResult(creditApplyInfoBo, accountSyncResp);
        } catch (Exception e) {
            log.error("creditApply error serial[{}]， context[{}]",  context.getApplyNo(), JSON.toJSONString(context), e);
            creditDbService.updateApplyLogStatus(context.getApplyNo(), context.getChannel(), null, SubmitStatusEnum.AUDITING, SubmitStatusEnum.AUDITING.getDesc(), ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getCode());
            return createCallbackProcessResult(ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getMsg());
        }
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditContext> processContext, CreditContext bizData, CjjServerException exception) {
        return true;
    }

    @Override
    protected void handExceptionBizStatus(CreditContext context, Exception exception) {
        log.info("creditApply error", exception);
        CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.CREDIT_ERROR);
        bizData.setErrorMessage("授信结果同步异常");
        // 更新结果为失败
        creditDbService.updateApplyLogStatus(bizData.getApplyNo(), bizData.getChannel(), null, SubmitStatusEnum.SYNC_FAILURE, bizData.getErrorMessage(), ChannelBusinessErrorEnum.CREDIT_ERROR.getCode());
    }

    @Override
    protected void handCjjServerExceptionBizStatus(CreditContext context, CjjServerException exception) {
        log.info("授信结果同步 error", exception);
        CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        bizData.setErrorMessage(exception.getMessage());
        creditDbService.updateApplyLogStatus(bizData.getApplyNo(), bizData.getChannel(), null, SubmitStatusEnum.SYNC_FAILURE, exception.getMessage(), String.valueOf(exception.getCode()));

    }
}
