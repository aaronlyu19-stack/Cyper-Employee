package cn.caijiajia.fundcore.service.pipeline.v2.repay.trial;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Created by zhanghao on 2019/7/2.
 */
@Slf4j
@Component
public class RepayTrialAmountCheckProcess extends AutoNameProcess<RepayTransBo> {
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        Integer trialAmount = MoneyUtil.yuan2Fen(repayTransBo.getRepayTrialResp().getTrialAmount());
        if (trialAmount.compareTo(repayTransBo.getRepayReq().getRepayTotal()) != 0) {
            log.warn("还款信息={},还款试算与代扣金额不一致; 还款金额={}, 试算金额={}", JSONObject.toJSONString(repayTransBo.getRepayReq()), repayTransBo.getRepayReq().getRepayTotal(), trialAmount);
            processContext.addFact(DecisionInputConstant.FACT_TRIAL_AMOUNT_CHECK, StatusEnum.FAIL);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
            repayTransBo.setRepayResult(RepayResult.builder().status(StatusEnum.FAIL).retMsg("还款试算与代扣金额不一致，试算金额=" + trialAmount).build());
            return createSuccessProcessResult();
        }
        processContext.addFact(DecisionInputConstant.FACT_TRIAL_AMOUNT_CHECK, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
