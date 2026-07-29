package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created by zhanghao on 2019/6/13.
 */
@Slf4j
@Component
public class RepayMarginCheckV2Process extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        try {
            List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(repayTransBo.getStageNoList(), repayTransBo.getOrderNo());
            //如果分期已经代偿则结束还款
            boolean isMargin = stagePlans.stream().anyMatch(stagePlan -> stagePlan.getIsMargin() != null && stagePlan.getIsMargin());
            if (isMargin) {
                processContext.addFact(DecisionInputConstant.PLAN_MARGIN_CHECK, StatusEnum.SUCCESS);
                RepayResult repayResult = RepayResult.builder().status(StatusEnum.SUCCESS).retMsg("众邦已经代偿").build();
                repayTransBo.setRepayResult(repayResult);
            } else {
                processContext.addFact(DecisionInputConstant.PLAN_MARGIN_CHECK, StatusEnum.FAIL);
            }
        } catch (Exception e) {
            processContext.addFact(DecisionInputConstant.PLAN_MARGIN_CHECK, StatusEnum.FAIL);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
