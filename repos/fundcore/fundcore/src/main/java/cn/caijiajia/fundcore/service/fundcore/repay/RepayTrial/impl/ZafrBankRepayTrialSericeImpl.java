package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

/***
 * 众安分润
 */
@Service
@Slf4j
@SupportBank(BankEnum.ZAFR)
public class ZafrBankRepayTrialSericeImpl implements DefaultRepayTrialService {
    private static List<String> repayTypeList = Lists.newArrayList("REPAY", "OFFLINE_REPAY", "BATCH_DEDUCT");
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private IRepayService repayService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;


    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        if (commonRepayTrialReq.getExt() != null && commonRepayTrialReq.getExt().containsKey("repayBizSerial")) {
            // 还款明细
            return getRepayInfoResp(commonRepayTrialReq);
        }
        //试算逻辑处理
        return getRepayTrialResp(commonRepayTrialReq);
    }


    private CommonRepayTrialResp getRepayInfoResp(CommonRepayTrialReq commonRepayTrialReq) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(commonRepayTrialReq.getOrderNo());
        String repayBizSerial = commonRepayTrialReq.getExt().get("repayBizSerial").toString();
        TransLog transLog = transLogService.selectRepayTransLogByBizSerial(repayBizSerial, TransType.REPAY.name());
        if (transLog != null) {
            JSONObject dataJson = new JSONObject();
            dataJson.put("stageOrder", stageOrder);
            RepayResult repayResult = repayService.repayQuery(RepayTransBo.builder().bank(commonRepayTrialReq.getBank()).uid(transLog.getUid()).repayApplyNo(transLog.getSerialNo()).dataJson(dataJson).build());
            if (repayResult.getStatus() == StatusEnum.SUCCESS) {
                return CommonRepayTrialResp.builder()
                        .orderNo(commonRepayTrialReq.getOrderNo())
                        .repayAmount(getRepayAmount(repayResult))
                        .bank(commonRepayTrialReq.getBank())
                        .balanceItemList(buildBalanceItems(repayResult, commonRepayTrialReq.getOrderNo()))
                        .build();
            }
        }
        return null;
    }


    private CommonRepayTrialResp getRepayTrialResp(CommonRepayTrialReq commonRepayTrialReq) {

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(commonRepayTrialReq.getOrderNo());
        //查询还款试算
        RepayTrialResp repayResult = getRepayTrialInfo(stageOrder, commonRepayTrialReq);
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItemsByTrial(repayResult, commonRepayTrialReq);
        return CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .repayAmount(getRepayAmount(balanceItemList))
                .bank(commonRepayTrialReq.getBank())
                .balanceItemList(balanceItemList)
                .build();
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItems(RepayResult repayResult, String orderNo) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        List<RepayResult.RepayStagePlan> repayStagePlanList = repayResult.getRepayStagePlanList();
        int planCount = repayStagePlanList.size();
        for (RepayResult.RepayStagePlan repayStagePlan : repayStagePlanList) {
            List<CommonRepayTrialResp.BalanceItem> balanceItems = new ArrayList<>();//实还
            List<CommonRepayTrialResp.BalanceItem> currentItems = new ArrayList<>();//应还
            //部分还款应还实还取资方对应的应还和实还，整期还款应还取实还
            if (planCount == 1 && checkStagePlanIsPartRepay(orderNo, repayStagePlan.getStageNo())) {
                currentItems.addAll(Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayStagePlan.getRepaidPrinciple().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), repayStagePlan.getRepaidInterest().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), repayStagePlan.getRepaidPenalty().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), repayStagePlan.getPremium().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), repayStagePlan.getRepaidFee().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayStagePlan.getRepaidTotalAmt().intValue())));
            } else {
                currentItems.addAll(Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayStagePlan.getStageRepayPrinciple()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), repayStagePlan.getStageRepayInterest()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), repayStagePlan.getStageRepayPenalty()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), repayStagePlan.getStagePremium()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), repayStagePlan.getStageRepayFee()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayStagePlan.getStageRepayAmount())));
            }
            balanceItems.addAll(Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayStagePlan.getStageRepayPrinciple()),
                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), repayStagePlan.getStageRepayInterest()),
                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), repayStagePlan.getStageRepayPenalty()),
                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), repayStagePlan.getStagePremium()),
                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), repayStagePlan.getStageRepayFee()),
                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayStagePlan.getStageRepayAmount())));


            balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                    .stage(repayStagePlan.getStageNo())
                    .balanceItems(balanceItems)
                    .currentItems(currentItems)
                    .build());

        }
        return balanceItemList;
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

    private Integer getRepayAmount(List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList) {
        Integer repayAmount = 0;
        List<Integer> amountList = new ArrayList<>();
        balanceItemList.stream().forEach(
                repayStagePlan -> {
                    repayStagePlan.getBalanceItems().stream().forEach(planInfo -> {
                        if (planInfo.getType().equals(ComponentsEnum.AMOUNT.toString())) {
                            amountList.add(planInfo.getAmount());
                        }
                    });
                }
        );

        if (CollectionUtils.isNotEmpty(amountList) && amountList.size() > 0) {
            repayAmount = amountList.stream().mapToInt((s) -> s).sum();
        }
        return repayAmount;
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemsByTrial(RepayTrialResp repayTrialResp, CommonRepayTrialReq trialReq) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        Map<String, Object> extraParam = repayTrialResp.getExtraParam();

        if (extraParam != null && extraParam.containsKey("plans")) {

            List<RepayPlanStoreResult.RepayPlan> planList = JSONObject.parseArray(extraParam.get("plans").toString(), RepayPlanStoreResult.RepayPlan.class);
            if (checkTrialPartRepay(trialReq, planList)) {
                RepayPlanStoreResult.RepayPlan plan = planList.get(0);
                List<CommonRepayTrialResp.BalanceItem> currentItems = new ArrayList<>();
                plan.getComponents().forEach(component ->
                        currentItems.add(new CommonRepayTrialResp.BalanceItem(component.getType(), component.getAmount())));
                balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                        .stage(plan.getStageNo())
                        .balanceItems(buildRelBalanceItems(trialReq))
                        .currentItems(currentItems)
                        .build());
            } else {
                for (RepayPlanStoreResult.RepayPlan plan : planList) {
                    List<CommonRepayTrialResp.BalanceItem> balanceItems = new ArrayList<>();
                    List<CommonRepayTrialResp.BalanceItem> currentItems = new ArrayList<>();
                    plan.getComponents().forEach(component ->
                            currentItems.add(new CommonRepayTrialResp.BalanceItem(component.getType(), component.getAmount())));

                    plan.getRealComponents().forEach(realComponent ->
                            balanceItems.add(new CommonRepayTrialResp.BalanceItem(realComponent.getType(), realComponent.getAmount())));

                    balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                            .stage(plan.getStageNo())
                            .balanceItems(balanceItems)
                            .currentItems(currentItems)
                            .build());
                }
            }
        }
        log.info("试算获取还款成分明细buildBalanceItems：{}", JSONObject.toJSONString(balanceItemList));
        return balanceItemList;
    }

    private List<CommonRepayTrialResp.BalanceItem> buildRelBalanceItems(CommonRepayTrialReq trialReq) {
        Integer principal = 0;
        Integer fee = 0;
        Integer interest = 0;
        Integer penalty = 0;
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(trialReq.getOrderNo());
        RepayPlanStoreResult repayPlanStoreResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
        List<RepayPlanStoreResult.RepayPlan> plans = repayPlanStoreResult.getPlans();
        RepayPlanStoreResult.RepayPlan plan = null;
        for (RepayPlanStoreResult.RepayPlan repayPlan : plans) {
            if (trialReq.getStageNoList().get(0).equals(repayPlan.getStageNo())) {
                plan = repayPlan;
            }
        }
        if (plan != null) {
            //剩余成分
            Integer syPrincipal = plan.getPrincipal();//本金
            Integer syFee = plan.getInterest();//利息
            Integer syInterest = plan.getDamageFee();//罚息
            Integer syPenalty = plan.getWarrantyFee();//保费

            List<BankStagePlanBo.BalanceItem> components = plan.getComponents();//应还明细
            List<BankStagePlanBo.BalanceItem> realComponents = plan.getRealComponents();//实还明细
            for (BankStagePlanBo.BalanceItem realComponent : realComponents) {
                for (BankStagePlanBo.BalanceItem component : components) {
                    if (realComponent.getType().equals(component.getType())) {
                        if (realComponent.getType().equals("FEE")) {
                            syFee = component.getAmount().intValue() - realComponent.getAmount().intValue();
                        }

                        if (realComponent.getType().equals("INTEREST")) {
                            syInterest = component.getAmount().intValue() - realComponent.getAmount().intValue();
                        }

                        if (realComponent.getType().equals("PRINCIPAL")) {
                            syPrincipal = component.getAmount().intValue() - realComponent.getAmount().intValue();
                        }

                        if (realComponent.getType().equals("WARRANTY_FEE")) {
                            syPenalty = component.getAmount().intValue() - realComponent.getAmount().intValue();
                        }
                    }
                }
            }

            Integer totalAmt = trialReq.getTrialAmount();
            if (totalAmt >= syInterest) {
                interest = syInterest;
                totalAmt -= syInterest;
            } else {
                interest = totalAmt;
                totalAmt = 0;
            }

            if (totalAmt >= syPenalty) {
                penalty = syPenalty;
                totalAmt -= syPenalty;
            } else {
                penalty = totalAmt;
                totalAmt = 0;
            }

            if (totalAmt >= syFee) {
                fee = syFee;
                totalAmt -= syFee;
            } else {
                fee = totalAmt;
                totalAmt = 0;
            }

            if (totalAmt >= syPrincipal) {
                principal = syPrincipal;
                totalAmt -= syPrincipal;
            } else {
                principal = totalAmt;
                totalAmt = 0;
            }

        }

        //本金
        CommonRepayTrialResp.BalanceItem principalItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), principal);
        //利息
        CommonRepayTrialResp.BalanceItem feeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), fee);
        //罚息
        CommonRepayTrialResp.BalanceItem interestItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), interest);
        //复利
        CommonRepayTrialResp.BalanceItem compoundItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0);
        //保费
        CommonRepayTrialResp.BalanceItem warrantyItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), penalty);
        //总额
        CommonRepayTrialResp.BalanceItem amountItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), trialReq.getTrialAmount());
        return Lists.newArrayList(principalItem, feeItem, interestItem, compoundItem, warrantyItem, amountItem);
    }

    private boolean checkTrialPartRepay(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> planList) {
        if (trialReq.getStageNoList().size() == 1) {
            RepayPlanStoreResult.RepayPlan repayPlan = planList.get(0);
            if (trialReq.getStageNoList().get(0).equals(repayPlan.getStageNo()) && trialReq.getTrialAmount() < repayPlan.getTotalAmount()) {
                return true;
            }
        }
        return false;
    }

    private boolean checkStagePlanIsPartRepay(String orderNo, Integer stageNo) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(orderNo)
                .andBeginStageEqualTo(stageNo)
                .andEndStageEqualTo(stageNo)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andTransTypeIn(repayTypeList)
                .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

        if (transLogService.countByExample(transLogExample) > 1) {
            return true;
        }

        StagePlan stagePlan = stagePlanService.getStagePlan(orderNo, stageNo);
        if (!BankPlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus())) {
            return true;
        }

        return false;
    }

    private RepayTrialResp getRepayTrialInfo(StageOrder stageOrder, CommonRepayTrialReq req) {
        try {
            JSONObject dataJson = new JSONObject();
            dataJson.put("stageOrder", stageOrder);
            RepayTransBo repayTransBo = RepayTransBo.builder()
                    .bank(req.getBank())
                    .uid(stageOrder.getUid())
                    .requestNo(stageOrder.getTransSerial())
                    .loanNo(stageOrder.getLoanReceiptNo())
                    .stageNoList(req.getStageNoList())
                    .amount(req.getTrialAmount())
                    .dataJson(dataJson)
                    .build();
            RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
            if (repayTrialResp.getStatus() == StatusEnum.SUCCESS) {
                return repayTrialResp;
            }
            log.info("bank={}, 还款试算返回异常, stageOrderNo={},", req.getBank(), stageOrder.getStageOrderNo());
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款试算返回异常, stageOrderNo={},", req.getBank(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }

}
