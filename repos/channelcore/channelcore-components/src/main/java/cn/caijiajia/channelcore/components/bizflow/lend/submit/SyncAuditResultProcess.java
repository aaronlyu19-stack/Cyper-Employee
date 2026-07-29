package cn.caijiajia.channelcore.components.bizflow.lend.submit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyResp;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.lend.LendConverter;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：发起借款
 *
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class SyncAuditResultProcess extends BaseProcess<LendContext> {


    @Autowired
    private LendConverter lendConverter;

    @Autowired
    private TradeEngineProxy tradeEngineProxy;

    @Autowired
    private LendDbService lendDbService;

    @Override
    public String getName() {
        return "同步审核结果";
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
        // 审核结果处理
        return handleAuditResult(lendApplyInfoBo, processContext);

    }

    @Override
    protected boolean retryOnException(ProcessContext<LendContext> processContext, LendContext bizData, CjjServerException exception) {
        return true;
    }

    /**
     * 处理审核结果
     *
     * @param lendApplyInfoBo 进件申请业务对象
     * @param processContext  上下文对象
     * @return ProcessResult
     */
    public ProcessResult handleAuditResult(LendApplyInfoBo lendApplyInfoBo, ProcessContext<LendContext> processContext) {
        LendSubmitStatusEnum lendSubmitStatusEnum = lendApplyInfoBo.getSubmitStatus();
        // 同步结果到小贷
        LendApplyResp resp = tradeEngineProxy.syncAuditResult(lendApplyInfoBo);
        if (resp.getErrorEnum() == ChannelBusinessErrorEnum.SERVICE_ERROR) {
            throw Checker.newSeverException(ChannelBusinessErrorEnum.LEND_SUBMIT_RETRY);
        }
        LendSubmitStatusEnum newStatus = lendConverter.convertStatus(lendSubmitStatusEnum);
        lendApplyInfoBo.setSubmitStatus(newStatus);
        if (lendSubmitStatusEnum == LendSubmitStatusEnum.DENIED) {
            lendDbService.updateLendOrderInfoStatus(lendApplyInfoBo.getOrderNo(), lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel(), null, LendSubmitStatusEnum.LEND_FAILED, LendSubmitStatusEnum.LEND_FAILED.getDesc(), null);
            if (processContext != null) {
                processContext.addFact(Constants.IS_END, Indicator.Y.name());
            }
        } else if (lendSubmitStatusEnum == LendSubmitStatusEnum.ACCEPTED) {
            lendDbService.updateLendOrderInfoStatus(lendApplyInfoBo.getOrderNo(), lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel(), null, LendSubmitStatusEnum.LENDING, null, null);
        }
        return createSuccessProcessResult();
    }
}
