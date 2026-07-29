package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by zhanghao on 2019/7/30.
 */
@Service
public class XwyhRepayLogService extends RepayLogService {
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        String orderNo = repayTransBo.getRepayReq().getOrderNo();
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, planNos);
        if (repayTransBo.getResultMap().containsKey(RepayChannelEnum.PAYMENT.toString())) {
            if (repayTransBo.getResultMap().containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString())) {
                List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(orderNo);
                List<StagePlan> collect = stagePlanList.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())).collect(Collectors.toList());
                stagePlanService.updateStagePlanByRepay(collect, repayTransBo);
                updateTransLogByPayment(repayTransBo, collect.get(0).getStageNo());
            } else {
                stagePlanService.updateStagePlanByRepay(stagePlans, repayTransBo);
                updateTransLogByPayment(repayTransBo, repayTransBo.getRepayReq().getStagePlans().get(0).getStage());
            }
        } else {
            stagePlanService.updateStagePlanByRepay(stagePlans, repayTransBo);
        }
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(new Date());
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(new Date());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    public void updateTransLogByPayment(RepayTransBo repayTransBo, Integer stageNo) {
        TransLog updateLog = new TransLog();
        updateLog.setBeginStage(stageNo);
        updateLog.setAmount(MoneyUtil.yuan2Fen(repayTransBo.getRepayTrialResp().getTrialAmount()));
        updateLog.setSerialNo(repayTransBo.getRepayApplyNo());
        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getRepayReq().getBizSerial());
    }

    @Override
    public String getBank() {
        return BankEnum.XWYH.toString();
    }
}
