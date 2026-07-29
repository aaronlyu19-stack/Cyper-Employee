package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@SupportBank(value = BankEnum.MIBANK)
public class MibankRepayLogService extends RepayLogService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {


        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());

        //更新trans_log
        TransLog transLog = new TransLog();
        transLog.setResult(TransResultStatus.SUCCESS.toString());
        transLog.setMerchDate(repayTime);
        transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());

        //更新还款计划
        Integer amout = result.getRepayAmount().intValue();
        for (int i = 0; i < planNos.size(); i++) {
            StagePlan stagePlan = stagePlanService.getStagePlan(orderNo, planNos.get(i));
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setId(stagePlan.getId());
            updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setHbRepaidTime(repayTime);
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repayTime);
            if (i == planNos.size() - 1) {
                updateStagePlan.setActualAmount(amout);
            } else {
                updateStagePlan.setActualAmount(stagePlan.getPrincipal());
            }
            amout = amout - stagePlan.getPrincipal();
            stagePlanService.updateStagePlanSelective(updateStagePlan);
        }

        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setHbStatus(StageOrderStatus.PAY_OFF.toString());
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    @Override
    public String getBank() {
        return BankEnum.MIBANK.toString();
    }
}
