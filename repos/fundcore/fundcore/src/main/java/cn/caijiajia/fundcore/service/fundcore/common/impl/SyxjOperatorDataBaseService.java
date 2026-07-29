package cn.caijiajia.fundcore.service.fundcore.common.impl;


import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.FundStrandIncomeNotifyPusher;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
public class SyxjOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private FundStrandIncomeNotifyPusher fundStrandIncomeNotifyPusher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doBeforeRepayCharge(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        transLogService.insertTransLog(buildTransLog(repayTransBo));
    }

    @Override
    public void doAfterRepayChargeSuccess(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        RepayResult result = repayTransBo.getRepayResult();
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        String bizSerial = repayTransBo.getRepayReq().getBizSerial();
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
        Optional.ofNullable(result.getRepaymentNo()).ifPresent(repayNo -> updateLog.setBatchNo(repayNo));
        updateLog.setRespInfo(JSONObject.toJSONString(result));
        log.info("SyxjOperatorDataBaseService-doAfterRepayChargeSuccess repayReq:{} updateLog:{},RepayResult:{}", JSONObject.toJSONString(repayTransBo.getRepayReq()), JSONObject.toJSONString(updateLog), JSONObject.toJSONString(result));
        transLogService.updateTransLogByBizSerial(updateLog, bizSerial);
        if (result.getRepaymentNo() != null) {
            String repayBizSerial = getBizSerial(repayTransBo.getRepayReq().getBizSerial());
            TransLog reapyTransLog = new TransLog();
            reapyTransLog.setBatchNo(result.getRepaymentNo());
            transLogService.updateTransLogByBizSerial(reapyTransLog, repayBizSerial);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doAfterIncomeNotify(IncomeNotify incomeNotify) {
        List<Integer> planNos = Lists.transform(incomeNotify.getNotifyPlans(), IncomeNotify.NotifyPlan::getStageNo);
        Date repayTime = Optional.ofNullable(incomeNotify.getRepaymentDate()).orElseGet(() -> new Date());
        boolean isPartRepay = isPartRepay(incomeNotify);
        // 更新还款状态
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                .andStageNoIn(planNos)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan updateStagePlan = new StagePlan();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
//        if (!isPartRepay) {
//        updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setHbRepaidTime(repayTime);
        //判断是否是当期提前还款
        if (planNos.size() == 1 || (planNos.size() > 1 && !order.getTotalStage().equals(Collections.max(planNos)))) {
            for (Integer planNo : planNos) {
                StagePlan stagePlan = stagePlanService.getStagePlan(incomeNotify.getStageOrderNo(), planNo);
                //排除最后一期结清
                if (!order.getTotalStage().equals(planNos.get(0)) && DateUtils.compareDate(stagePlan.getRepayDate(), incomeNotify.getRepaymentDate()) > 0) {
                    //盛银当前提前还款hold账只有本息结清才打标等job处理
                    List<Integer> principleFeePayoff = filterPriIntPayOffPlan(incomeNotify);
                    if (CollectionUtils.isNotEmpty(principleFeePayoff)) {
                        updateStagePlan.setHbPreStatus(RepayCheckEnum.REPAY_ADVANCE.name());//提前还款，打标后续job推送
                    }
                }
            }
        }
        if (!isPartRepay) {
            updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
        }
        stagePlanService.updateStagePlanSelective(updateStagePlan, example);
//        }

        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(order.getTotalStage()) && !isPartRepay) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(incomeNotify.getRepaymentDate());
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

        fundStrandIncomeNotifyPusher.recordIncomeLog(incomeNotify);
    }

    private boolean isPartRepay(IncomeNotify incomeNotify) {
        if (incomeNotify.getNotifyPlans().size() == 1) {
            IncomeNotify.NotifyPlan notifyPlan = incomeNotify.getNotifyPlans().get(0);
            if (StagePlanStatusEnum.LENDING.toString().equals(notifyPlan.getStatus())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 过滤本息结清的分期
     *
     * @param incomeNotify
     * @return
     */
    private List<Integer> filterPriIntPayOffPlan(IncomeNotify incomeNotify) {
        return incomeNotify.getNotifyPlans().stream().filter(notifyPlan ->
                        notifyPlan.getLeftPrinciple() == 0 && notifyPlan.getLeftFee() == 0
                                && (notifyPlan.getPrinciple() > 0 || notifyPlan.getFee() > 0
                                || notifyPlan.getFeeFree() > 0))
                .map(IncomeNotify.NotifyPlan::getStageNo).collect(toList());
    }

    private TransLog buildTransLog(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        List<Integer> planNos = new ArrayList<>();
        for (RepayReq.StagePlanBo stagePlanBo : repayReq.getStagePlans()) {
            planNos.add(stagePlanBo.getStage());
        }
        Integer endPlanNo = Collections.max(planNos);
        Integer beginPlanNo = Collections.min(planNos);
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());
        JSONObject dataJson = repayTransBo.getDataJson();
        //下线提前结清若之前包含提前还款的数据，需合并一起推送结清
        if (dataJson != null && dataJson.containsKey("repayBizType")) {
            if (dataJson.getString("repayBizType").equals(TransType.INCOME.name())) {
                if (planNos.size() > 1 && order.getTotalStage().equals(endPlanNo)) {
                    StagePlanExample planExample = new StagePlanExample();
                    planExample.createCriteria().andStageOrderNoEqualTo(repayReq.getOrderNo())
                            .andStageNoLessThan(beginPlanNo)
                            .andHbPreStatusEqualTo(RepayCheckEnum.REPAY_ADVANCE.name())
                            .andRepayDateGreaterThan(new Date())
                            .andFundEqualTo(order.getFund());
                    List<StagePlan> stagePlans = stagePlanService.getStagePlanByExample(planExample);
                    if (CollectionUtils.isNotEmpty(stagePlans) && stagePlans.size() > 0) {
                        log.info("doBeforeRepayCharge_buildTransLog:stagePlans:{},planNos:{}", JSONObject.toJSONString(stagePlans), JSONObject.toJSONString(planNos));
                        for (StagePlan sp : stagePlans) {
                            planNos.add(sp.getStageNo());
                        }
                        clearHbPreStatus(order, stagePlans);
                    }
                }
            }
        }
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(repayReq.getBizSerial());
        transLog.setUid(repayReq.getUid());
        transLog.setBeginStage(Collections.min(planNos));
        transLog.setEndStage(Collections.max(planNos));
        transLog.setStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        transLog.setAmount(getTotalAmt(repayTransBo));
        transLog.setTransType(TransType.INCOME.name());//类型：入账
        if (!repayTransBo.isOnline()) {
            transLog.setSubTransType(repayReq.getBank() + "_" + TranType.OFFLINE_REPAY.toString());
            transLog.setDeductChannel(RepayChannelEnum.PAYMENT.name());
        } else {
            transLog.setSubTransType(repayReq.getBank() + "_" + TranType.REPAY.toString());
            transLog.setDeductChannel(repayReq.getBank());
        }
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayReq.getBank());
        transLog.setCardNo(repayReq.getCardNo());
        return transLog;
    }

    private void clearHbPreStatus(StageOrder order, List<StagePlan> stagePlans) {
        List<Integer> planNos = Lists.transform(stagePlans, StagePlan::getStageNo);
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo())
                .andStageNoIn(planNos)
                .andFundEqualTo(order.getFund());
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setHbPreStatus("");//清除提前结清标致
        stagePlanService.updateStagePlanSelective(updateStagePlan, example);
    }

    private Integer getTotalAmt(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        Integer totalAmt = 0;
        Integer trialAmt = 0;
        if (repayTrialResp != null) {
            if (repayTrialResp.getTrialAmount() != null) {
                trialAmt = repayTrialResp.getTrialAmount().intValue();
            }
        }

        if (trialAmt > 0) {
            totalAmt = trialAmt;
        } else {
            List<Integer> planNos = Lists.transform(repayReq.getStagePlans(), RepayReq.StagePlanBo::getStage);
            StagePlanExample planExample = new StagePlanExample();
            planExample.createCriteria().andStageOrderNoEqualTo(repayReq.getOrderNo())
                    .andStageNoIn(planNos)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByExample(planExample);
            for (StagePlan stagePlan : stagePlans) {
                totalAmt = totalAmt + stagePlan.getPrincipal() + stagePlan.getInterest();
            }
        }
        return totalAmt;
    }


    private Integer getRealRepayAmount(IncomeNotify incomeNotify) {
        Integer repayTotal = 0;
        for (IncomeNotify.NotifyPlan notifyPlan : incomeNotify.getNotifyPlans()) {
            repayTotal += notifyPlan.getRealRepayAmount();
        }
        return repayTotal;
    }


    private String getBizSerial(String bizSerial) {
        if (bizSerial.contains(TransType.INCOME.name())) {
            return bizSerial.replaceFirst(TransType.INCOME.name(), "");
        }
        return bizSerial;
    }

    @Override
    public String getBank() {
        return BankEnum.SYXJ.name();
    }
}
