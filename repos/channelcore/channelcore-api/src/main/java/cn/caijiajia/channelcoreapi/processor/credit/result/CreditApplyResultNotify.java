package cn.caijiajia.channelcoreapi.processor.credit.result;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 授信进件结果回调
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Slf4j
@Service
public class CreditApplyResultNotify extends BaseAsyncCreditApplyProcess {

    @Autowired
    private CreditApplyService creditApplyService;

    /**
     * 1.查询授信结果
     * 2.通知外部渠道
     *
     * @param processContext     业务流上下文
     * @param creditApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 进件业务对象检查
        super.loadCheck(creditApplyContext);
        final CreditConfig creditConfig = creditApplyContext.getCreditConfig();
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        // 查询授信结果
        final boolean resultNotify = creditApplyService.creditResultNotify(creditApplyBO, creditConfig);
        if (!resultNotify) {
            creditApplyBO.setCreditNotifyStatus(ResponseEnum.CREDIT_APPLY_NOTIFY_ERROR.name());
            creditApplyBO.setCreditNotifyMsg(ResponseEnum.CREDIT_APPLY_NOTIFY_ERROR.getMsg());
            creditApplyService.updateApplyRecord(creditApplyBO);
            return createPausedProcessResult("进件推送失败");
        }
        // 更新推送成功
        creditApplyBO.setCreditNotifyStatus(ResponseEnum.SUCCESS.name());
        creditApplyBO.setCreditNotifyMsg(ResponseEnum.SUCCESS.getMsg());
        creditApplyService.updateApplyRecord(creditApplyBO);
        return createSuccessProcessResult();
    }

    @Override
    protected void handException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        // 更新推送失败
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        creditApplyBO.setCreditNotifyStatus(ResponseEnum.CREDIT_APPLY_NOTIFY_ERROR.name());
        creditApplyBO.setCreditNotifyMsg(StringUtils.defaultIfBlank(exception.getMessage(), ResponseEnum.CREDIT_APPLY_NOTIFY_ERROR.getMsg()));
        creditApplyService.updateApplyRecord(creditApplyBO);
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        return true;
    }

    @Override
    public String getName() {
        return "授信进件结果回调";
    }
}
