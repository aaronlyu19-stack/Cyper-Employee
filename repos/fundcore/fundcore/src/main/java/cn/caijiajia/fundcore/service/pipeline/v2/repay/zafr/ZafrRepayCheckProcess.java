package cn.caijiajia.fundcore.service.pipeline.v2.repay.zafr;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ZafrRepayCheckProcess extends AutoNameProcess<RepayTransBo> {
    private static final String FACT_ZAFR_REPAY_WAY = "zafrRepayWay";
    private static final String FACT_ZAFR_REPAY_VAL = "REPAY";
    private static final String FACT_ZAFR_CUSTOM_REPAY_VAL = "CUSTOM_REPAY";
    private static final String FACT_ZAFR_PAY_MODE_VAL = "ZA_WITHHOLD_PERSONAL";
    private static final String ZAFR_PAY_MODE = "zafrPayMode";
    private static final String ZAFR_REPAY_INFO_LIST = "repayInfoList";

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        boolean isCustomRepay = false;
        RepayReq repayReq = repayTransBo.getRepayReq();
        List<Integer> stageNoList = repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        if (repayTrialResp != null && repayTrialResp.getTrialAmount() != null && stageNoList.size() == 1) {
            Integer repayTotal = repayReq.getRepayTotal();
            Integer trialAmount = repayTrialResp.getTrialAmount().intValue();
            if (repayTotal < trialAmount) {
                isCustomRepay = true;
            } else if (repayTotal > trialAmount) {
                RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                        .retMsg("还款校验不通过:还款金额大于试算金额repayTotal:" + repayTotal + ",trialAmount:" + trialAmount)
                        .build();
                repayTransBo.setRepayResult(result);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
            }
        }

        if (isCustomRepay) {
            repayTransBo.getDataJson().put(ZAFR_PAY_MODE, FACT_ZAFR_PAY_MODE_VAL);
            repayTransBo.getDataJson().put(ZAFR_REPAY_INFO_LIST, getRepayInfos(repayReq, repayTrialResp));
            processContext.addFact(FACT_ZAFR_REPAY_WAY, FACT_ZAFR_CUSTOM_REPAY_VAL);
        } else {
            processContext.addFact(FACT_ZAFR_REPAY_WAY, FACT_ZAFR_REPAY_VAL);
        }

        return createSuccessProcessResult();
    }

    private JSONArray getRepayInfos(RepayReq repayReq, RepayTrialResp repayTrialResp) {
        //剩余成分
        int syFee = 0;
        int syWarrantyFee = 0;
        int syInterest = 0;
        int syPrincipal = 0;
        //实还
        int realFee = 0;
        int realWarrantyFee = 0;
        int realInterest = 0;
        int realPrincipal = 0;

        JSONArray repayInfoList = new JSONArray();
        List<RepayReq.StagePlanBo> stagePlanBos = repayReq.getStagePlans();
        Map<String, Object> extraParam = repayTrialResp.getExtraParam();
        Integer repayTotal = repayReq.getRepayTotal();

        if (extraParam != null && extraParam.containsKey("plans")) {

            List<RepayPlanStoreResult.RepayPlan> planList = JSONObject.parseArray(extraParam.get("plans").toString(), RepayPlanStoreResult.RepayPlan.class);
            for (RepayPlanStoreResult.RepayPlan repayPlan : planList) {
                if (repayPlan.getStageNo().equals(stagePlanBos.get(0).getStage())) {
                    //罚息、保费、利息、本金
                    List<BankStagePlanBo.BalanceItem> realComponents = repayPlan.getRealComponents();
                    for (BankStagePlanBo.BalanceItem balanceItem : realComponents) {
                        if (balanceItem.getType().equals("INTEREST")) {
                            syFee = balanceItem.getAmount().intValue();
                        }

                        if (balanceItem.getType().equals("WARRANTY_FEE")) {
                            syWarrantyFee = balanceItem.getAmount().intValue();
                        }

                        if (balanceItem.getType().equals("FEE")) {
                            syInterest = balanceItem.getAmount().intValue();
                        }

                        if (balanceItem.getType().equals("PRINCIPAL")) {
                            syPrincipal = balanceItem.getAmount().intValue();
                        }
                    }

                    if (repayTotal >= syFee) {
                        realFee = syFee;
                        repayTotal -= syFee;
                    } else {
                        realFee = repayTotal;
                        repayTotal = 0;
                    }

                    if (repayTotal >= syWarrantyFee) {
                        realWarrantyFee = syWarrantyFee;
                        repayTotal -= syWarrantyFee;
                    } else {
                        realWarrantyFee = repayTotal;
                        repayTotal = 0;
                    }

                    if (repayTotal >= syInterest) {
                        realInterest = syInterest;
                        repayTotal -= syInterest;
                    } else {
                        realInterest = repayTotal;
                        repayTotal = 0;
                    }

                    if (repayTotal >= syPrincipal) {
                        realPrincipal = syPrincipal;
                        repayTotal -= syPrincipal;
                    } else {
                        realPrincipal = repayTotal;
                        repayTotal = 0;
                    }

                    JSONObject repayInfoJson = new JSONObject();
                    //本金
                    repayInfoJson.put("principal", MoneyUtil.fen2Yuan(repayPlan.getPrincipal()));
                    //应收本金
                    repayInfoJson.put("needPrincipal", MoneyUtil.fen2Yuan(realPrincipal));
                    //本金减免
                    repayInfoJson.put("deductionPrincipal", BigDecimal.ZERO);
                    //服务费
                    repayInfoJson.put("charge", MoneyUtil.fen2Yuan(repayPlan.getWarrantyFee()));
                    //应收手续费;
                    repayInfoJson.put("needCharge", MoneyUtil.fen2Yuan(realWarrantyFee));
                    //减免服务费
                    repayInfoJson.put("deductionCharge", BigDecimal.ZERO);
                    //利息
                    repayInfoJson.put("interest", MoneyUtil.fen2Yuan(repayPlan.getInterest()));
                    //应收利息
                    repayInfoJson.put("needInterest", MoneyUtil.fen2Yuan(realInterest));
                    //减免利息
                    repayInfoJson.put("deductionInterest", BigDecimal.ZERO);
                    //罚息
                    repayInfoJson.put("penalty", MoneyUtil.fen2Yuan(repayPlan.getDamageFee()));
                    //应收罚息
                    repayInfoJson.put("needPenalty", MoneyUtil.fen2Yuan(realFee));
                    //减免罚息
                    repayInfoJson.put("deductionPenalty", BigDecimal.ZERO);
                    //当期期数
                    repayInfoJson.put("installmentNo", repayPlan.getStageNo());
                    //结清类型 1-单期还款计划部分结清 2-单期还款计划全额结清
                    repayInfoJson.put("settleType", 1);
                    repayInfoList.add(repayInfoJson);
                }
            }
        }
        log.info("众安还款明细：repayInfoList：",JSONObject.toJSONString(repayInfoList));
        return repayInfoList;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
