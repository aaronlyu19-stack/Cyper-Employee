package cn.caijiajia.channelcore.components.bizflow.lend.submit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.bizflow.BizFlowProcessService;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyResp;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.service.lend.LendConverter;
import cn.caijiajia.channelcore.components.service.lend.LendIntegrationService;
import cn.caijiajia.channelcore.components.service.notify.NotifyIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.channelfront.FunctionCodeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：放款结果处理
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class QueryLendApplyResultProcess extends BaseProcess<LendContext> {

    @Autowired
    private LendIntegrationService lendIntegrationService;

    @Autowired
    private BizFlowProcessService bizFlowProcessService;

    @Autowired
    private NotifyIntegrationService notifyIntegrationService;


    @Autowired
    private LendConverter lendConverter;
    @Override
    public String getName() {
        return "处理放款结果";
    }

    /**
     * 处理放款结果
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<LendContext> processContext, LendContext context) {
        LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
        lendApplyInfoBo.setChannel(Constants.HB_ROUTENAME);
        // 获取放款结果
        LendApplyResp lendApplyResp = lendIntegrationService.getApplyResultStatus(lendApplyInfoBo);
        // 保存状态
        bizFlowProcessService.handleApplyResp(lendApplyResp, lendApplyInfoBo);
        // 通知借款结果
        notifyIntegrationService.notifyChannelMessage(lendApplyInfoBo, context.getConfigBo(), FunctionCodeEnum.LEND_RESULT.getCode(), (LendApplyInfoBo k) -> lendConverter.convertNotify(k));
        // 流程流传
        return bizFlowProcessService.getProcessResult(lendApplyInfoBo);
    }


    @Override
    protected boolean retryOnException(ProcessContext<LendContext> processContext, LendContext bizData, CjjServerException exception) {
        return true;
    }

}
