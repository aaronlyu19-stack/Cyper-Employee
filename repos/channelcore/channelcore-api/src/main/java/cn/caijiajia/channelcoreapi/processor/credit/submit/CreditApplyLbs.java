package cn.caijiajia.channelcoreapi.processor.credit.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.LbsInfo;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 进件经纬度
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplyLbs extends BaseAsyncCreditApplyProcess {

    @Autowired
    private CreditCoreService creditCoreService;
    @Autowired
    private CreditApplyService creditApplyService;

    /**
     * 1.渠道未传位置信息调用资信根据用户地址获取LBS信息
     * 2.影像件上传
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
        return "进件经纬度";
    }
}
