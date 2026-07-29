package cn.caijiajia.accountingoperation.service.pipeline.offlinerepay;

import cn.caijiajia.accountingoperation.bo.OfflineRepayWorkOrderExtendBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.RepayResultBo;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author LiLinZhi
 * @date 2018-02-11 下午3:26
 */
@Slf4j
@Component
public class FoticRepayWorkOrderProcess extends AbstractPipelineProcess {

    @Autowired
    private DefaultOfflineIncomeProcess defaultOfflineIncomeProcess;

    @Autowired
    private QueryFoticOfflineRepayProcess queryFoticOfflineRepayProcess;

    @Autowired
    private PipelineService pipelineService;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private CommonService commonService;
    @Autowired
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        String workOrderNo = parameterMap.getPipelineTask().getSerial();
        log.info("FoticRepayWorkOrderProcess process {}",workOrderNo);
        @SuppressWarnings({"fb-contrib:OC_OVERZEALOUS_CASTING"}) // 忽略多条指定规则
        List<String> foticStagePlanNos = (ArrayList<String>) parameterMap.getResultParam();
        Preconditions.checkArgument(foticStagePlanNos.size() > 0, String.format("Call FoticRepayWorkOrderProcess Error, %s", workOrderNo));


        OfflineRepayWorkOrderWithBLOBs order = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
        if(offlineRepayWorkOrderService.isCallReAndEarlyRepay(order)){
            //走re并且提前结清的才走新通知docking
            return processNew(order, parameterMap);
        }else{
            return processOld(order,parameterMap);
        }
    }

    private ProcessResult processNew(OfflineRepayWorkOrderWithBLOBs order,ProcessParameter parameterMap){
        log.info("走新逻辑通知docking,工单号：{}",order.getWorkOrderNo());
        //目前提前结清的都只能是单订单 docking是支持单订单多分期的
        String workOrderNo = order.getWorkOrderNo();
        List<OfflineRepayOrderInfoBo> infos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrderNo);
        Map<String, OfflineRepayOrderInfoBo> map = infos.stream()
                .collect(Collectors.toMap(it -> it.getStagePlanNo(), Function.identity()));
        //强制使用自己的订单 query会剔除
        List<String> foticStagePlanNos = infos.stream().map(it->it.getStagePlanNo()).collect(Collectors.toList());
        String[] nos = foticStagePlanNos.stream().toArray(String[]::new);
        List<OfflineStagePlanResp> stagePlanResps = loanRpcService.getStagePlan(nos, false);
        Set<String> orders = stagePlanResps.stream().map(it -> it.getOrderNo()).collect(Collectors.toSet());
        Checker.checkArgument(CollectionUtils.size(orders) <= 1, "不支持多笔提前结清走新流程");

        String orderNo = stagePlanResps.get(0).getOrderNo();
