package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;

/**
 * Created by huangshimin on 2020-08-17.
 */
@Slf4j
@Service
@SupportBank(BankEnum.XIANBANK)
public class XianBankRepayPrepareService extends AbstractRepayPrepareService {


    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;


    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {


        String orderNo = repayTransBo.getOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        // 最小期次的还款计划
        StagePlan minPlan = stagePlanService.getStagePlan(orderNo, Collections.min(repayTransBo.getStageNoList()));

        if (minPlan.getStageNo() != 1 && verifyRepayDateWhenNoIsNot1(minPlan, orderNo) && !StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus())) {
            return createPausedProcessResult("上期未结清");
        }

        if (repayTransBo.getSettle() != null && repayTransBo.getSettle()
                && DateUtils.compareDate(new Date(), minPlan.getRepayDate()) < 0) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
            stagePlans = stagePlans.stream().filter(plan -> {
                if (StagePlanStatusEnum.LENDING.name().equals(plan.getFundStatus()) && DateUtils.compareDate(new Date(), plan.getRepayDate()) <= 0)
                    return true;
                return false;
            }).collect(Collectors.toList());
            StagePlan plan = stagePlans.get(0);
            // 西安不支持还款日结清
            if (stagePlans.stream().anyMatch(p -> DateUtils.compareDate(p.getRepayDate(), new Date()) == 0)) {
                return createPausedProcessResult("当前是还款日暂停结清的业务流");
            }

            if (plan.getStageNo() != 1 && verifyRepayDateWhenNoIsNot1(plan, orderNo)) {
                return createPausedProcessResult("存在结清前，未清分的期次");
            }

            List<Integer> integerList = Lists.transform(stagePlans, StagePlan::getStageNo);

            context.addFact(DecisionInputConstant.FACT_CHECK_SETTLE_TRAIL, "SETTLE_ADVANCE");
            repayTransBo.setStageNoList(integerList);
            return createSuccessProcessResult();
        }

        if (DateUtils.compareDate(new Date(), minPlan.getRepayDate()) >= 0 && repayTransBo.getStageNoList().size() == 1) {
            // 正常还款或者宽限期还款
            return createSuccessProcessResult();
        }


        return createPausedProcessResult("暂停还款");
    }

    private boolean verifyRepayDateWhenNoIsNot1(StagePlan minPlan, String orderNo) {
        StagePlan beforePlan = stagePlanService.getStagePlan(orderNo, minPlan.getStageNo() - 1);
        if (StagePlanStatusEnum.LENDING.name().equals(beforePlan.getFundStatus())) {
            return true;
        }
        return false;
    }
}
