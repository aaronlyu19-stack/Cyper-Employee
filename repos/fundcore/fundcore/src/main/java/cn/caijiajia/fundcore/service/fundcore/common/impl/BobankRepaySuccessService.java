package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Created by huangshimin on 2019-08-06.
 */
@Service
public class BobankRepaySuccessService extends RepayLogService {


    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        RepayResult repayResult = repayTransBo.getRepayResult();
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, planNos);

        // 待还所有本金
        List<Integer> allPrincipal = Lists.transform(stagePlans, StagePlan::getPrincipal);
        Integer sumPrincipal = allPrincipal.stream()
                .reduce(Integer::sum)
                .get();

        stagePlans.forEach(plan -> {
            StagePlan updatePlan = new StagePlan();
            if (plan.getStageNo().equals(Collections.min(planNos))) {
                updatePlan.setId(plan.getId());
                BigDecimal totalAmt = repayTransBo.getRepayTrialResp().getTotalAmt();
                BigDecimal subtract = totalAmt.subtract(new BigDecimal(sumPrincipal.toString()));
                updatePlan.setActualAmount(plan.getPrincipal() + subtract.intValue());
            } else {
                updatePlan.setId(plan.getId());
                updatePlan.setActualAmount(plan.getPrincipal());
            }
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(repayTime);
            stagePlanService.updateStagePlanSelective(updatePlan);
        });
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

        if (repayResult != null && repayResult.getStatus() == StatusEnum.SUCCESS) {
            TransLog updateLog = new TransLog();
            Optional.ofNullable(repayTransBo.getRepayTrialResp().getTrialAmount()).ifPresent(amt -> updateLog.setAmount(amt.intValue()));
            updateLog.setResult("SUCCESS");
            transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
        }
    }

    @Override
    public String getBank() {
        return BankEnum.BOBANK.toString();
    }


}
