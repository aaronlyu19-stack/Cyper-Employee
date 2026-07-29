package cn.caijiajia.channelcore.components.bizflow.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.service.credit.CreditConverter;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.components.service.notify.NotifyIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.BizFact;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.channelfront.FunctionCodeEnum;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.components.domain.credit.SyncAuditResultBO;
import cn.caijiajia.channelcore.utils.FactsUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.gson.reflect.TypeToken;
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
public class QueryApplyResultProcess06 extends BaseProcess<CreditContext> {

    @Autowired
    private CreditDbService creditDbService;
    @Autowired
    private NotifyIntegrationService notifyIntegrationService;


    @Autowired
    private CreditConverter creditConverter;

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
        CreditApplyInfoBo creditApplyInfoBo = context.getCreditApplyInfoBo();
        creditApplyInfoBo.setChannel(Constants.HB_ROUTENAME);
        // 获取授信申请结果
        SubmitStatusEnum applyResultStatus = creditDbService.getApplyResultStatus(creditApplyInfoBo.getChannel(), creditApplyInfoBo.getApplyNo());
        creditApplyInfoBo.setCreditStatus(applyResultStatus);
        //老流程更新文件同步状态
        creditDbService.updateApplyLogFileStatus(creditApplyInfoBo);
        if (applyResultStatus == SubmitStatusEnum.AUDITING) {
            // 先通知小贷
            notifyIntegrationService.notifyChannelMessage(creditApplyInfoBo, context.getConfigBo(), FunctionCodeEnum.APPLY_AUDITING.getCode(), (CreditApplyInfoBo k) -> creditConverter.convertNotify(k));
            return createCallbackProcessResult(ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getMsg());
        }
        return createSuccessProcessResult();
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditContext> processContext, CreditContext bizData, CjjServerException exception) {
        return true;
    }
}
