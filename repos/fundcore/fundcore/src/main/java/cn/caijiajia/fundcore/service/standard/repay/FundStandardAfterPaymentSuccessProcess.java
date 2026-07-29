package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.common.factory.FundStandardRepaySuccessPersonalizedServiceFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Payment扣款成功后流程
 *
 * @author liuchenglong
 * @date 2023/12/13/15:58
 */
@Slf4j
@Service
public class FundStandardAfterPaymentSuccessProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundStandardRepaySuccessPersonalizedServiceFactory personalizedServiceFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        return personalizedServiceFactory
                .getIncomeNotifyPersonalizedService(repayTransBo.getBank())
                .doAfterPaymentSuccess(repayTransBo);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
