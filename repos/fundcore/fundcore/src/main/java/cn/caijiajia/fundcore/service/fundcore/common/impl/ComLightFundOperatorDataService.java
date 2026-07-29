package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.OrderPayOffProducer;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.inter.IRepayLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 *
 * 轻资产通用更新stagePlan和stageOrder的service
 *
 * Created by huangshimin on 2020-07-01.
 */
@Service
@SupportBank(value = BankEnum.TCQZC,supportBanks = {BankEnum.BILIBAO, BankEnum.PPDAIFUND,BankEnum.WLSKFUND,BankEnum.HBXJBANK, BankEnum.JDGOLDBAR})
public class ComLightFundOperatorDataService implements IRepayLogService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private OrderPayOffProducer orderPayOffProducer;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        String orderNo = repayTransBo.getRepayReq().getOrderNo();
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getRepayReq().getStagePlans());
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));Integer totalAmount = repayTransBo.getRepayReq().getRepayTotal();
        Integer totalPricipal = stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum();
        for (int i = 0; i < stagePlans.size(); i++) {
            StagePlan updatePlan = new StagePlan();
            StagePlan stagePlan = stagePlans.get(i);
            updatePlan.setId(stagePlan.getId());
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(repayTime);
            updatePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setHbRepaidTime(repayTime);
            Integer actualAmount;
            if (repayTransBo.getResultMap().containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString())) {
                actualAmount = i == 0 ? totalAmount - totalPricipal + stagePlan.getPrincipal() : stagePlan.getPrincipal();
                // 单期的逾期还款，更新fee和actualAmount
            } else if (repayTransBo.getResultMap().containsKey(RepayCheckEnum.OVERDUE.toString()) && planNos.size() == 1) {
                Integer fee = totalAmount - stagePlan.getTotalAmount();
                fee = fee > 0 ? fee : 0;
                actualAmount = fee + stagePlan.getTotalAmount();
                updatePlan.setFee(fee);
            } else {
                actualAmount = Optional.ofNullable(stagePlan.getFee()).map(fee -> fee + stagePlan.getTotalAmount()).orElseGet(() -> stagePlan.getTotalAmount());
            }
            updatePlan.setActualAmount(actualAmount);
            stagePlanService.updateByPrimaryKeySelective(updatePlan);
        }
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);

            sendOrderPayOffMessage(orderNo);
        }
    }

    /**
     * 发送轻资产订单结清消息
     * @param orderNo
     */
    private void sendOrderPayOffMessage(String orderNo) {
        orderPayOffProducer.sendOrderPayOffMessage(orderNo);
    }

    @Override
    public String getBank() {
        return BankEnum.TCQZC.toString();
    }
}
