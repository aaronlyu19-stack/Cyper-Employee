package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.OFFLINE;

/**
 * Created by huangshimin on 2019-08-06.
 */
@Service
@Slf4j
public class HtbankRepaySuccessService extends RepayLogService {


    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FundStandardRepaySuccessServiceImpl fundStandardRepaySuccessService;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        if (TransType.REPAY.name().equals(repayTransBo.getTransType())) {
            fundStandardRepaySuccessService.updateStagePlanFundStatus(result, repayTransBo);
            return;
        }
        String orderNo = Optional.ofNullable(repayTransBo.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        log.info("华通还款成功处理{}", orderNo);
        List<Integer> stageNoList = repayTransBo.getStageNoList();
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNoList);
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        Map<String, String> exts = repayTransBo.getRepayResult().getRepayExts();
        if (!exts.isEmpty()) {
            Integer totalAmount = new BigDecimal(exts.getOrDefault("rpyAmount", "0")).multiply(new BigDecimal(100)).intValue();
            Integer intAmt = new BigDecimal(exts.getOrDefault("intAmt", "0")).multiply(new BigDecimal(100)).intValue();
            log.info("{}华通还款成功总金额{},总利息{}", orderNo, totalAmount, intAmt);
            for (int i = 0; i < stagePlans.size(); i++) {
                totalAmount = totalAmount - (stagePlans.get(i)).getPrincipal();
                log.info("{}减去第{}期本金剩余金额{}", orderNo, stagePlans.get(i).getStageNo(), totalAmount);
                if (totalAmount >= 0) {
                    if (totalAmount < stagePlans.get(stagePlans.size() - 1).getPrincipal()) {
                        log.info("{}第{}期金额是", orderNo, stagePlans.get(i).getStageNo(), totalAmount + stagePlans.get(i).getPrincipal());
                        stagePlans.get(i).setActualAmount(totalAmount + stagePlans.get(i).getPrincipal());
                        stagePlans.get(i).setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                        stagePlans.get(i).setFundRepaidTime(repayTime);
                        stagePlanService.updateStagePlanSelective(stagePlans.get(i));
                        break;
                    } else {
                        log.info("{}第{}期金额是", orderNo, stagePlans.get(i).getPrincipal());
                        stagePlans.get(i).setActualAmount(stagePlans.get(i).getPrincipal());
                    }
                    stagePlans.get(i).setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    stagePlans.get(i).setFundRepaidTime(repayTime);
                    stagePlanService.updateStagePlanSelective(stagePlans.get(i));
                }
            }
        }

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
        JSONObject dataJson = repayTransBo.getDataJson();
        if (Boolean.TRUE.equals(dataJson.getBoolean("isIncomeNotify"))) {
            //华通线上还款走标准流程，线下入账插入[trans_log]
            return;
        }
        transLogService.insertSelective(buildTransLog(repayTransBo));
    }

    private TransLog buildTransLog(RepayTransBo repayTransBo) {
        TransLog transLog = new TransLog();
        //transLog.setCardNo();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(repayTransBo.getBizSerial());
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setStageOrderNo(repayTransBo.getOrderNo());
        transLog.setSerialNo(repayTransBo.getRepayApplyNo());
        transLog.setBeginStage(Collections.min(repayTransBo.getStageNoList()));
        transLog.setEndStage(Collections.max(repayTransBo.getStageNoList()));
        transLog.setResult(TransResultStatus.SUCCESS.name());
        transLog.setUid(repayTransBo.getUid());
        transLog.setAmount(repayTransBo.getAmount());
        transLog.setBank(repayTransBo.getBank());
        transLog.setDeductChannel(repayTransBo.getDeductChannel());
        transLog.setRespInfo(JSON.toJSONString(repayTransBo));
        transLog.setAssetId(repayTransBo.getAssetId());
        transLog.setSubTransType(OFFLINE.name());
        transLog.setCreatedAt(new Date());
        return transLog;
    }

    @Override
    public String getBank() {
        return BankEnum.HTBANK.toString();
    }


}
