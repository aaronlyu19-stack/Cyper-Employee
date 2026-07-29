package cn.caijiajia.fundcore.service.pipeline.v2.repay.zybank;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ZybankRepayCheckProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        if (!bfFlowService.checkCurrentProcessExecuteTime(processContext.getBizSerial(), getName(), processContext.getFacts(), 1)) {
            return createPausedProcessResult("等待一会在执行");
        }

        StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getRepayReq().getOrderNo(), repayTransBo.getRepayReq().getStagePlans().get(0).getStage());
        if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())) {
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }

        //检查是否是提前结清，提前结清推一次
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
        boolean isEarlyRepay = checkEarlyRepay(stageOrder, stagePlan);
        List<Integer> stageNoList = getStageNoList(repayTransBo, stageOrder);
        if (isEarlyRepay) {
            if (stagePlan.getStageNo() != stagePlan.getTotalStage()) {
                log.info("中原银行还款，{}为提前结清", stagePlan.getStagePlanNo());
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            } else {
                if (!checkLessStageNoIsPayOff(repayTransBo, Collections.min(stageNoList))) {
                    return createPausedProcessResult("存在结清之前没有清分的期数，等待中");
                }
                repayTransBo.getDataJson().put("repayMode", "S");
            }
        } else if (repayTransBo.getIsMargin() != null && repayTransBo.getIsMargin()) {
            if (!checkPreStageNoIsPayOff(repayTransBo)) {
                return createPausedProcessResult("上一期未还，等待中");
            }
            repayTransBo.getDataJson().put("repayMode", "E");//逾期代偿
        } else {
            if (!checkPreStageNoIsPayOff(repayTransBo)) {
                return createPausedProcessResult("上一期未还，等待中");
            }
            if (stagePlan.getRepayDate().compareTo(DateUtils.getStartTimeOfDay(stagePlan.getHbRepaidTime())) > 0
                    && stagePlan.getRepayDate().compareTo(DateUtils.getStartTimeOfDay(DateTime.now().toDate())) > 0) {
                log.info("中原银行还款，{}未到应还款日暂停", stagePlan.getStagePlanNo());
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            repayTransBo.getDataJson().put("repayMode", "N");
        }
        repayTransBo.setAssetId(stageOrder.getAssetId());
        repayTransBo.setAmount(repayTransBo.getAmount());
        createRepayTransLog(repayTransBo, stageOrder, stageNoList);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    public boolean checkLessStageNoIsPayOff(RepayTransBo repayTransBo, int lessStageNo) {
        List<StagePlan> stagePlanLessStageNo = stagePlanService.getStagePlanLessStageNo(repayTransBo.getOrderNo(), lessStageNo);
        if (!CollectionUtils.isEmpty(stagePlanLessStageNo) && stagePlanLessStageNo.stream().anyMatch(plan -> !StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus()))) {
            return false;
        }
        return true;
    }

    public boolean checkPreStageNoIsPayOff(RepayTransBo repayTransBo) {
        int stageNo = repayTransBo.getRepayReq().getStagePlans().get(0).getStage();
        if (stageNo == 1) {
            return true;
        }
        stageNo = stageNo - 1;
        StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getOrderNo(), stageNo);
        if (stagePlan != null && !StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())) {
            return false;
        }
        return true;
    }

    public boolean checkEarlyRepay(StageOrder stageOrder, StagePlan stagePlan) {
        //结清内含宽限期及逾期的期数的需剔除掉，按照单期先推送，后续期数按照结清在推送
        return StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus())
                && StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())
                && stagePlan.getHbRepaidTime() != null
                && stageOrder.getSettleUpAt() != null
                && DateUtils.compareDateByMonth(stagePlan.getHbRepaidTime(), stageOrder.getSettleUpAt())
                && stagePlan.getRepayDate().compareTo(DateUtils.getStartTimeOfDay(stagePlan.getHbRepaidTime())) > 0;
    }

    public List<Integer> getStageNoList(RepayTransBo repayTransBo, StageOrder stageOrder) {
        List<Integer> integerList = null;
        if (repayTransBo.getStageNoList().get(0).equals(stageOrder.getTotalStage()) && stageOrder.getSettleUpAt() != null) {
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            integerList = stagePlanList.stream().filter(stagePlan -> {
                return stagePlan.getHbRepaidTime() != null
                        && DateUtils.compareDateByMonth(stagePlan.getHbRepaidTime(), stageOrder.getSettleUpAt())
                        && StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus())
                        && StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())
                        && stagePlan.getRepayDate().compareTo(DateUtils.getStartTimeOfDay(stagePlan.getHbRepaidTime())) > 0;
            }).map(StagePlan::getStageNo).sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        }
        return integerList;
    }

    private void createRepayTransLog(RepayTransBo repayTransBo, StageOrder stageOrder, List<Integer> integerList) {
        if (CollectionUtils.isEmpty(integerList)) {
            integerList = Lists.newArrayList(repayTransBo.getStageNoList().get(0));
        }
        TransLog oldLog = transLogService.selectTransLogByBizSerial(repayTransBo.getBizSerial());
        if (oldLog != null) {
            TransLog uploadLog = new TransLog();
            uploadLog.setResult(TransResultStatus.UNKNOWN.toString());
            transLogService.updateTransLogByBizSerial(uploadLog, repayTransBo.getBizSerial());
        } else {
            TransLog settleLog = new TransLog();
            settleLog.setTransSerial(UUID.randomUUID().toString());
            settleLog.setBizSerial(repayTransBo.getBizSerial());
            settleLog.setUid(stageOrder.getUid());
            settleLog.setStageOrderNo(stageOrder.getStageOrderNo());
            settleLog.setBeginStage(Collections.min(integerList));
            settleLog.setEndStage(Collections.max(integerList));
            settleLog.setTransType(TranType.REPAY.toString());
            settleLog.setSubTransType(repayTransBo.getBank() + "_" + TranType.REPAY.toString());
            settleLog.setResult(TransResultStatus.UNKNOWN.toString());
            settleLog.setBank(repayTransBo.getBank());
            settleLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
            log.info("中原银行transLog:{}", JSONObject.toJSONString(settleLog));
            transLogService.insertTransLog(settleLog);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
