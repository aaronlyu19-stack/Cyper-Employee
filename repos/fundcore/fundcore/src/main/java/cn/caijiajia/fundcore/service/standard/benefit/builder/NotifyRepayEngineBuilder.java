package cn.caijiajia.fundcore.service.standard.benefit.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.repay.BatchDeductAmountItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * @desc ：通知re的 构造器
 * @auth ：majc
 * @date ：2023/5/10
 **/
public class NotifyRepayEngineBuilder {

    public static final String SPLIT_SYMBOL = "-";

    public static RepayApplySubmitReq buildRepayApplySubmitReq(String bizSerial, StageOrder stageOrder, NotifyResultBo result, List<BatchDeductAmountItemBo> batchDeductAmountItemBoList) {
        return RepayApplySubmitReq.builder()
                .uid(stageOrder.getUid())
                .bizSerial(bizSerial)
                .repayAmount(getRelRepayAmt(result))
                .repayType(RepayType.BY_STAGE_PLAN)
                .payItemList(buildPayItemList(result))
                .stagePlanItemList(buildStagePlanItemList(stageOrder, result, batchDeductAmountItemBoList))
                .repayWay(RepayWay.AUTO_DEDUCT)
                .extInfoMap(buildRepayInfoMap(stageOrder, result, batchDeductAmountItemBoList))
                .requestSource(stageOrder.getFund() + "CHANNEL")
                .build();
    }

    private static Integer getRelRepayAmt(NotifyResultBo result) {
        return result.getRepayStagePlanList().stream().filter(plan -> result.getPlanNos().contains(plan.getStageNo())).mapToInt(RepayResult.RepayStagePlan::getStageRepayAmount).sum();
    }

    private static List<RepayApplySubmitReq.PayItem> buildPayItemList(NotifyResultBo result) {
        return Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
                .payInstrumentNo(result.getTransLogBizSerial())
                .payType(convertPayType(result.getBank()))
                .payAmount(result.getRepayAmount().intValue())
                .build());
    }


    private static PayType convertPayType(String bank) {
        switch (BankEnum.valueOf(bank)) {
            case ZYXFBANK:
            case ZYXFBANKV4:
            case ZYXJBANK:
                return PayType.ZHONGYUAN_PAY;
            case HAIERCFC:
                return PayType.HAIER_PAY;
            default:
                return convertCommPayType(bank);
        }
    }

    private static PayType convertCommPayType(String bank) {

        String commPayType = "%s_PAY";
        PayType[] values = PayType.values();
        for (PayType payType : values) {
            if (payType.name().equals(String.format(commPayType, bank))) {
                return payType;
            }
        }
        return null;
    }


    public static Map<String, String> buildRepayInfoMap(StageOrder stageOrder, NotifyResultBo result, List<BatchDeductAmountItemBo> batchDeductAmountItemBoList) {

        Map<String, String> extInfoMap = new HashMap<>(16);
        List<StagePlanRepayComponent> components = new ArrayList<>();

        for (BatchDeductAmountItemBo batchDeductAmountItemBo : batchDeductAmountItemBoList) {
            Integer stageNo = batchDeductAmountItemBo.getStageNo();
            RepayComponentInfo principal = buildRepayComponentInfo(ComponentsEnum.PRINCIPAL, batchDeductAmountItemBo, BatchDeductAmountItemBo.AmountItemBo::getPrincipal);
            RepayComponentInfo fee = buildRepayComponentInfo(ComponentsEnum.FEE, batchDeductAmountItemBo, BatchDeductAmountItemBo.AmountItemBo::getInterest);
            RepayComponentInfo interest = buildRepayComponentInfo(ComponentsEnum.INTEREST, batchDeductAmountItemBo, BatchDeductAmountItemBo.AmountItemBo::getPenalty);
            RepayComponentInfo warrantyFee = buildRepayComponentInfo(ComponentsEnum.WARRANTY_FEE, batchDeductAmountItemBo, BatchDeductAmountItemBo.AmountItemBo::getCharge);
            RepayComponentInfo earlySettleFee = buildRepayComponentInfo(ComponentsEnum.EARLY_SETTLE_FEE, batchDeductAmountItemBo, BatchDeductAmountItemBo.AmountItemBo::getBreachEarlySettle);
            RepayComponentInfo amount = buildRepayComponentInfo(ComponentsEnum.AMOUNT, batchDeductAmountItemBo, BatchDeductAmountItemBo.AmountItemBo::getTotalAmount);


            RepayComponentInfo compoundInterest = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.COMPOUND_INTEREST)
                    .repayAmount(0)
                    .totalAmount(0)
                    .build();
            components.add(StagePlanRepayComponent.builder()
                    .stageNo(stageNo)
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, earlySettleFee, amount))
                    .build());
        }
        extInfoMap.put("stagePlanComponentList", JSONObject.toJSONString(components));
        if (result.getRepayTime() != null) {
            extInfoMap.put("dockingIncomeDate", DateUtils.dateToString(result.getRepayTime(), "yyyy-MM-dd HH:mm:ss"));
        }
        return extInfoMap;
    }

    private static RepayComponentInfo buildRepayComponentInfo(ComponentsEnum componentsEnum, BatchDeductAmountItemBo deductAmountItemBo, Function<BatchDeductAmountItemBo.AmountItemBo, Integer> function) {
        BatchDeductAmountItemBo.AmountItemBo actualAmountItem = deductAmountItemBo.getActualAmountItem();
        BatchDeductAmountItemBo.AmountItemBo dueAmountItem = deductAmountItemBo.getDueAmountItem();
        RepayComponentInfo amount = RepayComponentInfo.builder()
                .componentsEnum(componentsEnum)
                .repayAmount(checkOrDefault(function.apply(actualAmountItem)))
                .totalAmount(checkOrDefault(function.apply(dueAmountItem)))
                .build();

        return amount;
    }


    public static List<RepayApplySubmitReq.StagePlanItem> buildStagePlanItemList(StageOrder stageOrder, RepayResult result, List<BatchDeductAmountItemBo> batchDeductAmountItemBoList) {
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (BatchDeductAmountItemBo batchDeductAmountItemBo : batchDeductAmountItemBoList) {
            BatchDeductAmountItemBo.AmountItemBo actualAmountItem = batchDeductAmountItemBo.getActualAmountItem();
            stagePlanItems.add(RepayApplySubmitReq.StagePlanItem.builder()
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .orderNo(stageOrder.getStageOrderNo())
                    .amount(actualAmountItem.getTotalAmount())
                    .stageNo(batchDeductAmountItemBo.getStageNo())
                    .stagePlanNo(batchDeductAmountItemBo.getStagePlanNo())
                    .build());
        }
        return stagePlanItems;
    }

    protected static Integer checkOrDefault(Integer val) {
        return ClearingCheckHelper.checkOrDefault(val);
    }
}
