package cn.caijiajia.fundcore.service.pipeline.v2.repay.zafr;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.zafr.ZafrRepayLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.BatchDeductProcessControlService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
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

@Slf4j
@Service
public class ZafrBatchDeductProcess extends AutoNameProcess<RepayTransBo> {
    private static List<String> repayTypeList = Lists.newArrayList("REPAY", "OFFLINE_REPAY", "BATCH_DEDUCT");
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ZafrRepayLogService zafrRepayLogService;
    @Autowired
    private BatchDeductProcessControlService processControlService;
    @Autowired
    private BankDockingProducer bankDockingProducer;

    public static final String SPLIT_SYMBOL = "-";

    public static final String REPET_APPLY_CODE = "10001";

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult repayResult = repayTransBo.getRepayResult();

            if (checkAmt(repayResult)) {
                log.info("众安批扣金额校验失败result：{}", JSONObject.toJSONString(repayResult));
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.PROCESS);
                return createPausedProcessResult("处理中..");
            }

            String bizSerial = UUID.randomUUID().toString();
            StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(repayResult.getTransSerial());
           /* RepayApplySubmitResp repayApplySubmitResp = repayEngineFeignClient.repayApply(applySubmitReq);
            log.info("众安批扣通知调用repayEngine.repayApply返回结果：{}", JSONObject.toJSONString(repayApplySubmitResp));
            if (repayApplySubmitResp.getStatus().isSuccess() || repayApplySubmitResp.getStatus().isProcessing()) {
                //更新记录
                zafrRepayLogService.updateTransLogByDeduct(repayResult, stageOrder, bizSerial, getInstrumentNo(repayResult));
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
                return createSuccessProcessResult();
            } else if (REPET_APPLY_CODE.equals(repayApplySubmitResp.getCode())) {
                log.info("众安批扣通知无需重复提交:{}", repayResult.getRepayNo());
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }*/
            StatusEnum statusResult = processControlService.checkProcessResult(repayResult);
            if (StatusEnum.SUCCESS.equals(statusResult)) {
                zafrRepayLogService.updateTransLogByDeduct(repayResult, stageOrder, bizSerial, getInstrumentNo(repayResult));
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
                return createSuccessProcessResult();
            }
            if (Objects.equals(statusResult, StatusEnum.UNKNOWN)) {
                return createPausedProcessResult("批扣通知消息发送后，等待核心入账通知");
            }
            if (Objects.equals(statusResult, StatusEnum.FAILED)) {
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            RepayApplySubmitReq applySubmitReq = buildSubmitReq(bizSerial, stageOrder, repayResult);
            bankDockingProducer.sendBatchDeductNotify(applySubmitReq);
            processControlService.updateInitToUnknown(repayResult);
            processControlService.setWaitTime(repayResult);


        } catch (Exception e) {
            log.warn(String.format("zafr批扣信息%s通知异常", repayTransBo.getOrderNo()), e);
        }
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.PROCESS);
        return createPausedProcessResult("处理中..");
    }

    private boolean checkAmt(RepayResult result) {
        Integer totalRelRepayAmt = getRelRepayAmt(result);
        if (result.getRepayAmount().intValue() != totalRelRepayAmt) {
            log.info("众安批扣实还金额校验失败repayNo：{},repayAmount:{},totalRelRepayAmt:{}", result.getRepayNo(), result.getRepayAmount().intValue(), totalRelRepayAmt);
            return true;
        }

        if (CollectionUtils.isNotEmpty(result.getRepayStagePlanList())) {
            for (RepayResult.RepayStagePlan stagePlan : result.getRepayStagePlanList()) {
                int totolRepaidAmt = stagePlan.getRepaidPrinciple().intValue() + stagePlan.getRepaidInterest().intValue() + stagePlan.getRepaidPenalty().intValue() + stagePlan.getPremium().intValue() + stagePlan.getRepaidFee().intValue();
                if (totolRepaidAmt != stagePlan.getRepaidTotalAmt().intValue()) {
                    log.info("众安批扣应还金额校验失败repayNo：{},repaidTotalAmt:{},totolRepaidAmt:{}", result.getRepayNo(), stagePlan.getRepaidTotalAmt().intValue(), totolRepaidAmt);
                    return true;
                }

            }
        }
        return false;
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
                .extInfoMap(buildRepayInfoMap(stageOrder, result))
                .requestSource("ZAFRCHANNEL")
                .build();
        log.info("zafr批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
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
        return stagePlanItems;
    }

    private String getStagePlanNo(String stageOrderNo, Integer stageNo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan != null) {
            return stagePlan.getStagePlanNo();
        }
        return null;
    }

    private List<RepayApplySubmitReq.PayItem> buildPayItemList(RepayResult result) {
        return Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
                .payInstrumentNo(getInstrumentNo(result))
                .payType(PayType.ZA_PAY)
                .payAmount(result.getRepayAmount().intValue())
                .build());
    }

    private String getInstrumentNo(RepayResult result) {
        return new StringBuffer().append(BankEnum.ZAFR.name()).append(SPLIT_SYMBOL).append(result.getRepayNo()).toString();
    }

    private Map<String, String> buildRepayInfoMap(StageOrder stageOrder, RepayResult result) {
        Map<String, String> extInfoMap = new HashMap<>();
        List<StagePlanRepayComponent> components = new ArrayList<>();
        int planCount = result.getRepayStagePlanList().size();
        for (RepayResult.RepayStagePlan plan : result.getRepayStagePlanList()) {
            RepayComponentInfo principal = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.PRINCIPAL).repayAmount(plan.getStageRepayPrinciple()).totalAmount(plan.getRepaidPrinciple() != null ? plan.getRepaidPrinciple().intValue() : 0).build();
            RepayComponentInfo fee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.FEE).repayAmount(plan.getStageRepayInterest()).totalAmount(plan.getRepaidInterest() != null ? plan.getRepaidInterest().intValue() : 0).build();
            RepayComponentInfo interest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.INTEREST).repayAmount(plan.getStageRepayPenalty()).totalAmount(plan.getRepaidPenalty() != null ? plan.getRepaidPenalty().intValue() : 0).build();
            RepayComponentInfo compoundInterest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.COMPOUND_INTEREST).repayAmount(0).totalAmount(0).build();
            RepayComponentInfo warrantyFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.WARRANTY_FEE).repayAmount(plan.getStagePremium()).totalAmount(plan.getPremium() != null ? plan.getPremium().intValue() : 0).build();
            RepayComponentInfo settleFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.EARLY_SETTLE_FEE).repayAmount(plan.getStageRepayFee()).totalAmount(plan.getRepaidFee() != null ? plan.getRepaidFee().intValue() : 0).build();
            RepayComponentInfo amount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.AMOUNT).repayAmount(plan.getStageRepayAmount()).totalAmount(plan.getRepaidTotalAmt() != null ? plan.getRepaidTotalAmt().intValue() : 0).build();
            if (planCount > 1 || plan.getStageRepayAmount() >= plan.getRepaidTotalAmt().intValue()) {
                principal = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.PRINCIPAL).repayAmount(plan.getStageRepayPrinciple()).totalAmount(plan.getStageRepayPrinciple()).build();
                fee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.FEE).repayAmount(plan.getStageRepayInterest()).totalAmount(plan.getStageRepayInterest()).build();
                interest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.INTEREST).repayAmount(plan.getStageRepayPenalty()).totalAmount(plan.getStageRepayPenalty()).build();
                compoundInterest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.COMPOUND_INTEREST).repayAmount(0).totalAmount(0).build();
                warrantyFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.WARRANTY_FEE).repayAmount(plan.getStagePremium()).totalAmount(plan.getStagePremium()).build();
                settleFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.EARLY_SETTLE_FEE).repayAmount(plan.getStageRepayFee()).totalAmount(plan.getStageRepayFee()).build();
                amount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.AMOUNT).repayAmount(plan.getStageRepayAmount()).totalAmount(plan.getStageRepayAmount()).build();
            }
            components.add(StagePlanRepayComponent.builder()
                    .stageNo(plan.getStageNo())
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, settleFee, amount))
                    .build());
        }
        extInfoMap.put("stagePlanComponentList", JSONObject.toJSONString(components));
        if (result.getRepayTime() != null) {
            extInfoMap.put("dockingIncomeDate", DateUtils.dateToString(result.getRepayTime(), "yyyy-MM-dd HH:mm:ss"));
        }
        return extInfoMap;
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
        return false;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
