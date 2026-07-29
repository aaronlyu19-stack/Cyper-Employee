package cn.caijiajia.fundcore.service.pipeline.v2.repay.haiercfc;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.BatchDeductProcessControlService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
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


/**
 * Created by huangshimin on 2021-08-03.
 */
@Slf4j
@Service
public class HaiercfcBatchDeductProcess extends AutoNameProcess<RepayResult> {

    private static final String REAL_PRINCIPAL = "realPrincipal";
    private static final String REAL_INTEREST = "realInterest";
    private static final String REAL_DAMAGEFEE = "realDamageFee";
    private static final String REAL_FEE = "realFee";
    private static final String REAL_REPAY_AMOUNT = "realRepayAmt";

    private static final String SHD_PRINCIPAL = "shdPrincipal";
    private static final String SHD_INTEREST = "shdInterest";
    private static final String SHD_DAMAGEFEE = "shdDamageFee";
    private static final String SHD_FEE = "shdFee";
    private static final String SHD_REPAY_AMOUNT = "shdRepayAmt";

    private static final String PAID_AMOUNT = "paidAmount";

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private Configs configs;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;
    @Autowired
    private BatchDeductProcessControlService processControlService;
    @Autowired
    private BankDockingProducer bankDockingProducer;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayResult> processContext, RepayResult result) {

        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());
        result.setBank(order.getFund());
        result.setOrderNo(order.getStageOrderNo());

        TransLog transLog = transLogService.selectByPrimaryKey(result.getRepayNo());

        String bizSerial = transLog.getBizSerial();
        // 如果第一次推送失败，需要二次推送re更改流水号
        Integer executionHandledTimes = processContext.getBizKey().startsWith("PF") ? bfFlowService.getExecutionHandledTimes(getName(), processContext.getFacts()) : processContext.getProcessInfo().getHandledTimes();

        if (executionHandledTimes > 0 && StatusEnum.UNKNOWN.name().equals(transLog.getResult())) {
            bizSerial = BankEnum.HAIERCFC.name() + "_" + UuidUtils.getUuid();
        }

        List<RepayPlanStoreResult.RepayPlan> fundPlans = new ArrayList<>();


        RepayPlanStoreResult repayPlanStoreResult = getRepayPlanStoreResult(order);
        if (!StatusEnum.SUCCESS.equals(repayPlanStoreResult.getStatus()) || CollectionUtils.isEmpty(repayPlanStoreResult.getPlans())) {
            log.warn("{}查询资方还款计划出错", order.getStageOrderNo());
            return createPausedProcessResult("查询资方还款计划异常，等待重试");
        }

        // 针对部分还款异常的订单进行修复
        boolean fixStagePlanFlag = result.getRepayExts().get("fixRepayFlag") != null && Boolean.valueOf(result.getRepayExts().get("fixRepayFlag"));
        if (fixStagePlanFlag) {
            String configKey = new StringBuilder(order.getFund()).append("#").append(order.getStageOrderNo()).append("#").append(transLog.getBeginStage()).toString();
            fundPlans.addAll(buildFixRepayInfo(configKey, transLog.getBeginStage()));
        } else {

            repayPlanStoreResult.getPlans().sort(Comparator.comparingInt(RepayPlanStoreResult.RepayPlan::getStageNo));

            String msgTyp = result.getRepayExts().get("msgTyp");

            // 09: 批扣，如果是批扣，直接拿批扣返回的本金、利息、罚息进行re入账，不用查询还款计划
            if ("09".equals(msgTyp)) {
                fundPlans.addAll(buildBatchCallBackParam(result, order, repayPlanStoreResult));
            } else {
                buildQueryFundPlanParam(result, fundPlans, order, repayPlanStoreResult);
            }
        }

        StatusEnum statusResult = processControlService.checkProcessResult(result);

        if(StatusEnum.SUCCESS.equals(statusResult)){
            repaySuccessHandle(result, bizSerial, order, transLog, fundPlans, repayPlanStoreResult, fixStagePlanFlag);
            return createSuccessProcessResult();
        }
        if (Objects.equals(statusResult, StatusEnum.UNKNOWN)) {
            return createPausedProcessResult("批扣通知消息发送后，等待核心入账通知");
        }
        if (Objects.equals(statusResult, StatusEnum.FAILED)) {
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }

        RepayApplySubmitReq applySubmitReq = buildSubmitReq(bizSerial, order, result, fundPlans);
        try {
            bankDockingProducer.sendBatchDeductNotify(applySubmitReq);
            processControlService.updateInitToUnknown(result);
            processControlService.setWaitTime(result);
        } catch (Exception e) {
            log.warn("海尔调用RE入账异常", e);
        }
