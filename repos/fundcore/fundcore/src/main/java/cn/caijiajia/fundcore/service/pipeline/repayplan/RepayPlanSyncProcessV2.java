package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class RepayPlanSyncProcessV2 extends AutoNameProcess<LendTransBo> {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayPlanSyncProcess repayPlanSyncProcess;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        List<StagePlan> stagePlanByStageOrderNo = stagePlanService.getStagePlanByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
        if (CollectionUtils.isNotEmpty(stagePlanByStageOrderNo) &&
                stagePlanByStageOrderNo.size() == stagePlanByStageOrderNo.get(0).getTotalStage()) {
            return next();
        } else {
            return repayPlanSyncProcess.doProcess(processContext, lendTransBo);

        }
    }
}
