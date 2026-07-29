package cn.caijiajia.fundcore.service.pipeline.v2.repay.zyxfbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.BatchDeductProcessControlService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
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
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
public class ZyxfbankBatchDeductV2Process extends AutoNameProcess<RepayResult> {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    @Autowired
    private BatchDeductProcessControlService processControlService;
    @Autowired
    private BankDockingProducer bankDockingProducer;

    public static final String SPLIT_SYMBOL = "-";

    public static final String REPET_APPLY_CODE = "10001";

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayResult> processContext, RepayResult result) {
        try {
            StatusEnum statusResult = processControlService.checkProcessResult(result);
            if (Objects.equals(statusResult, StatusEnum.UNKNOWN)) {
                return createPausedProcessResult("批扣通知消息发送后，等待核心入账通知");
            }
            if (Objects.equals(statusResult, StatusEnum.SUCCESS)) {
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
                return createSuccessProcessResult();
            }
            if (Objects.equals(statusResult, StatusEnum.FAILED)) {
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }

            //bizSerial
            String bizSerial = UUID.randomUUID().toString();
            //变更配置中的明细
            setRepayResultInfo(result);
            //设置RepayResult
            if (isSetRepayResult(result)) {
                RepayResult repayResult = getNewRepayResult(result);
                if (repayResult != null) {
                    result = repayResult;
                    log.info("多条批扣走配置更新明细订单数据：{}", JSONObject.toJSONString(result));
                }
            }

            if (checkAmt(result)) {
                log.info("批扣金额校验失败result：{}", JSONObject.toJSONString(result));
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.PROCESS);
                return createPausedProcessResult("处理中..");
            }

            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());
            //通知repay RepayApplySubmitReq
            RepayApplySubmitReq applySubmitReq = buildSubmitReq(bizSerial, stageOrder, result);
            bankDockingProducer.sendBatchDeductNotify(applySubmitReq);
            processControlService.updateInitToUnknown(result);
            processControlService.setWaitTime(result);
        } catch (Exception e) {
            log.warn(String.format("批扣信息%s通知异常", result.getRepayNo()), e);
        }
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.PROCESS);
        return createPausedProcessResult("处理中..");
    }

    private boolean checkAmt(RepayResult result) {
        Integer totalRelRepayAmt = getRelRepayAmt(result);
        if (result.getRepayAmount().intValue() != totalRelRepayAmt) {
            log.info("中原批扣实还金额校验失败repayNo：{},repayAmount:{},totalRelRepayAmt:{}", result.getRepayNo(), result.getRepayAmount().intValue(), totalRelRepayAmt);
            return true;
        }

        if (CollectionUtils.isNotEmpty(result.getRepayStagePlanList())) {
            for (RepayResult.RepayStagePlan stagePlan : result.getRepayStagePlanList()) {
                int totolRepaidAmt = stagePlan.getRepaidPrinciple().intValue() + stagePlan.getRepaidInterest().intValue() + stagePlan.getRepaidPenalty().intValue();
                if (totolRepaidAmt != stagePlan.getRepaidTotalAmt().intValue()) {
                    log.info("中原批扣应还金额校验失败repayNo：{},repaidTotalAmt:{},totolRepaidAmt:{}", result.getRepayNo(), stagePlan.getRepaidTotalAmt().intValue(), totolRepaidAmt);
                    return true;
                }

            }
        }
        return false;
    }

    private void updateTransLog(RepayResult result, String bizSerial) {
        TransLog transLog = new TransLog();
        transLog.setParentSerial(bizSerial);
        transLog.setMessage("repayEngine 通知成功！");
        transLogService.updateTransLogByBizSerial(transLog, getInstrumentNo(result));
    }

    private boolean isSetRepayResult(RepayResult result) {
        Map<String, Object> zyxfBankInfo = configs.getBankProperties().get(result.getBank());
        if (zyxfBankInfo.containsKey("setRepayInfo") && zyxfBankInfo.get("setRepayInfo").equals("T")) {
            if (zyxfBankInfo.containsKey(result.getLoanNo())) {
                if (zyxfBankInfo.containsKey("multiterm") && zyxfBankInfo.get("multiterm").equals("T")) {
                    return true;
                }
            }
        }
        return false;
    }

    private RepayResult getNewRepayResult(RepayResult result) {
        Map<String, Object> zyxfBankInfo = configs.getBankProperties().get(BankEnum.ZYXFBANK.name());
        if (zyxfBankInfo.containsKey("setRepayInfo") && zyxfBankInfo.get("setRepayInfo").equals("T")) {
            if (zyxfBankInfo.containsKey(result.getLoanNo())) {
                if (zyxfBankInfo.containsKey("multiterm") && zyxfBankInfo.get("multiterm").equals("T")) {
                    JSONObject repayResult = JSONObject.parseObject(zyxfBankInfo.get(result.getLoanNo()).toString());
                    return JSONObject.parseObject(repayResult.toJSONString(), RepayResult.class);
                }
            }
        }
        return null;
    }

    private void setRepayResultInfo(RepayResult result) {
        Map<String, Object> zyxfBankInfo = configs.getBankProperties().get(result.getBank());
        if (zyxfBankInfo.containsKey("setRepayInfo") && zyxfBankInfo.get("setRepayInfo").equals("T")) {
            if (zyxfBankInfo.containsKey("multiterm") && !zyxfBankInfo.get("multiterm").equals("T")) {
                if (zyxfBankInfo.containsKey(result.getLoanNo())) {
                    JSONObject repayInfo = JSONObject.parseObject(zyxfBankInfo.get(result.getLoanNo()).toString());
                    RepayResult.RepayStagePlan repayStagePlan = JSONObject.parseObject(repayInfo.toJSONString(), RepayResult.RepayStagePlan.class);
                    log.info("批扣走配置更新明细订单数据：{}", JSONObject.toJSONString(repayStagePlan));
                    List<RepayResult.RepayStagePlan> repayStagePlanList = result.getRepayStagePlanList();
                    for (RepayResult.RepayStagePlan sp : repayStagePlanList) {
                        if (repayStagePlan.getStageNo().equals(sp.getStageNo())) {
                            sp.setStageRepayAmount(repayStagePlan.getStageRepayAmount());
                            sp.setStageRepayInterest(repayStagePlan.getStageRepayInterest());
                            sp.setStageRepayPrinciple(repayStagePlan.getStageRepayPrinciple());
                            sp.setStageRepayPenalty(repayStagePlan.getStageRepayPenalty());

                            sp.setRepaidTotalAmt(repayStagePlan.getRepaidTotalAmt());
                            sp.setRepaidInterest(repayStagePlan.getRepaidInterest());
                            sp.setRepaidPrinciple(repayStagePlan.getRepaidPrinciple());
                            sp.setRepaidPenalty(repayStagePlan.getRepaidPenalty());

                            sp.setStageStatus(repayStagePlan.getStageStatus());
                            sp.setRepaidTime(repayStagePlan.getRepaidTime());

                        }
                    }
                    log.info("批扣走配置更新明细数据：{}", JSONObject.toJSONString(repayStagePlanList));

                }
            }
        }
    }


    private RepayApplySubmitReq buildSubmitReq(String bizSerial, StageOrder stageOrder, RepayResult result) {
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
                .requestSource("ZYFRCHANNEL")
                .build();
        log.info("批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
        return req;
    }

    private Integer getRelRepayAmt(RepayResult result) {
        return result.getRepayStagePlanList().stream().filter(plan -> result.getPlanNos().contains(plan.getStageNo())).mapToInt(RepayResult.RepayStagePlan::getStageRepayAmount).sum();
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

        if (result.getRepayExts().get("loanSts").equals("SETL") && stageOrder.getTotalStage().intValue() > startStageNo) {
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

    private List<RepayApplySubmitReq.PayItem> buildPayItemList(RepayResult result) {
        //.payType(PayType.ZHONGYUAN_PAY)
        return Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
                .payInstrumentNo(getInstrumentNo(result))
                .payType(PayType.ZHONGYUAN_PAY)
                .payAmount(result.getRepayAmount().intValue())
                .build());
    }

    private String getInstrumentNo(RepayResult result) {
        return new StringBuffer().append(result.getBank()).append(SPLIT_SYMBOL).append(result.getRepayNo()).toString();
    }

    private Map<String, String> buildRepayInfoMap(StageOrder stageOrder, RepayResult result, List<StagePlan> stagePlans) {
        Map<String, String> extInfoMap = new HashMap<>();
        List<StagePlanRepayComponent> components = new ArrayList<>();
        for (RepayResult.RepayStagePlan plan : result.getRepayStagePlanList()) {
            RepayComponentInfo principal = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.PRINCIPAL).repayAmount(plan.getStageRepayPrinciple()).totalAmount(plan.getRepaidPrinciple() != null ? plan.getRepaidPrinciple().intValue() : 0).build();
            RepayComponentInfo fee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.FEE).repayAmount(plan.getStageRepayInterest()).totalAmount(plan.getRepaidInterest() != null ? plan.getRepaidInterest().intValue() : 0).build();
            RepayComponentInfo interest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.INTEREST).repayAmount(plan.getStageRepayPenalty()).totalAmount(plan.getRepaidPenalty() != null ? plan.getRepaidPenalty().intValue() : 0).build();
            RepayComponentInfo compoundInterest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.COMPOUND_INTEREST).repayAmount(0).totalAmount(0).build();
            RepayComponentInfo warrantyFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.WARRANTY_FEE).repayAmount(0).totalAmount(0).build();
            RepayComponentInfo amount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.AMOUNT).repayAmount(plan.getStageRepayAmount()).totalAmount(plan.getRepaidTotalAmt() != null ? plan.getRepaidTotalAmt().intValue() : 0).build();
            components.add(StagePlanRepayComponent.builder()
                    .stageNo(plan.getStageNo())
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, amount))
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
        return extInfoMap;
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
