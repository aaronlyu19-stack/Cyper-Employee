package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Created by huangshimin on 2019-08-04.
 */
@Slf4j
@Component
public class RepayNotifyCheckV2Process extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        //提前结清是不准有之前还未还款成功的分期（方便对账）
        if (repayTransBo.getSettle()) {
            //获取之前已还款的分期计划
            List<StagePlan> stagePlanLessStageNo = stagePlanService.getStagePlanLessStageNo(repayTransBo.getOrderNo(), Collections.min(repayTransBo.getStageNoList()));
            if (!CollectionUtils.isEmpty(stagePlanLessStageNo) && stagePlanLessStageNo.stream().anyMatch(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus()))) {
                return createPausedProcessResult("存在结清之前没有清分的期数，先hold住");
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