//        StageOrderResp stageOrder = loanRpcService.getStageOrder(orderNo);
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(StageOrdersReq.builder().orderNo(Lists.newArrayList(orderNo)).includePlan(true).build());
        RepayReq foticOfflineRepayReq = buildFoticOfflineRepayReqNew(workOrderNo, stagePlanResps, stageOrdersResp);
        String bizSerial = foticOfflineRepayReq.getBizSerial();

        try {
            /*
             * 跳过通知bank步骤
             */
            if (commonService.checkPassNoticeBankPlanNo(Lists.newArrayList(stagePlanResps))) {
                return ProcessResult.builder()
                        .nextProcess(defaultOfflineIncomeProcess)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .build();
            }
            RepayResultBo repayResult = commonService.repay(foticOfflineRepayReq);

            if (TransResultStatus.SUCCESS.toString().equals(repayResult.getResult())) {
                return ProcessResult.builder()
                        .nextProcess(defaultOfflineIncomeProcess)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .build();

            } else if (TransResultStatus.FAILED.toString().equals(repayResult.getResult())) {
                pipelineService.checkFoticOfflineRepayExp(parameterMap);
                return ProcessResult.builder()
                        .nextProcess(this)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .resultParam(foticStagePlanNos)
                        .build();
            } else {
                return queryFoticOfflineRepayProcess(foticStagePlanNos, bizSerial, orderNo);
            }
        } catch (Exception e) {
            log.error("新流程通知资方异常,参数：{}", workOrderNo, e);
            return queryFoticOfflineRepayProcess(foticStagePlanNos, bizSerial, orderNo);
        }

    }

    private ProcessResult processOld(OfflineRepayWorkOrderWithBLOBs order,ProcessParameter parameterMap){
        log.info("走老逻辑通知docking,工单号：{}",order.getWorkOrderNo());
        String workOrderNo = order.getWorkOrderNo();
        @SuppressWarnings({"fb-contrib:OC_OVERZEALOUS_CASTING"}) // 忽略多条指定规则
        List<String> foticStagePlanNos = (ArrayList<String>) parameterMap.getResultParam();

        final String currentPlanNo = foticStagePlanNos.get(0);
        List<OfflineStagePlanResp> stagePlanResps = loanRpcService.getStagePlan(new String[]{currentPlanNo}, false);

        OfflineStagePlanResp offlineStagePlanResp = stagePlanResps.get(0);

        String orderNo = stagePlanResps.get(0).getOrderNo();
//        StageOrderResp stageOrder = loanRpcService.getStageOrder(orderNo);
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(StageOrdersReq.builder().orderNo(Lists.newArrayList(orderNo)).includePlan(true).build());

        RepayReq foticOfflineRepayReq = buildFoticOfflineRepayReq(workOrderNo, offlineStagePlanResp, stageOrdersResp);

        String bizSerial = foticOfflineRepayReq.getBizSerial();

        try {
            /*
             * 跳过通知bank步骤
             */
            if (commonService.checkPassNoticeBankPlanNo(Lists.newArrayList(offlineStagePlanResp))) {
                return ProcessResult.builder()
                        .nextProcess(defaultOfflineIncomeProcess)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .build();
            }
            RepayResultBo repayResult = commonService.repay(foticOfflineRepayReq);

            if (TransResultStatus.SUCCESS.toString().equals(repayResult.getResult())) {

                List<String> leftStagePlanNos = foticStagePlanNos.stream().filter(input -> !input.equals(currentPlanNo)).collect(Collectors.toList());

                if (CollectionUtils.isEmpty(leftStagePlanNos)) {
                    return ProcessResult.builder()
                            .nextProcess(defaultOfflineIncomeProcess)
                            .processExecStatus(PipelineExecStatus.DONE)
                            .build();
                } else {
                    return ProcessResult.builder()
                            .nextProcess(this)
                            .processExecStatus(PipelineExecStatus.DONE)
                            .resultParam(Lists.newArrayList(leftStagePlanNos))
                            .build();
                }
            } else if (TransResultStatus.FAILED.toString().equals(repayResult.getResult())) {
                pipelineService.checkFoticOfflineRepayExp(parameterMap);
                return ProcessResult.builder()
                        .nextProcess(this)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .resultParam(foticStagePlanNos)
                        .build();
            } else {
                return queryFoticOfflineRepayProcess(foticStagePlanNos, bizSerial, orderNo);
            }
        } catch (Exception e) {
            log.error("通知资方异常,参数：{}", workOrderNo, e);
            return queryFoticOfflineRepayProcess(foticStagePlanNos, bizSerial, orderNo);
        }
    }

    private ProcessResult queryFoticOfflineRepayProcess(List<String> foticStagePlanNos, String bizSerial, String stageOrderNo) {
        JSONObject resultParam = new JSONObject();
        resultParam.put("bizSerial", bizSerial);
        resultParam.put("foticStagePlanNos", foticStagePlanNos);
        resultParam.put("stageOrderNo", stageOrderNo);

        return ProcessResult.builder()
                .nextProcess(queryFoticOfflineRepayProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .resultParam(resultParam)
                .build();
    }

    @Override
    public String getName() {
        return "FoticRepayWorkOrderProcess";
    }

    private RepayReq buildFoticOfflineRepayReqNew(String offlineRepaySerial, List<OfflineStagePlanResp> stagePlanResps, StageOrdersResp stageOrdersResp) {
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        String bizSerial = UUID.randomUUID().toString();
        List<OfflineRepayOrderInfoBo> infoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(offlineRepaySerial);
        Map<String, OfflineStagePlanResp> map = stagePlanResps.stream().collect(Collectors.toMap(it -> it.getStagePlanNo(), Function.identity()));

        List<RepayReq.StagePlanBo> planBoList = new ArrayList<>();
        for(OfflineRepayOrderInfoBo infoBo : infoBos){
            String stagePlanNo = infoBo.getStagePlanNo();
            OfflineStagePlanResp stagePlan = map.get(stagePlanNo);
            List<OrdersInfo.PlanInfo> planInfos = ordersInfo.getPlanInfoList().stream().filter(v -> StringUtils.equals(stagePlanNo, v.getStagePlanNo())).collect(Collectors.toList());
            OrdersInfo.PlanInfo planInfo = planInfos.get(0);
            //原始金额
            planBoList.add(RepayReq.StagePlanBo.builder()
                    .fee(stagePlan.getLeftFee())
                    .interest(stagePlan.getLeftInterest())
                    .lateFee(stagePlan.getLeftLateFee())
                    .principal(stagePlan.getLeftPrincipal())
                    .stage(stagePlan.getStageNo())
                    .totalStage(stagePlan.getStageTotal())
                    .stageOrderNo(stagePlan.getOrderNo())
                    .totalAmount(stagePlan.getLeftAmount())
                    .interestFree(planInfo.getWorkOrderFeeDownAmount())
                    .defaultInterestFree(planInfo.getWorkOrderInterestDownAmount())
                    .penaltyFree(planInfo.getWorkOrderLateFeeDownAmount())
                    .build());
        }
        Integer beginStage =  stagePlanResps.stream().mapToInt(it->it.getStageNo()).min().getAsInt();
        JSONObject ext = new JSONObject();
        ext.put("beginStage", beginStage);
        ext.put("offlineTransSerialNo", offlineRepaySerial);
        Integer total = infoBos.stream().map(it -> it.getAmount()).reduce((l, r) -> l + r).get();
        //罚息
        Integer earlySettleDamages = infoBos.stream().map(it -> it.getEarlySettleFee()).reduce((l, r) -> l + r).get();
        //利息
        Integer earlySettleInterest = infoBos.stream().map(it -> it.getFee()).reduce((l, r) -> l + r).get();

        if(ordersInfo.getBank().equalsIgnoreCase(BankEnum.HAIER.name())){
            Integer warrantyFee = infoBos.stream().map(it -> it.getWarrantyFee()).reduce((l, r) -> l + r).get();
            total = total - warrantyFee - earlySettleDamages;
            log.info("FoticRepayWorkOrderProcess process {} size={} repayTotal={} earlySettleInterest={} earlySettleDamages={} warrantyFee={}",
                    offlineRepaySerial,planBoList.size(),total,earlySettleInterest,earlySettleDamages,warrantyFee);
        }

        log.info("FoticRepayWorkOrderProcess process {} size={} repayTotal={} earlySettleInterest={} earlySettleDamages={}",
                offlineRepaySerial,planBoList.size(),total,earlySettleInterest,earlySettleDamages);
        return RepayReq.builder()
                .accountNo(ordersInfo.getAccountNo())
                .bank(ordersInfo.getBank())
                .bizSerial(bizSerial)
                .orderNo(ordersInfo.getOrderNo())
                .repayTotal(total)
                .repayTypeEnum(RepayTypeEnum.OFFLINE)
                .stagePlans(planBoList)
                .uid(ordersInfo.getUid())
                .waitResult(true)
                .earlySettleDamages(earlySettleDamages)
                .earlySettleInterest(earlySettleInterest)
                .ext(ext)
                .build();
    }

    private RepayReq buildFoticOfflineRepayReq(String offlineRepaySerial, OfflineStagePlanResp stagePlan, StageOrdersResp stageOrdersResp) {
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        String bizSerial = UUID.randomUUID().toString();
        Integer beginStage;
        List<RepayReq.StagePlanBo> planBoList = new ArrayList<>();
        List<OrdersInfo.PlanInfo> planInfos = ordersInfo.getPlanInfoList().stream().filter(v -> StringUtils.equals(stagePlan.getStagePlanNo(), v.getStagePlanNo())).collect(Collectors.toList());
        OrdersInfo.PlanInfo planInfo = planInfos.get(0);
        beginStage = stagePlan.getStageNo();
        int leftAmount = stagePlan.getLeftAmount();
        if(ordersInfo.getBank().equalsIgnoreCase(BankEnum.HAIER.name())){
            leftAmount = leftAmount - AmountUtil.null2Zero(stagePlan.getLeftWarrantyFee());
            log.info("FoticRepayWorkOrderProcess process {} {}  leftAmount={} warrantyFee={} ",
                    offlineRepaySerial,stagePlan.getStagePlanNo(),leftAmount,stagePlan.getLeftWarrantyFee());
        }


        planBoList.add(RepayReq.StagePlanBo.builder()
                .fee(stagePlan.getLeftFee())
                .interest(stagePlan.getLeftInterest())
                .lateFee(stagePlan.getLeftLateFee())
                .principal(stagePlan.getLeftPrincipal())
                .stage(stagePlan.getStageNo())
                .totalStage(stagePlan.getStageTotal())
                .stageOrderNo(stagePlan.getOrderNo())
                .totalAmount(leftAmount)
                .interestFree(planInfo.getWorkOrderFeeDownAmount())
                .defaultInterestFree(planInfo.getWorkOrderInterestDownAmount())
                .penaltyFree(planInfo.getWorkOrderLateFeeDownAmount())
                .build());

        JSONObject ext = new JSONObject();
        ext.put("beginStage", beginStage);
        ext.put("offlineTransSerialNo", offlineRepaySerial);
        return RepayReq.builder()
                .accountNo(ordersInfo.getAccountNo())
                .bank(ordersInfo.getBank())
                .bizSerial(bizSerial)
                .orderNo(ordersInfo.getOrderNo())
                .repayTotal(leftAmount)
                .repayTypeEnum(RepayTypeEnum.OFFLINE)
                .stagePlans(planBoList)
                .uid(ordersInfo.getUid())
                .waitResult(true)
                .ext(ext)
                .build();
    }
}
