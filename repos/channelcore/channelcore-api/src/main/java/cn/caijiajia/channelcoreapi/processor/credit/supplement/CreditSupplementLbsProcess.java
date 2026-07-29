package cn.caijiajia.channelcoreapi.processor.credit.supplement;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.LbsInfo;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 授信补件经纬度
 *
 * @author liuchenglong
 * @date 2025-04-29 15:07
 */
@Slf4j
@Service
public class CreditSupplementLbsProcess extends BaseCreditSupplementProcess {
    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private CreditCoreService creditCoreService;

    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 进件业务对象检查
        super.loadCheck(creditApplyContext);
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        // 资信lbs采集
        final LbsCreditBO lbsCreditBO = creditCoreService.lbsCollect(creditApplyBO);
        if (lbsCreditBO != null) {
            final LbsInfo lbsInfo = creditApplyBO.getLbsInfo();
            lbsInfo.setMeridian(lbsCreditBO.getMeridian());
            lbsInfo.setParallel(lbsCreditBO.getParallel());
            // 更新进件记录-apply_info
            creditApplyService.updateApplyRecord(creditApplyBO);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "授信补件经纬度";
    }
}
