package cn.caijiajia.channelcoreapi.processor.credit.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 进件影像件异步处理
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplyImageAsync extends BaseAsyncCreditApplyProcess {

    @Autowired
    private CreditApplyService creditApplyService;

    /**
     * 1.影像件上传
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
        creditApplyService.doImageDataWithoutRealName(creditApplyBO, creditApplyContext.getCreditConfig());
        return createSuccessProcessResult();
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        return true;
    }

    @Override
    public String getName() {
        return "进件影像件异步处理";
    }
}
