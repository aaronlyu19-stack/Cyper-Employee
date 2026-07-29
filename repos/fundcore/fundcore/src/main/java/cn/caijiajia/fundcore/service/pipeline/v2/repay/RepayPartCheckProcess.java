package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RepayPartCheckProcess extends AutoNameProcess<RepayTransBo> {

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        if(repayTransBo.getResultMap() != null && repayTransBo.getResultMap().containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString())) {
            return createSuccessProcessResult();
        }
        int totalAmt = repayTransBo.getRepayReq().getStagePlans().stream().mapToInt(RepayReq.StagePlanBo::getTotalAmount).sum();
        int repayTotal = repayTransBo.getRepayReq().getRepayTotal();
        if(totalAmt == repayTotal) {
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        }else{
            log.info("资方{}不支持部分还款:应还：{}，实还：{}", repayTransBo.getBank(), totalAmt, repayTotal);
            RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                    .retMsg("不支持部分还款:应还："+totalAmt+", 实还："+repayTotal)
                    .build();
            repayTransBo.setRepayResult(result);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
