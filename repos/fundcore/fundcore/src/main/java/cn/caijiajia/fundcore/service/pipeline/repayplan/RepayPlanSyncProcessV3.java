package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.RepayPlanStoreServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class RepayPlanSyncProcessV3 extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private RepayPlanStoreServiceFactory repayPlanStoreServiceFactory;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        IRepayPlanStoreService repayPlanStoreService = repayPlanStoreServiceFactory.getService(repayTransBo.getBank());

        List<StagePlan> stagePlanList = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), getStageNoList(repayTransBo.getRepayReq().getStagePlans()));
        if(CollectionUtils.isNotEmpty(stagePlanList)) {
            Date repayTime = DateUtils.stringToDate(DateUtils.getDate(new Date()));
            if(repayTransBo.getRepayResult() != null && repayTransBo.getRepayResult().getRepayTime() != null) {
                repayTime = repayTransBo.getRepayResult().getRepayTime();
            }
            for(StagePlan stagePlan : stagePlanList) {
                //实还日期晚于约定还款日
                if(repayTime.compareTo(stagePlan.getRepayDate()) > 0) {
                    repayTransBo.getResultMap().putIfAbsent(RepayCheckEnum.OVERDUE.toString(), 1);
                    break;
                }
            }
        }

        RepayPlanStoreResult result = repayPlanStoreService.syncRepaymentDetail(repayTransBo);
        if(result == null || result.getStatus() != StatusEnum.SUCCESS) {
            return createPausedProcessResult("推送还款结果至资方失败");
        }
        if(repayTransBo.getRepayResult() == null) {
            repayTransBo.setRepayResult(RepayResult.builder().orderNo(repayTransBo.getOrderNo()).repayTime(new Date()).retCode("0000").retMsg("请求成功").status(StatusEnum.SUCCESS).build());
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private List<Integer> getStageNoList(List<RepayReq.StagePlanBo> stagePlans) {
        List<Integer> stageNoList = new ArrayList<>();
        for(RepayReq.StagePlanBo stagePlanBo : stagePlans) {
            stageNoList.add(stagePlanBo.getStage());
        }
        return stageNoList;
    }

}
