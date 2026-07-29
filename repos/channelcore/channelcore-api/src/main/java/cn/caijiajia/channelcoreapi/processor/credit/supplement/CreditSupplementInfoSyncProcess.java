package cn.caijiajia.channelcoreapi.processor.credit.supplement;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 授信补件信息同步
 *
 * @author liuchenglong
 * @date 2025-04-29 14:05
 */
@Slf4j
@Service
public class CreditSupplementInfoSyncProcess extends BaseCreditSupplementProcess {
    @Autowired
    private CreditApplyService creditApplyService;

    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 进件业务对象检查
        super.loadCheck(creditApplyContext);
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        creditApplyService.supplementInformationSync(creditApplyBO, creditApplyContext.getCreditConfig());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "授信补件信息同步";
    }
}
