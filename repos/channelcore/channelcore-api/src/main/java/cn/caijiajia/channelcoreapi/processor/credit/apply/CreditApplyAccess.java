package cn.caijiajia.channelcoreapi.processor.credit.apply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.processor.credit.BaseCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 进件撞库
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplyAccess extends BaseCreditApplyProcess {

    @Autowired
    private CreditApplyService creditApplyService;

    /**
     * 1.执行撞库流程
     *
     * @param processContext     业务上下文
     * @param creditApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        creditApplyService.doCreditAccess(creditApplyContext.getCreditApplyBO(), creditApplyContext);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "进件撞库";
    }
}
