package cn.caijiajia.repayengine.service.repay.repaytrialformer.impl;

import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**仅调用 feecalculator 试算的流程封装类*/
@Slf4j
@Service
@Deprecated
public class FeecalculatorRepayTrialTemplate extends RepayTrialTemplate {

    @Override
    public RepayTrialResp doRepayTrial(RepayTrialContext repayTrialContext) {
        RepayTrialBo repayTrialBo = repayTrialContext.getBo();
        RepaymentTrialReq repaymentTrialReq= buildRepaymentTrialReq(repayTrialBo);
        RepaymentTrialResp repaymentTrialResp = repayAllocateTrial(repayTrialBo,repaymentTrialReq);
        return buildRepayTrialResp(repayTrialBo, repaymentTrialResp);
    }
}
