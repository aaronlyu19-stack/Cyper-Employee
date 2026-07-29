package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
public class SyxjRepayLogService extends RepayLogService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundStandardRepaySuccessServiceImpl fundStandardRepaySuccessService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        if (Objects.equals(repayTransBo.getStandardRepay(), Boolean.TRUE)) {
            fundStandardRepaySuccessService.updateStagePlanFundStatus(result, repayTransBo);
            return;
        }
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Date repayTime = new Date();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);

        // 更新还款状态
        StagePlan updateStagePlan = new StagePlan();
//        updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setHbRepaidTime(repayTime);
        stagePlanService.updatePlanByOrderNoAndStageNoList(updateStagePlan, orderNo, planNos);
        //保存extraParam
        updateStagePlanExtraParam(repayTransBo, Collections.min(planNos));
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
        updateTransLog(result, repayTransBo);
    }

    public void updateTransLog(RepayResult result, RepayTransBo repayTransBo) {
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        TransLog updateLog = new TransLog();
        updateLog.setResult(result.getStatus().toString());
        updateLog.setSerialNo(repayTransBo.getRepayApplyNo());
        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> updateLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            updateLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        Optional.ofNullable(repayTransBo.getRepayReq().getCardNo()).ifPresent(cardNo -> updateLog.setCardNo(cardNo));
        result.setRepayTime(repayTime);
        updateLog.setMerchDate(repayTime);
        updateLog.setRespInfo(JSONObject.toJSONString(result));
        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
    }

    private void updateStagePlanExtraParam(RepayTransBo repayTransBo, int stageNo) {
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setExtraParam(JSON.toJSONString(repayTransBo.getRepayResult().getRepayExts()));
        stagePlanService.updatePlanByOrderNoAndStageNo(updateStagePlan, repayTransBo.getOrderNo(), stageNo);
    }

    @Override
    public String getBank() {
        return BankEnum.SYXJ.toString();
    }
}
