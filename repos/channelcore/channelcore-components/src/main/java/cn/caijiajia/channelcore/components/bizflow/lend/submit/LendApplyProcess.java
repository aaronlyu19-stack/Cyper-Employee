package cn.caijiajia.channelcore.components.bizflow.lend.submit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.bizflow.BizFlowProcessService;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyResp;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：发起借款
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class LendApplyProcess extends BaseProcess<LendContext> {

    @Autowired
    private TradeEngineProxy tradeEngineProxy;

    @Autowired
    private LendDbService lendDbService;

    @Autowired
    private BizFlowProcessService bizFlowProcessService;
    @Override
    public String getName() {
        return "发起借款";
    }

    /**
     * 处理授信审核处理中
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<LendContext> processContext, LendContext context) {
        LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
        // 调用借款申请
        LendApplyResp applyResp = tradeEngineProxy.lendApply(lendApplyInfoBo, context.getConfigBo());
        // 状态处理
        bizFlowProcessService.handleApplyResp(applyResp, lendApplyInfoBo);
        return bizFlowProcessService.getProcessResult(lendApplyInfoBo);
    }




    @Override
    protected void handCjjServerExceptionBizStatus(LendContext context, CjjServerException exception) {
        log.info("发起借款异常", exception);
        LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
        lendApplyInfoBo.setErrorMessage(exception.getMessage());
        lendApplyInfoBo.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        // 更新结果为失败
        lendDbService.updateLendOrderInfoStatus(lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel(), null, null, exception.getMessage(), String.valueOf(exception.getCode()));
    }

    @Override
    protected void handExceptionBizStatus(LendContext context, Exception exception) {
        LendApplyInfoBo bizData = context.getLendApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL);
        bizData.setErrorMessage("发起借款异常");
        lendDbService.updateLendOrderInfoStatus(bizData.getLendSerial(), bizData.getChannel(), null, null,  bizData.getErrorMessage(), ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode());
    }

    @Override
    protected boolean retryOnException(ProcessContext<LendContext> processContext, LendContext bizData, CjjServerException exception) {
        return true;
    }

}
