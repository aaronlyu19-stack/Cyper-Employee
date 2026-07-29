package cn.caijiajia.channelcoreapi.processor.credit.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 授信提交异步处理中
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplyProcessing extends BaseAsyncCreditApplyProcess {

    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private CreditQueryService creditQueryService;

    /**
     * 1.lbs资信采集
     * 2.更新进件状态-进件提交处理中
     *
     * @param processContext     业务上下文
     * @param creditApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 进件业务对象检查
        super.loadCheck(creditApplyContext);
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        // 更新进件记录-进件提交处理中
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.PROCESSING);
        creditApplyBO.setMsg(CreditApplyStatus.PROCESSING.getMessage());
        creditApplyService.updateApplyRecord(creditApplyBO);
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult idempotent(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        super.loadCheck(creditApplyContext);
        final CreditApplyRecord creditApplyRecord = creditQueryService.findApplyRecord(creditApplyContext.getChannel(), creditApplyContext.getApplySerial());
        if (creditApplyRecord != null && creditApplyRecord.getCreditStatus().getOrder() >= CreditApplyStatus.PROCESSING.getOrder()) {
            return createSuccessProcessResult();
        }
        return null;
    }

    @Override
    public String getName() {
        return "授信提交异步处理中";
    }
}
