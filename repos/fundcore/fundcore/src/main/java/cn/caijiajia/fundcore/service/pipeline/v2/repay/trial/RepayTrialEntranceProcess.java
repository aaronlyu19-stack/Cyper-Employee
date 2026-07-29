package cn.caijiajia.fundcore.service.pipeline.v2.repay.trial;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CHECK_SETTLE_TRAIL;

/**
 * Created by zhanghao on 2019/6/27.
 */
@Component
public class RepayTrialEntranceProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        if (repayTransBo.getResultMap().containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString())) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
            //保存借据号至传输对象
            repayTransBo.setLoanNo(stagePlans.get(0).getLoanReceiptNo());
            // 统计状态为放款成功的还款计划数量
            long count = stagePlans.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString())).count();
            //保存需要还款的本金
            int sum = stagePlans.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString())).mapToInt(StagePlan::getPrincipal).sum();
            repayTransBo.setPrincipal(sum);
            // 如果资方未还款的订单计划和要还的一样多，确定是提前结清，调资方的试算接口
            if (count == repayTransBo.getRepayReq().getStagePlans().size()) {
                processContext.addFact(FACT_CHECK_SETTLE_TRAIL, StatusEnum.SUCCESS);
            } else {
                processContext.addFact(FACT_CHECK_SETTLE_TRAIL, StatusEnum.FAIL);
                processContext.getRequestParam().setRepayTrialResp(RepayTrialResp.builder().status(StatusEnum.FAIL).retMsg("结清试算之前存在未同步的分期订单").build());
            }
        } else {
            processContext.addFact(FACT_CHECK_SETTLE_TRAIL, StatusEnum.FAIL);
            processContext.getRequestParam().setRepayTrialResp(RepayTrialResp.builder().status(StatusEnum.SUCCESS).retMsg("非提前结清不需要试算").build());
        }
        processContext.addFact(FACT_CHECK_SETTLE_TRAIL, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