//        log.info("海尔{}批扣调用Re返回结果:{}", order.getStageOrderNo(), JSONObject.toJSONString(repayApplySubmitResp));

//        if (repayApplySubmitResp != null && (repayApplySubmitResp.getStatus().isSuccess() || repayApplySubmitResp.getStatus().isProcessing())) {
            // 如果资方状态为结清，就更新分期表的状态
//           repaySuccessHandle(result, bizSerial, order, transLog, fundPlans, repayPlanStoreResult, fixStagePlanFlag);

//           return createSuccessProcessResult();
//        }

        return createPausedProcessResult("处理中，等待重试");
    }

    private void repaySuccessHandle(RepayResult result, String bizSerial, StageOrder order, TransLog transLog, List<RepayPlanStoreResult.RepayPlan> fundPlans, RepayPlanStoreResult repayPlanStoreResult, boolean fixStagePlanFlag) {
        List<Integer> stageNos = Lists.transform(fundPlans, RepayPlanStoreResult.RepayPlan::getStageNo);

        // 成功更新translog状态
        updateTransLog2(transLog, bizSerial, StatusEnum.SUCCESS.name(), stageNos, fundPlans.stream().mapToInt(RepayPlanStoreResult.RepayPlan::getPaidAmount).sum());


        if (!fixStagePlanFlag) {
            fundPlans.forEach(plan -> updatePlan(repayPlanStoreResult.getPlans().get(plan.getStageNo() - 1), order, result.getRepayNo(), transLog));
        }

        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(order.getFund())
                .stageNoList(stageNos)
                .orderNo(order.getStageOrderNo())
                .uid(order.getUid())
                .bizSerial(bizSerial)
                .bizSupport(BizSupportEnum.BATCH_DEDUCT_NOTIFY)
                .loanNo(order.getLoanReceiptNo())
                .assetId(order.getAssetId())
                .build();
        clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());


    }

    /**
     * 构造批扣回调的金额成分
     *
     * @param result
     * @param order
     * @return
     */
    public List<RepayPlanStoreResult.RepayPlan> buildBatchCallBackParam(RepayResult result, StageOrder order, RepayPlanStoreResult repayPlanStoreResult) {
        List<RepayPlanStoreResult.RepayPlan> fundPlans = new ArrayList<>();

        for (RepayResult.RepayStagePlan repayStagePlan : result.getRepayStagePlanList()) {

            StagePlan localPlan = stagePlanService.getStagePlan(order.getStageOrderNo(), repayStagePlan.getStageNo());
            // 应还金额取资方返回的金额
            RepayPlanStoreResult.RepayPlan repayPlan = queryFundPlanByStageNo(repayPlanStoreResult, localPlan);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put(REAL_PRINCIPAL, repayStagePlan.getRepaidPrinciple().intValue());
            jsonObject.put(REAL_INTEREST, repayStagePlan.getRepaidInterest().intValue());
            jsonObject.put(REAL_FEE, repayStagePlan.getRepaidFee().intValue());
            jsonObject.put(REAL_DAMAGEFEE, repayStagePlan.getRepaidPenalty().intValue());
            jsonObject.put(REAL_REPAY_AMOUNT, repayStagePlan.getRepaidTotalAmt().intValue());
            jsonObject.put(SHD_PRINCIPAL, repayPlan.getPrincipal());
            jsonObject.put(SHD_INTEREST, repayPlan.getInterest());
            jsonObject.put(SHD_FEE, repayPlan.getFee());
            jsonObject.put(SHD_DAMAGEFEE, repayPlan.getDamageFee());
            jsonObject.put(SHD_REPAY_AMOUNT, repayPlan.getTotalAmount());
            jsonObject.put(PAID_AMOUNT, repayStagePlan.getRepaidTotalAmt().intValue());
            fundPlans.add(buildRepayPlan(jsonObject, repayStagePlan.getStageNo(), repayPlan));
        }
        return fundPlans;
    }

    /**
     *  构造RepayPlan
     * @param jsonObject
     * @param stageNo
     * @param fundPlan
     * @return
     */
    private RepayPlanStoreResult.RepayPlan buildRepayPlan(JSONObject jsonObject, Integer stageNo, RepayPlanStoreResult.RepayPlan fundPlan) {
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        List<BankStagePlanBo.BalanceItem> realComponents = Lists.newArrayList(BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.PRINCIPAL.name())
                        .amount(jsonObject.getInteger(REAL_PRINCIPAL))
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.FEE.name())
                        .amount(jsonObject.getInteger(REAL_INTEREST))
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.WARRANTY_FEE.name())
                        .amount(0)
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.INTEREST.name())
                        .amount(jsonObject.getInteger(REAL_DAMAGEFEE))
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.COMPOUND_INTEREST.name())
                        .amount(0)
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.EARLY_SETTLE_FEE.name())
                        .amount(jsonObject.getInteger(REAL_FEE))
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.AMOUNT.name())
                        .amount(jsonObject.getInteger(REAL_REPAY_AMOUNT))
                        .build());

        List<BankStagePlanBo.BalanceItem> components = Lists.newArrayList(BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.PRINCIPAL.name())
                        .amount(jsonObject.getInteger(SHD_PRINCIPAL))
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.FEE.name())
                        .amount(jsonObject.getInteger(SHD_INTEREST))
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.WARRANTY_FEE.name())
                        .amount(0)
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.INTEREST.name())
                        .amount(jsonObject.getInteger(SHD_DAMAGEFEE))
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.COMPOUND_INTEREST.name())
                        .amount(0)
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.EARLY_SETTLE_FEE.name())
                        .amount(jsonObject.getInteger(SHD_FEE))
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.AMOUNT.name())
                        .amount(jsonObject.getInteger(SHD_REPAY_AMOUNT))
                        .build());

        repayPlan.setComponents(components);

        repayPlan.setRealComponents(realComponents);

        repayPlan.setPrincipal(jsonObject.getInteger(SHD_PRINCIPAL));

        repayPlan.setInterest(jsonObject.getInteger(SHD_INTEREST));

        repayPlan.setFee(jsonObject.getInteger(SHD_FEE));

        repayPlan.setDamageFee(jsonObject.getInteger(SHD_DAMAGEFEE));

        repayPlan.setTotalAmount(jsonObject.getInteger(SHD_REPAY_AMOUNT));

        repayPlan.setStageNo(stageNo);

        repayPlan.setPaidAmount(jsonObject.getInteger(PAID_AMOUNT));

        repayPlan.setCurrentStatus(fundPlan.getCurrentStatus());

        repayPlan.setRepaySuccessDate(fundPlan.getRepaySuccessDate() != null ? fundPlan.getRepaySuccessDate() : new Date());

        repayPlan.setRepayDate(fundPlan.getRepayDate());

        repayPlan.setTotalStage(fundPlan.getTotalStage());
        return repayPlan;
    }

    private void buildQueryFundPlanParam(RepayResult result, List<RepayPlanStoreResult.RepayPlan> fundPlans, StageOrder order, RepayPlanStoreResult repayPlanStoreResult) {

        // 不是结清，单期还款调用资方的主动还款结果查询接口
        if (!"FS".equals(result.getRepayExts().get("setlMode")) && result.getRepayStagePlanList().size() == 1) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("repayApplyNo", result.getRepayNo());
            RepayResult repayResult = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.REPAY_QUERY, jsonObject.toJSONString(), RepayResult.class);

            fundPlans.addAll(buildBatchCallBackParam(repayResult, order, repayPlanStoreResult));
        } else {

            List<StagePlan> localPlans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());

            List<Integer> integers = Lists.transform(result.getRepayStagePlanList(), RepayResult.RepayStagePlan::getStageNo);
            fundPlans.addAll(repayPlanStoreResult.getPlans().stream()
                    .filter(fundPlan -> integers.contains(fundPlan.getStageNo()) && !BankPlanStatusEnum.PAY_OFF.name().equals(localPlans.get(fundPlan.getStageNo() - 1).getFundStatus())).collect(toList()));

            int repayAmt = fundPlans.stream().mapToInt(RepayPlanStoreResult.RepayPlan::getPaidAmount).sum();

            result.setRepayAmount(Long.valueOf(String.valueOf(repayAmt)));
        }
    }

    private void updateTransLog2(TransLog transLog, String serialNo, String status, List<Integer> stageNos, Integer amount) {
        TransLog updateLog = new TransLog();
        updateLog.setTransSerial(transLog.getTransSerial());
        updateLog.setResult(status);
//        updateLog.setBizSerial(serialNo);
        if (CollectionUtils.isNotEmpty(stageNos)) {
            updateLog.setBeginStage(Collections.min(stageNos));
            updateLog.setEndStage(Collections.max(stageNos));
        }
        updateLog.setAmount(amount);
        transLogService.updateByPrimaryKeySelective(updateLog);

    }

    private void updatePlan(RepayPlanStoreResult.RepayPlan fundPlan, StageOrder order, String repayNo, TransLog transLog) {
        StagePlan updatePlan = new StagePlan();
        if (BankPlanStatusEnum.PAY_OFF.equals(fundPlan.getCurrentStatus())) {
            updatePlan.setHbStatus(BankPlanStatusEnum.PAY_OFF.name());
            updatePlan.setFundStatus(BankPlanStatusEnum.PAY_OFF.name());
            updatePlan.setHbRepaidTime(fundPlan.getRepaySuccessDate());
            updatePlan.setFundRepaidTime(fundPlan.getRepaySuccessDate());
            if (fundPlan.getStageNo().equals(order.getTotalStage())) {
                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(order.getId());
                updateOrder.setHbStatus(BankPlanStatusEnum.PAY_OFF.name());
                updateOrder.setFundStatus(BankPlanStatusEnum.PAY_OFF.name());
                updateOrder.setFundRepayTime(fundPlan.getRepaySuccessDate());
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
            BankStagePlanBo bankStagePlanBo = new BankStagePlanBo();
            bankStagePlanBo.setComponents(fundPlan.getComponents());
            bankStagePlanBo.setRealComponents(fundPlan.getRealComponents());
            updatePlan.setExtraParam(JSONObject.toJSONString(bankStagePlanBo));
        }

        // 每次拿资方还款计划查询返回的真实还款总金额覆盖本地的。有可能部分还款，金额不可以拿本次还款金额，需要累计的金额
        List<BankStagePlanBo.BalanceItem> realComponents = fundPlan.getRealComponents();
        Integer damageFee = realComponents.stream().filter(item -> ComponentsEnum.INTEREST.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

        Integer fee = realComponents.stream().filter(item -> ComponentsEnum.EARLY_SETTLE_FEE.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

        Integer actualAmount = realComponents.stream().filter(item -> ComponentsEnum.AMOUNT.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

//        Integer realPrincipal = realComponents.stream().filter(item -> ComponentsEnum.PRINCIPAL.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();
//        Integer realInterest = realComponents.stream().filter(item -> ComponentsEnum.FEE.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

        updatePlan.setDamageFee(damageFee);
        updatePlan.setFee(fee);
        updatePlan.setActualAmount(actualAmount);
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo())
                .andStageNoEqualTo(fundPlan.getStageNo())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanService.updateStagePlanSelective(updatePlan, stagePlanExample);
    }

    private RepayApplySubmitReq buildSubmitReq(String bizSerial, StageOrder order, RepayResult result, List<RepayPlanStoreResult.RepayPlan> fundPlans) {
        RepayApplySubmitReq req = RepayApplySubmitReq.builder()
                .uid(order.getUid())
                .bizSerial(bizSerial)
                .repayAmount(result.getRepayAmount().intValue())
                .repayType(RepayType.BY_STAGE_PLAN)
                .payItemList(buildPayItemList(result))
                .stagePlanItemList(buildStagePlanItemList(order, fundPlans))
                .repayWay(RepayWay.AUTO_DEDUCT)
                .extInfoMap(buildRepayInfoMap(order, fundPlans, result))
                .requestSource("HAIERFRCHANNEL")
                .build();
        log.info("海尔批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
        return req;
    }

    /**
     * repayAmount：为本次实际还款金额
     * totalAmount：为应还金额
     * 目前没有部分还款场景，所以只要分期结清了，repayAmount = totalAmout
     *
     * @param order
     * @param fundPlans
     * @return
     */
    private Map<String, String> buildRepayInfoMap(StageOrder order, List<RepayPlanStoreResult.RepayPlan> fundPlans, RepayResult result) {
        Map<String, String> extInfoMap = new HashMap<>(1);
        List<StagePlanRepayComponent> components = new ArrayList<>();

        boolean isSettle = "FS".equals(result.getRepayExts().get("setlMode")) && "05".equals(result.getRepayExts().get("msgTyp"));

        for (RepayPlanStoreResult.RepayPlan fundPlan : fundPlans) {
            List<BankStagePlanBo.BalanceItem> realComponents = fundPlan.getRealComponents();

            // 本金
            Optional<BankStagePlanBo.BalanceItem> realPrincipal = realComponents.stream().filter(item -> ComponentsEnum.PRINCIPAL.name().equals(item.getType())).findFirst();
            Integer repayPrincipal = realPrincipal.isPresent() ? realPrincipal.get().getAmount() : 0;
            RepayComponentInfo principal = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.PRINCIPAL)
                    .repayAmount(repayPrincipal)
                    .totalAmount(isSettle ? repayPrincipal : fundPlan.getPrincipal()).build();

            // 利息
            Optional<BankStagePlanBo.BalanceItem> realFee = realComponents.stream().filter(item -> ComponentsEnum.FEE.name().equals(item.getType())).findFirst();
            Integer repayFee = realFee.isPresent() ? realFee.get().getAmount() : 0;
            RepayComponentInfo fee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.FEE)
                    .repayAmount(repayFee)
                    .totalAmount(isSettle ? repayFee : fundPlan.getInterest()).build();

            // 罚息
            Optional<BankStagePlanBo.BalanceItem> realPenaltyFee = realComponents.stream().filter(item -> ComponentsEnum.INTEREST.name().equals(item.getType())).findFirst();
            Integer repayPenaltyFee = realPenaltyFee.isPresent() ? realPenaltyFee.get().getAmount() : 0;
            RepayComponentInfo interest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.INTEREST)
                    .repayAmount(repayPenaltyFee)
                    .totalAmount(isSettle ? repayPenaltyFee : fundPlan.getDamageFee()).build();

            // 总额
            Optional<BankStagePlanBo.BalanceItem> realAmount = realComponents.stream().filter(item -> ComponentsEnum.AMOUNT.name().equals(item.getType())).findFirst();
            Integer repayAmount = realAmount.isPresent() ? realAmount.get().getAmount() : 0;
            RepayComponentInfo amount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.AMOUNT)
                    .repayAmount(repayAmount)
                    .totalAmount(isSettle ? repayAmount : fundPlan.getTotalAmount()).build();

            // 提前结清手续费
            Optional<BankStagePlanBo.BalanceItem> realEarlySettleFee = realComponents.stream().filter(item -> ComponentsEnum.EARLY_SETTLE_FEE.name().equals(item.getType())).findFirst();
            Integer repayEarlySettleFee = realEarlySettleFee.isPresent() ? realEarlySettleFee.get().getAmount() : 0;
            RepayComponentInfo earlySettleFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.EARLY_SETTLE_FEE)
                    .repayAmount(repayEarlySettleFee)
                    .totalAmount(isSettle ? repayEarlySettleFee : fundPlan.getFee()).build();


            RepayComponentInfo compoundInterest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.COMPOUND_INTEREST).repayAmount(0).totalAmount(0).build();
            RepayComponentInfo warrantyFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.WARRANTY_FEE).repayAmount(0).totalAmount(0).build();
            RepayComponentInfo leftAmount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.LATE_FEE).repayAmount(0).totalAmount(0).build();


            components.add(StagePlanRepayComponent.builder()
                    .stageNo(fundPlan.getStageNo())
                    .stageOrderNo(order.getStageOrderNo())
                    .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, amount, earlySettleFee, leftAmount))
                    .build());
        }
        if (result.getRepayExts().containsKey("repayTime")){
            extInfoMap.put("dockingIncomeDate", DateUtils.stringToString(result.getRepayExts().get("repayTime"),"yyyy-MM-dd HH:mm:ss"));
        }
        extInfoMap.put("stagePlanComponentList", JSONObject.toJSONString(components));
        return extInfoMap;
    }

    private List<RepayApplySubmitReq.StagePlanItem> buildStagePlanItemList(StageOrder order, List<RepayPlanStoreResult.RepayPlan> fundPlans) {
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (RepayPlanStoreResult.RepayPlan fundPlan : fundPlans) {
            stagePlanItems.add(RepayApplySubmitReq.StagePlanItem.builder()
                    .stageOrderNo(order.getStageOrderNo())
                    .orderNo(order.getStageOrderNo())
                    .amount(fundPlan.getPaidAmount())
                    .stageNo(fundPlan.getStageNo())
                    .stagePlanNo(getStagePlanNo(order.getStageOrderNo(), fundPlan.getStageNo()))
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
                .payInstrumentNo(covertInstrumentNo(result.getRepayNo()))
                .payType(PayType.HAIER_PAY)
                .payAmount(result.getRepayAmount().intValue())
                .build());
    }

    /**
     * 转换流水号，加一个bank前置
     *
     * @param repayNo
     * @return
     */
    private String covertInstrumentNo(String repayNo) {
        return new StringBuilder(BankEnum.HAIERCFC.name()).append("_").append(repayNo).toString();
    }

    private RepayPlanStoreResult getRepayPlanStoreResult(StageOrder stageOrder) {
        try {
            JSONObject dataJson = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.DATA, dataJson);
            reqJson.put(GwParamKeyConstant.TOTAL_STAGE, stageOrder.getTotalStage());
            reqJson.put(GwParamKeyConstant.ORDER_NO, stageOrder.getStageOrderNo());
            reqJson.put(GwParamKeyConstant.FUND_ORDER_NO, stageOrder.getLoanReceiptNo());
            RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY, JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            if (repayPlanStoreResult != null && repayPlanStoreResult.getStatus() == StatusEnum.SUCCESS && CollectionUtils.isNotEmpty(repayPlanStoreResult.getPlans())) {
                return repayPlanStoreResult;
            }
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo());
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }

    /**
     *  根据本地的其次，过滤出资方还款计划对应的其次
     * @param repayPlanStoreResult
     * @param localPlan
     * @return
     */
    public RepayPlanStoreResult.RepayPlan queryFundPlanByStageNo(RepayPlanStoreResult repayPlanStoreResult, StagePlan localPlan) {
        RepayPlanStoreResult.RepayPlan fundPlan = new RepayPlanStoreResult.RepayPlan();
        Optional<RepayPlanStoreResult.RepayPlan> fundRepayPlan = repayPlanStoreResult.getPlans().stream().filter(plan ->
                plan.getStageNo().equals(localPlan.getStageNo()))
                .findFirst();
        if (fundRepayPlan.isPresent()) {
            fundPlan = fundRepayPlan.get();
        }
        return fundPlan;
    }

    /**
     * 海尔部分还款修复使用
     *
     * @param configKey
     * @param stageNo
     */
    public List<RepayPlanStoreResult.RepayPlan> buildFixRepayInfo(String configKey, Integer stageNo) {
        Map<String, Object> map = configs.getBankProperties().get(configKey);
        JSONObject jsonObject = new JSONObject();

        jsonObject.put(REAL_PRINCIPAL, map.get("principal"));
        jsonObject.put(REAL_INTEREST, map.get("interest"));
        jsonObject.put(REAL_FEE, map.get("fee"));
        jsonObject.put(REAL_DAMAGEFEE, map.get("damageFee"));
        jsonObject.put(REAL_REPAY_AMOUNT, map.get("amount"));
        jsonObject.put(SHD_PRINCIPAL, map.get("shdPrincipal"));
        jsonObject.put(SHD_INTEREST, map.get("shdInterest"));
        jsonObject.put(SHD_FEE, map.get("shdFee"));
        jsonObject.put(SHD_DAMAGEFEE, map.get("shdDamageFee"));
        jsonObject.put(SHD_REPAY_AMOUNT, map.get("shdTotalAmount"));
        jsonObject.put(PAID_AMOUNT, map.get("paidAmount"));

        RepayPlanStoreResult.RepayPlan repayPlan = buildRepayPlan(jsonObject, stageNo, new RepayPlanStoreResult.RepayPlan());

        return Lists.newArrayList(repayPlan);
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
