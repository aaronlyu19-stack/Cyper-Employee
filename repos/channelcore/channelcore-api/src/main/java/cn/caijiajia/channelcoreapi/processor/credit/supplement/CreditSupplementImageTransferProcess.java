package cn.caijiajia.channelcoreapi.processor.credit.supplement;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 授信补件影像件转移
 *
 * @author liuchenglong
 * @date 2025-04-30 10:29
 */
@Service
public class CreditSupplementImageTransferProcess extends BaseCreditSupplementProcess {

    @Autowired
    private CreditApplyService creditApplyService;

    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 进件业务对象检查
        super.loadCheck(creditApplyContext);
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        creditApplyService.transferAndSaveImageData(creditApplyBO, creditApplyContext.getCreditConfig());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "授信补件影像件转移";
    }
}
