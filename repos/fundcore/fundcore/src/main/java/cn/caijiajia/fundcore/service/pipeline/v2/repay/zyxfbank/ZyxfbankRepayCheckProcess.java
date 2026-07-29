package cn.caijiajia.fundcore.service.pipeline.v2.repay.zyxfbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.RepayCheckHandlerFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ZyxfbankRepayCheckProcess extends AutoNameProcess<RepayTransBo> {

    private static final String PART_REPAY_MODE = "01";

    @Autowired
    private IRepayCheckServiceV2 repayCheckService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayCheckHandlerFactory repayCheckHandlerFactory;
    @Autowired
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            JSONObject dataJson = new JSONObject();

            Map<String, Integer> checkResult = repayCheckHandlerFactory.handlerRepayCheck(repayTransBo);
            // 不在灰度内，走之前的流程
            if (checkResult == null) {
                checkResult = repayCheckService.check(repayTransBo.getBank(), repayTransBo.getRepayReq().getStagePlans());
            }
            repayTransBo.setResultMap(checkResult);
            log.info("ZyxfbankRepayCheckProcess:bizSerial:{}, checkResult:{}", repayTransBo.getBizSerial(), JSON.toJSONString(repayTransBo.getResultMap()));


            repayTransBo.getRepayReq().setOrderNo(repayTransBo.getRepayReq().getStagePlans().get(0).getStageOrderNo());
            //检查上一期是否已还
            checkPreStageNoIsPayOff(repayTransBo);
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
            //检查结清中是否包含部分还款
            checkSettleIncludePartRepay(repayTransBo, stageOrder);
            boolean isPartRepay = checkPartRepay(repayTransBo, stageOrder);
            if (isPartRepay) {
                processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.NO);
            } else {
                processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.YES);
            }

            String repayType = getRepayType(repayTransBo, stageOrder, isPartRepay);
            dataJson.put("repayAmount", repayTransBo.getRepayReq().getRepayTotal());
            dataJson.put("repayType", repayType);
            dataJson.put("loanNo", stageOrder.getLoanReceiptNo());
            repayTransBo.setDataJson(dataJson);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        } catch (Exception e) {
            log.warn("还款校验不通过", e);
            RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                    .retMsg("还款校验不通过:" + e.getMessage())
                    .build();
            repayTransBo.setRepayResult(result);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        }
        return createSuccessProcessResult();
    }

    private void checkSettleIncludePartRepay(RepayTransBo repayTransBo, StageOrder stageOrder) {
        List<Integer> stageNoList = repayTransBo.getStageNoList();
        Integer maxStageNo = Collections.max(repayTransBo.getStageNoList());
        if (stageNoList.size() > 1 && maxStageNo.equals(stageOrder.getTotalStage())) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(stageNoList, stageOrder.getStageOrderNo());
            for (StagePlan stagePlan : stagePlans) {
                Integer totalAmt = stagePlan.getPrincipal() + stagePlan.getInterest();
                Integer actualAmt = stagePlan.getActualAmount() == null ? 0 : stagePlan.getActualAmount();
                if (actualAmt > 0 && actualAmt < totalAmt) {
                    log.warn("不支持结清与部分一起还actualAmount:{},totalAmt:{}", stagePlan.getActualAmount(), totalAmt);
                    throw new cn.caijiajia.framework.exceptions.CjjClientException(ErrorResponse.REPAY_INFO_ERR_CODE, "不支持结清与部分一起还");
                }
            }
        }
    }

    private Integer getRepayAmount(RepayTransBo repayTransBo, RepayPlanStoreResult stagePlans) {
        Integer repayTotal = 0;
        for (RepayReq.StagePlanBo stagePlan : repayTransBo.getRepayReq().getStagePlans()) {
            for (RepayPlanStoreResult.RepayPlan repayPlan : stagePlans.getPlans()) {
                if (stagePlan.getStage().equals(repayPlan.getStageNo())) {
                    repayTotal += repayPlan.getTotalAmount();
                }
            }
        }
        return repayTotal;
    }

    private String getRepayType(RepayTransBo repayTransBo, StageOrder stageOrder, boolean isPartRepay) {
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Integer stageNo = Collections.max(planNos);
        if (stageNo.equals(stageOrder.getTotalStage()) && planNos.size() > 1) {
            return "04";
        } else if (isPartRepay) {
            return "01";
        }
        return "05";
    }

    private boolean checkPartRepay(RepayTransBo repayTransBo, StageOrder stageOrder) {
        if (repayTransBo.getRepayReq().getStagePlans().size() == 1) {
            RepayReq.StagePlanBo stagePlan = repayTransBo.getRepayReq().getStagePlans().get(0);
            RepayPlanStoreResult repayPlanStoreResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
            Integer totalAmt = getTotalAmt(repayPlanStoreResult, stagePlan.getStage());
            if (totalAmt > 0 && repayTransBo.getRepayReq().getRepayTotal() < totalAmt) {
                return true;
            }
        }
        return false;
    }

    private Integer getTotalAmt(RepayPlanStoreResult repayPlanStoreResult, Integer stageNo) {
        if (repayPlanStoreResult != null) {
            for (RepayPlanStoreResult.RepayPlan repayPlan : repayPlanStoreResult.getPlans()) {
                if (repayPlan.getStageNo().equals(stageNo)) {
                    return repayPlan.getTotalAmount();
                }
            }
        }
        return 0;
    }

    private void checkPreStageNoIsPayOff(RepayTransBo repayTransBo) {
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        int stageNo = Collections.min(planNos);
        if (stageNo > 1) {
            stageNo = stageNo - 1;
            StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getRepayReq().getOrderNo(), stageNo);
            if (stagePlan != null && !StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus())) {
                log.warn("资方不允许跳期还款repayTransBo:{}", repayTransBo);
                throw CommonExceptionFactory.skipPlanException;
            }
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
