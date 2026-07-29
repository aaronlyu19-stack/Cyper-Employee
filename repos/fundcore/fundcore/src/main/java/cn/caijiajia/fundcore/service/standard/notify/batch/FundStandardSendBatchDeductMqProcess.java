package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.BatchDeductProcessControlService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.loanutil.enums.BankEnum.XYXJ;
import static java.util.stream.Collectors.toList;

/**
 * 发送还款消息给RE
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardSendBatchDeductMqProcess extends AbstractStandardBizFlowProcess<NotifyResultBo> {

    @Autowired
    private BankDockingProducer bankDockingProducer;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private BatchDeductProcessControlService processControlService;


    public static final String SPLIT_SYMBOL = "-";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<NotifyResultBo> processContext, NotifyResultBo notifyResult) {
        StatusEnum statusResult = processControlService.checkProcessResult(notifyResult);
        if (Objects.equals(statusResult, StatusEnum.UNKNOWN)) {
            return createPausedProcessResult("批扣通知消息发送后，等待核心入账通知");
        }
        if (Objects.equals(statusResult, StatusEnum.SUCCESS)
                || Objects.equals(statusResult, StatusEnum.FAILED)) {
            // trans_log到达终态，设置还款计拉取标识，并结束该process
            processContext.addFact(DecisionInputConstant.FACT_FUND_STANDARD_BATCH_REPAY_PLAN, YesNoEnum.YES);
            return createSuccessProcessResult();
        }
        //bizSerial
        String bizSerial = UUID.randomUUID().toString();
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(notifyResult.getLoanNo());
        RepayApplySubmitReq buildSubmitReq = buildSubmitReq(bizSerial, stageOrder, notifyResult);
        bankDockingProducer.sendBatchDeductNotify(buildSubmitReq);

        processControlService.updateInitToUnknown(notifyResult);
        processControlService.setWaitTime(notifyResult);

        return createPausedProcessResult("消息发送后，等待核心入账通知");
    }


    private RepayApplySubmitReq buildSubmitReq(String bizSerial, StageOrder stageOrder, NotifyResultBo result) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        RepayApplySubmitReq req = RepayApplySubmitReq.builder()
                .uid(stageOrder.getUid())
                .bizSerial(bizSerial)
                .repayAmount(getRelRepayAmt(result))
                .repayType(RepayType.BY_STAGE_PLAN)
                .payItemList(buildPayItemList(result))
                .stagePlanItemList(buildStagePlanItemList(stageOrder, result, stagePlans))
                .repayWay(RepayWay.AUTO_DEDUCT)
                .extInfoMap(buildRepayInfoMap(stageOrder, result, stagePlans))
                .requestSource(stageOrder.getFund() + "CHANNEL")
                .build();
        log.info("批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
        return req;
    }

    private Integer getRelRepayAmt(RepayResult result) {
        return result.getRepayStagePlanList().stream().filter(plan -> result.getPlanNos().contains(plan.getStageNo())).mapToInt(RepayResult.RepayStagePlan::getStageRepayAmount).sum();
    }

    private List<RepayApplySubmitReq.PayItem> buildPayItemList(NotifyResultBo result) {
        return Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
                .payInstrumentNo(result.getTransLogBizSerial())
                .payType(convertPayType(result.getBank()))
                .payAmount(result.getRepayAmount().intValue())
                .build());
    }


    private Map<String, String> buildRepayInfoMap(StageOrder stageOrder, RepayResult result, List<StagePlan> stagePlans) {
        /**
         * TODO fmfr_part_repay
         *  1. 单独根据配置 新建一个service服务类
         *      1. check 配置 and  {stand:1} 不处理
         *      2. handler处理
         *  2. 读取RepayResult 中repayExts，里面新增一个key {stand:1}
         *  3. RepayResult.RepayResult.RepayStagePlan  只用 stageRepayPrinciple 实还本金  stageRepay.....
         *  4. 批扣的脚本 变更
         */
        Map<String, String> extInfoMap = new HashMap<>(16);
        List<StagePlanRepayComponent> components = new ArrayList<>();
        for (RepayResult.RepayStagePlan plan : result.getRepayStagePlanList()) {
            // TODO  repayAmount 实还（取stageRepayPrinciple）  totalAmount 应还（改成去本地repayplan）
            RepayComponentInfo principal = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.PRINCIPAL).repayAmount(plan.getStageRepayPrinciple()).totalAmount(plan.getRepaidPrinciple() != null ? plan.getRepaidPrinciple().intValue() : 0).build();
            RepayComponentInfo fee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.FEE).repayAmount(plan.getStageRepayInterest()).totalAmount(plan.getRepaidInterest() != null ? plan.getRepaidInterest().intValue() : 0).build();
            RepayComponentInfo interest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.INTEREST).repayAmount(plan.getStageRepayPenalty()).totalAmount(plan.getRepaidPenalty() != null ? plan.getRepaidPenalty().intValue() : 0).build();
            RepayComponentInfo compoundInterest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.COMPOUND_INTEREST).repayAmount(0).totalAmount(0).build();
            RepayComponentInfo warrantyFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.WARRANTY_FEE).repayAmount(plan.getStagePremium() != null ? plan.getStagePremium() : 0).totalAmount(plan.getPremium() != null ? plan.getPremium().intValue() : 0).build();
            RepayComponentInfo earlySettel = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.EARLY_SETTLE_FEE).repayAmount(plan.getStageRepayFee()).totalAmount(plan.getStageRepayFee()).build();

            RepayComponentInfo amount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.AMOUNT).repayAmount(plan.getStageRepayAmount()).totalAmount(plan.getStageRepayFee() > 0 ? plan.getStageRepayAmount() :
                    plan.getRepaidTotalAmt() != null ? plan.getRepaidTotalAmt().intValue() : 0).build();
            components.add(StagePlanRepayComponent.builder()
                    .stageNo(plan.getStageNo())
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, earlySettel, amount))
                    .build());
        }
        //缩期部分处理
        if (checkIsSettle(result, stageOrder)) {
            int startStageNo = Collections.max(result.getPlanNos());
            List<StagePlan> stagePlanList = stagePlans.stream().filter(sp -> sp.getStageNo().intValue() > startStageNo).collect(toList());
            for (StagePlan plan : stagePlanList) {
                RepayComponentInfo principal = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.PRINCIPAL).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo fee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.FEE).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo interest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.INTEREST).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo compoundInterest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.COMPOUND_INTEREST).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo warrantyFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.WARRANTY_FEE).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo amount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.AMOUNT).repayAmount(0).totalAmount(0).build();
                components.add(StagePlanRepayComponent.builder()
                        .stageNo(plan.getStageNo())
                        .stageOrderNo(stageOrder.getStageOrderNo())
                        .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, amount))
                        .build());
            }
        }
        extInfoMap.put("stagePlanComponentList", JSONObject.toJSONString(components));
        if (result.getRepayTime() != null) {
            extInfoMap.put("dockingIncomeDate", DateUtils.dateToString(result.getRepayTime(), "yyyy-MM-dd HH:mm:ss"));
        }
        if (Objects.equals(stageOrder.getFund(), XYXJ.name())) {
            extInfoMap.put("trialMode", "RECHARGE_TRIAL");
        }
        return extInfoMap;
    }

    private String getInstrumentNo(RepayResult result) {
        return new StringBuffer().append(result.getBank()).append(SPLIT_SYMBOL).append(result.getRepayNo()).toString();
    }

    private List<RepayApplySubmitReq.StagePlanItem> buildStagePlanItemList(StageOrder stageOrder, RepayResult result, List<StagePlan> stagePlans) {
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (RepayResult.RepayStagePlan plan : result.getRepayStagePlanList()) {
            stagePlanItems.add(RepayApplySubmitReq.StagePlanItem.builder()
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .orderNo(stageOrder.getStageOrderNo())
                    .amount(plan.getStageRepayAmount())
                    .stageNo(plan.getStageNo())
                    .stagePlanNo(getStagePlanNo(stageOrder.getStageOrderNo(), plan.getStageNo()))
                    .build());
        }

        //缩期部分处理
        if (checkIsSettle(result, stageOrder)) {
            int startStageNo = Collections.max(result.getPlanNos());
            List<StagePlan> stagePlanList = stagePlans.stream().filter(sp -> sp.getStageNo().intValue() > startStageNo).collect(toList());
            for (StagePlan plan : stagePlanList) {
                stagePlanItems.add(RepayApplySubmitReq.StagePlanItem.builder()
                        .stageOrderNo(stageOrder.getStageOrderNo())
                        .orderNo(stageOrder.getStageOrderNo())
                        .amount(0)
                        .stageNo(plan.getStageNo())
                        .stagePlanNo(plan.getStagePlanNo())
                        .build());
            }
        }
        return stagePlanItems;
    }

    private boolean checkIsSettle(RepayResult result, StageOrder stageOrder) {
        if (result.getRepayExts() == null) {
            return false;
        }
        int startStageNo = result.getPlanNos().get(0);

        if (Objects.equals(result.getRepayExts().get("loanSts"), "SETL") && stageOrder.getTotalStage().intValue() > startStageNo) {
            return true;
        }
        return false;
    }

    private String getStagePlanNo(String stageOrderNo, Integer stageNo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan != null) {
            return stagePlan.getStagePlanNo();
        }
        return null;
    }

    private PayType convertPayType(String bank) {
        switch (BankEnum.valueOf(bank)) {
            case ZYXFBANK:
            case ZYXJBANK:
                return PayType.ZHONGYUAN_PAY;
            case XYXJ:
                return PayType.XYXJ_PAY;
            case XWBANK:
                return PayType.XWBANK_PAY;
            default:
                return convertCommPayType(bank);
        }

    }

    private PayType convertCommPayType(String bank) {
        if (!repayConfigs.getStandardBatchDeductNotifyBanks().contains(bank)) {
            return null;
        }
        String commPayType = "%s_PAY";
        PayType[] values = PayType.values();
        for (PayType payType : values) {
            if (payType.name().equals(String.format(commPayType, bank))) {
                return payType;
            }
        }
        return null;
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
