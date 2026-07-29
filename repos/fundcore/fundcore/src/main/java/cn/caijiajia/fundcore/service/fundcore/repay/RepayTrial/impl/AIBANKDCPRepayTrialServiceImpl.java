package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author huchen
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.AIBANKDCP)
public class AIBANKDCPRepayTrialServiceImpl implements DefaultRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        String orderNo = commonRepayTrialReq.getOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        String repayTrialScreen = checkCommonRepayTrialScreen(commonRepayTrialReq, stageOrder, stagePlans);
        if ("ERROR".equals(repayTrialScreen)) {
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }
        RepayTrialResp repayTrialResp = getRepayTrial(stageOrder, commonRepayTrialReq.getStageNoList());
        if (repayTrialResp == null || !StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
        }
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItemsByTrial(repayTrialResp, commonRepayTrialReq);
        return CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .repayAmount(repayTrialResp.getTrialAmount().intValue())
                .bank(commonRepayTrialReq.getBank())
                .balanceItemList(balanceItemList)
                .build();
    }

    private String checkCommonRepayTrialScreen(CommonRepayTrialReq commonRepayTrialReq, StageOrder stageOrder, List<StagePlan> stagePlans) {
        if (CollectionUtils.isEmpty(commonRepayTrialReq.getStageNoList()) || stageOrder == null || CollectionUtils.isEmpty(stagePlans)) {
            return "ERROR";
        }
        List<Integer> stageNoList = commonRepayTrialReq.getStageNoList();
        Integer maxStageNo = commonRepayTrialReq.getStageNoList().stream().max(Comparator.comparing(Integer::new)).get();
        Integer minStageNo = commonRepayTrialReq.getStageNoList().stream().min(Comparator.comparing(Integer::new)).get();
        boolean isContainLastStage = Objects.equals(maxStageNo, stageOrder.getTotalStage());
        boolean isMultiStage = stageNoList.size() > 1;
        StagePlan minStagePlan = stagePlans.stream().filter(stagePlan -> minStageNo.equals(stagePlan.getStageNo())).findFirst().get();
        if (!isMultiStage) {
            if (stagePlanService.isRepayAdvance(minStagePlan)) {
                return "ADVANCE";
            } else if (stagePlanService.isOverdue(minStagePlan)) {
                return "OVERDUE";
            } else {
                return "NORMAL";
            }
        }
        return isContainLastStage ? "SETTLE" : "ERROR";
    }

    private RepayTrialResp getRepayTrial(StageOrder stageOrder, List<Integer> stageNoList) {
        JSONObject repayTrialReq = new JSONObject();
        JSONObject dataJson = new JSONObject();
        dataJson.put("stageOrder", stageOrder);
        repayTrialReq.put("orderNo", stageOrder.getStageOrderNo());
        repayTrialReq.put("stageNoList", stageNoList);
        repayTrialReq.put("dataJson", dataJson);
        return fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_TRIAL, JSON.toJSONString(repayTrialReq), RepayTrialResp.class);
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemsByTrial(RepayTrialResp repayTrialResp, CommonRepayTrialReq trialReq) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        Map<String, Object> extraParam = repayTrialResp.getExtraParam();
        StagePlan stagePlan = stagePlanService.firstUnRepayPlan(trialReq.getOrderNo());
        Integer maxStageNo = trialReq.getStageNoList().stream().max(Comparator.comparing(Integer::new)).get();
        if (extraParam != null && extraParam.containsKey("plans")) {
            List<RepayPlanStoreResult.RepayPlan> planList = JSONObject.parseArray(extraParam.get("plans").toString(), RepayPlanStoreResult.RepayPlan.class);
            Integer minStageNo = stagePlan.getStageNo();
            boolean isSettle = Objects.equals(stagePlan.getTotalStage(), maxStageNo);
            for (RepayPlanStoreResult.RepayPlan plan : planList) {
                if (plan.getStageNo() >= minStageNo) {
                    balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                            .stage(plan.getStageNo())
                            .balanceItems(buildCurrentItems(minStageNo, plan.getStageNo(),plan)) // 实还
                            .currentItems(buildBalanceItems(plan)) // 应还
                            .build());
                }
            }
        }
        log.info("AIBANKDCP试算获取还款成分明细buildBalanceItems：{}", JSONObject.toJSONString(balanceItemList));
        return balanceItemList;
    }

    private List<CommonRepayTrialResp.BalanceItem> buildCurrentItems( Integer minStageNo, Integer stageNo ,RepayPlanStoreResult.RepayPlan plan) {
        if (stageNo.equals(minStageNo)) {
            return plan.getComponents().stream().map(v -> new CommonRepayTrialResp.BalanceItem(v.getType(), v.getAmount())).collect(Collectors.toList());
        }
        //本金
        CommonRepayTrialResp.BalanceItem principalItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), 0);
        //利息
        CommonRepayTrialResp.BalanceItem feeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), 0);
        //罚息
        CommonRepayTrialResp.BalanceItem interestItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), 0);
        //复利
        CommonRepayTrialResp.BalanceItem compoundItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0);
        //保费
        CommonRepayTrialResp.BalanceItem warrantyItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0);
        //提前结清手续费
        CommonRepayTrialResp.BalanceItem earlySettleFeeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), 0);
        //滞纳金
        CommonRepayTrialResp.BalanceItem lateFeeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0);
        //总额
        CommonRepayTrialResp.BalanceItem amountItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), 0);
        return Lists.newArrayList(principalItem, feeItem, interestItem, compoundItem, warrantyItem, amountItem,earlySettleFeeItem,lateFeeItem);
    }

    private List<CommonRepayTrialResp.BalanceItem> buildBalanceItems(RepayPlanStoreResult.RepayPlan plan) {
        return plan.getComponents().stream().map(v -> new CommonRepayTrialResp.BalanceItem(v.getType(), v.getAmount())).collect(Collectors.toList());
    }
}

