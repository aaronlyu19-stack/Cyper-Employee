package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2019-08-06.
 */
@Service
public class AibankRepaySuccessService extends RepayLogService {


    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayConfigs configs;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {

        // 获取资方返回的分期还款金额明细
        List<RepayResult.RepayStagePlan> repayStagePlanList = result.getRepayStagePlanList();
        String orderNo = Optional.ofNullable(repayTransBo.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        Date repayTime = Optional.ofNullable(repayStagePlanList.get(repayStagePlanList.size() - 1).getRepaidTime()).orElseGet(Date::new);

        // 获取传给资方的所有还款期数
        List<Integer> stageNoList = repayTransBo.getStageNoList();

        // 将还款成功的历史分期过滤掉
        repayStagePlanList = repayStagePlanList.stream().filter(plan -> stageNoList.contains(plan.getStageNo())).collect(Collectors.toList());

        // 获取本次还款成功的所有分期的实际还款总金额
        int sum = repayStagePlanList.stream().mapToInt(plan -> plan.getRepaidTotalAmt().intValue()).sum();

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNoList);

        updateStagePlanWhenRepaySuccess(true, stagePlans, repayTime, sum);

        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = stageNoList.stream().max(Integer::compareTo).get();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (maxStageNo.equals(order.getTotalStage())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    @Override
    public String getBank() {
        String bank = BankEnum.AIBANK.toString();
        String repayBizKey = configs.getRepayBizkey().get(bank);
        return Objects.equals(repayBizKey, "fundcore_aibank_repay") ? bank : bank + "-" + "Deprecated";
    }

}
