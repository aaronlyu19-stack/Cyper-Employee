package cn.caijiajia.channelcore.components.bizflow.credit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyResp;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：授信-授信申请
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class ApplySubmitProcess05 extends BaseProcess<CreditContext> {

    @Autowired
    private TradeEngineProxy tradeEngineProxy;

    @Autowired
    private CreditDbService creditDbService;
    @Override
    public String getName() {
        return "授信-绑卡";
    }

    /**
     * 处理授信审核处理中
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<CreditContext> processContext, CreditContext context) {
        CreditApplyInfoBo creditApplyInfoBo = context.getCreditApplyInfoBo();
        // 调用授信申请
        CreditApplyResp applyResp = tradeEngineProxy.apply(creditApplyInfoBo);
        // 处理申请结果
        return creditDbService.handleApplyResult(applyResp, creditApplyInfoBo);
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditContext> processContext, CreditContext bizData, CjjServerException exception) {
        return true;
    }

    @Override
    protected void handExceptionBizStatus(CreditContext context, Exception exception) {
        log.error("creditApply error", exception);
        CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.CREDIT_ERROR);
        bizData.setErrorMessage("授信申请异常");
        // 更新结果为失败
        creditDbService.updateApplyLogStatus(bizData.getApplyNo(), bizData.getChannel(), null, SubmitStatusEnum.SUBMIT_FAILURE, bizData.getErrorMessage(), ChannelBusinessErrorEnum.CREDIT_ERROR.getCode());
    }

    @Override
    protected void handCjjServerExceptionBizStatus(CreditContext context, CjjServerException exception) {
        log.info("creditApply error", exception);
        CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        bizData.setErrorMessage(exception.getMessage());
        creditDbService.updateApplyLogStatus(bizData.getApplyNo(), bizData.getChannel(), null, SubmitStatusEnum.SUBMIT_FAILURE, exception.getMessage(), String.valueOf(exception.getCode()));

    }
}
