package cn.caijiajia.fundcore.service.fundcore.common.impl.zafr;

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
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
public class ZafrRepayLogService extends RepayLogService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Date repayTime = new Date();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);

        // 更新还款状态
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setHbRepaidTime(repayTime);
        updateStagePlan.setFundRepaidTime(repayTime);
        stagePlanService.updatePlanByOrderNoAndStageNoList(updateStagePlan, orderNo, planNos);
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(order.getTotalStage())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundRepayTime(repayTime);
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
        Integer repayAmt = getRepayAmount(result);
        if (repayAmt > 0) {
            updateLog.setAmount(repayAmt);
        }
        updateLog.setRespInfo(JSONObject.toJSONString(result));
        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
    }

    private Integer getRepayAmount(RepayResult repayResult) {
        Integer repayAmount = 0;
        List<RepayResult.RepayStagePlan> repayStagePlanList = repayResult.getRepayStagePlanList();
        if (CollectionUtils.isNotEmpty(repayStagePlanList)) {
            List<Integer> amountList = repayStagePlanList.stream().map(RepayResult.RepayStagePlan::getStageRepayAmount).collect(toList());
            if (CollectionUtils.isNotEmpty(amountList) && amountList.size() > 0) {
                repayAmount = amountList.stream().mapToInt((s) -> s).sum();
            }
        }
        return repayAmount;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateTransLogByDeduct(RepayResult result, StageOrder stageOrder, String bizSerial, String instrumentNo) {
        List<Integer> planNos = Lists.transform(result.getRepayStagePlanList(), RepayResult.RepayStagePlan::getStageNo);
        Integer maxPlanNo = Collections.max(planNos);
        TransLog transLog = new TransLog();
        transLog.setParentSerial(bizSerial);
        transLog.setMessage("repayEngine 通知成功！");
        transLogService.updateTransLogByBizSerial(transLog, instrumentNo);
        // 更新还款状态
        Date repayTime = result.getRepayTime() != null ? result.getRepayTime() : new Date();
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setHbRepaidTime(repayTime);
        updateStagePlan.setFundRepaidTime(repayTime);
        stagePlanService.updatePlanByOrderNoAndStageNoList(updateStagePlan, stageOrder.getStageOrderNo(), planNos);
        if (stageOrder.getTotalStage().equals(maxPlanNo)) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(stageOrder.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    @Override
    public String getBank() {
        return BankEnum.ZAFR.toString();
    }
}
