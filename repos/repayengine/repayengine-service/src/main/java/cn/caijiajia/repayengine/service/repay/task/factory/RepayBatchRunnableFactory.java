package cn.caijiajia.repayengine.service.repay.task.factory;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.REUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/08/05 13:56
 */
@Slf4j
@Component
public class RepayBatchRunnableFactory {

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    protected BizFlowStatelessClient bizFlowStatelessClient;

    @Autowired
    private RepaymentBillSplitter repaymentBillSplitter;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ConfigFunctions configFunctions;



    public Runnable getBatchQueryOrderTask(RepayApplyContext repayContext, String orderNo, CopyOnWriteArrayList<StagePlanItem> stagePlanItemList, CountDownLatch countDownLatch){
        return new Runnable() {
            @Override
            public void run() {
                List<StageOrderWrapper> orderWrapperList = Lists.newArrayList();
                try {
                    List<StageOrderWrapper> stageOrderList = loanClient.getOrderDetailNoActByConditions(repayContext.getUid(), null, Lists.newArrayList(orderNo), null);
                    String bank = stageOrderList.get(0).getBank().name();

                    GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                            .orderNo(orderNo)
                            .bank(bank)
                            .uid(repayContext.getReq().getUid())
                            .build();
                    BankStageOrderBo bankStageOrderBo = bankGateWayClient.getStageOrder(getStageOrderReq);

                    StageOrderWrapper stageOrderWrapper = StageOrderWrapper.builder()
                            .orderNo(orderNo)
                            .bank(BankEnum.valueOf(bankStageOrderBo.getBank()))
                            .assetId(bankStageOrderBo.getAssetId())
                            .businessType(StringUtils.isNotEmpty(bankStageOrderBo.getBusinessType()) ? BusinessTypeEnum.valueOf(bankStageOrderBo.getBusinessType()) : null)
                            .uid(repayContext.getReq().getUid())
                            .totalStage(bankStageOrderBo.getTotalStage())
                            .assetsAttribute(Constant.LIGHT_ASSET)
                            .stagePlanList(convertToStagePlan(bankStageOrderBo.getStagePlans()))
                            .build();
                    orderWrapperList.add(stageOrderWrapper);

                    List<StageOrderWrapper> stageOrderWrapperList = filterStageOrderWrapperList(
                            repayContext.getReq().getStageRepayApplyList().stream().filter( item -> item.getStageOrderNo().equals(orderNo)).collect(Collectors.toList()),
                            orderWrapperList);

                    if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
                        throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND);
                    }
                    stageOrderWrapperList.forEach(stageOrderWrapperItem -> {
                        stageOrderWrapperItem.getStagePlanList()
                                .forEach(stagePlanItem -> {
                                            StagePlanItem stagePlan = buildStagePlanItem(stageOrderWrapper, stagePlanItem);
                                            stagePlanItemList.add(stagePlan);
                                        }
                                );
                    });
                } catch (Exception e){
                    log.warn(e.getMessage());
                } finally {
                    countDownLatch.countDown();
                }
            }
        };
    }


    /**
     * 轻资产获取分期信息
     */
    private List<StageOrderWrapper.StagePlan> convertToStagePlan(List<BankStagePlanBo> bankStagePlanBoList) {
        List<StageOrderWrapper.StagePlan> stagePlanList = Lists.newArrayList();
        bankStagePlanBoList.forEach(planBo -> {
            Integer amount = IntegerUtil.valueof(planBo.getTotalAmount());
            Integer principal = IntegerUtil.valueof(planBo.getPrincipal());
            Integer fee = IntegerUtil.valueof(planBo.getInterest());
            Integer lateFee = IntegerUtil.valueof(planBo.getDamageFee());
            Integer interest = amount - principal - fee - lateFee;


            StageOrderWrapper.StagePlan stagePlan = StageOrderWrapper.StagePlan.builder()
                    .stagePlanNo(planBo.getStagePlanNo())
                    .stageNo(planBo.getStageNo())
                    .hbStatus(planBo.getHbStatus())
                    .repaymentDate(planBo.getRepayDate())
                    .amount(amount)
                    .leftAmount(amount)
                    .principal(principal)
                    .leftPrincipal(principal)
                    .fee(fee)
                    .leftFee(fee)
                    .lateFee(lateFee)
                    .leftLateFee(lateFee)
                    .interest(interest)
                    .leftInterest(interest)
                    .build();
            stagePlanList.add(stagePlan);
        });
        return stagePlanList;
    }


    private List<StageOrderWrapper> filterStageOrderWrapperList(List<RepayApplyReq.StageRepayApply> stageRepayTrialList, List<StageOrderWrapper> orderWrappers) {
        List<StageOrderWrapper> orderWrapperList = Lists.newArrayList();
        Map<String, StageOrderWrapper> stageOrderWrapperMap = orderWrappers.stream().collect(Collectors.toMap(StageOrderWrapper::getOrderNo, Function.identity()));
        Map<String, List<RepayApplyReq.StageRepayApply>> stageOrderListMap = stageRepayTrialList.stream().collect(Collectors.groupingBy(RepayApplyReq.StageRepayApply::getStageOrderNo));

        // 根据入参过滤出所需的分期信息
        stageOrderListMap.forEach((orderNo, stageRepayTrials) -> {
            Map<Integer, RepayApplyReq.StageRepayApply> stageRepayApplyMap = stageRepayTrials.stream().collect(Collectors.toMap(RepayApplyReq.StageRepayApply::getStageNo, Function.identity()));
            StageOrderWrapper stageOrderWrapper = stageOrderWrapperMap.get(orderNo);
            List<StageOrderWrapper.StagePlan> requestStagePlan = Lists.newArrayList();
            stageOrderWrapper.getStagePlanList().forEach(stagePlan -> {
                RepayApplyReq.StageRepayApply stageRepayApply = stageRepayApplyMap.get(stagePlan.getStageNo());
                if (stageRepayApply == null) {
                    return;
                }
                stagePlan.setAmount(stageRepayApply.getAmount());
                stagePlan.setStagePlanNo(stageRepayApply.getStagePlanNo());
                requestStagePlan.add(stagePlan);
            });
            stageOrderWrapper.setStagePlanList(requestStagePlan);
            orderWrapperList.add(stageOrderWrapper);
        });
        return orderWrapperList;
    }
    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlanItem) {
        return StagePlanItem.builder()
                .stageOrderNo(stageOrderWrapper.getOrderNo())
                .businessType(stageOrderWrapper.getBusinessType())
                .assetBank(stageOrderWrapper.getBank())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .stageNo(stagePlanItem.getStageNo().shortValue())
                .status(stagePlanItem.getHbStatus())

                .amount(stagePlanItem.getAmount())
                .principal(stagePlanItem.getPrincipal())
                .fee(stagePlanItem.getFee())
                .warrantyFee(stagePlanItem.getWarrantyFee())
                .lateFee(stagePlanItem.getLateFee())
                .interest(stagePlanItem.getInterest())
                .earlySettleFee(stagePlanItem.getEarlySettleFee())

                .leftAmount(stagePlanItem.getLeftAmount())
                .leftPrincipal(stagePlanItem.getLeftPrincipal())
                .leftFee(stagePlanItem.getLeftFee())
                .leftWarrantyFee(stagePlanItem.getLeftWarrantyFee())
                .leftLateFee(stagePlanItem.getLeftLateFee())
                .leftInterest(stagePlanItem.getLeftInterest())
                .leftEarlySettleFee(stagePlanItem.getLeftEarlySettleFee())
                .build();
    }


    public Runnable getBatchLightAssetTrialTask(RepayApplyContext repayContext, BaseRepaymentBill baseRepaymentBill, CountDownLatch countDownLatch){
        return new Runnable() {
            @Override
            public void run() {
                //调用资方试算子流程
                try {
                    RepayTrialResp repayTrialResp = syncRepayTrialFlow(repayContext, baseRepaymentBill);
                    //校验还款金额
                    if(repayTrialResp.getRepayAmount() != baseRepaymentBill.getRepayAmount()){
                        log.warn("轻资产试算金额不一致，分期号{},还款金额={},试算金额={}", JSONObject.toJSONString(baseRepaymentBill.getStagePlanItemList().stream().map(RepaymentStagePlanItem::getStagePlanNo).collect(Collectors.toList())),
                                baseRepaymentBill.getStagePlanItemList().stream().mapToInt(RepaymentStagePlanItem::getAmount).sum(),repayTrialResp.getRepayAmount());
                        baseRepaymentBill.fetchExtInfo().setPlansAmount(repayTrialResp.getRepayAmount());
                        baseRepaymentBill.setLightAssetFinishedflag(Boolean.FALSE);
                        baseRepaymentBill.fetchExtInfo().setMessage(String.format("试算金额不一致,还款金额=%s,试算金额=%s",baseRepaymentBill.getStagePlanItemList().stream().mapToInt(RepaymentStagePlanItem::getAmount).sum(),repayTrialResp.getRepayAmount()));
                        return;
                    }
                    baseRepaymentBill.fetchExtInfo().setPlansAmount(repayTrialResp.getRepayAmount());
                    //根据还款试算结果更新还款单信息
                    refreshRepaymentBillByTrial(baseRepaymentBill, repayTrialResp);
                    baseRepaymentBill.setLightAssetFinishedflag(Boolean.TRUE);
                } catch (Exception e){
                    baseRepaymentBill.setLightAssetFinishedflag(Boolean.FALSE);
                    baseRepaymentBill.fetchExtInfo().setMessage(e.getLocalizedMessage());
                    log.warn(e.getLocalizedMessage());
                } finally {
                    countDownLatch.countDown();
                }

            }
        };
    }

    private void refreshRepaymentBillByTrial(BaseRepaymentBill repaymentBill, RepayTrialResp repayTrialResp) {
        Integer totalPrincipal = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getPrincipal).sum();
        Integer totalFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getFee).sum();
        Integer totalWarrantyFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(item -> IntegerUtil.valueof(item.getWarrantyFee())).sum();
        Integer totalInterest = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getInterest).sum();
        Integer totalLateFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getLateFee).sum();
        Integer totalEarlySettleFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(item -> IntegerUtil.valueof(item.getEarlySettleFee())).sum();

        repaymentBill.fetchExtInfo().setPrincipalAmount(IntegerUtil.valueof(totalPrincipal));
        repaymentBill.fetchExtInfo().setFeeAmount(IntegerUtil.valueof(totalFee));
        repaymentBill.fetchExtInfo().setWarrantyFeeAmount(IntegerUtil.valueof(totalWarrantyFee));
        repaymentBill.fetchExtInfo().setInterestAmount(IntegerUtil.valueof(totalInterest));
        repaymentBill.fetchExtInfo().setLateFeeAmount(IntegerUtil.valueof(totalLateFee));
        repaymentBill.fetchExtInfo().setEarlySettleFee(IntegerUtil.valueof(totalEarlySettleFee));
        repaymentBill.fetchExtInfo().setEarlySettle(repayTrialResp.getOrderRepayTrialList().get(0).getEarlySettle());

        //更新还款试算结果配置信息
        String repayTrialConfigs = fetchRepayTrialConfigs(repayTrialResp);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(repayTrialConfigs)) {
            repaymentBill.fetchExtInfo().setRepayTrialConfigs(repayTrialConfigs);
        }
        repaymentBill.fetchExtInfo().setOrderRepayTrialList(repayTrialResp.getOrderRepayTrialList());
    }

    private String fetchRepayTrialConfigs(RepayTrialResp repayTrialResp) {

        Map<String, Object> repayTrialConfigs = new HashMap<>();
        repayTrialResp.getOrderRepayTrialList().forEach(item -> {
            if (ObjectUtils.allNotNull(item, item.getStageOrderNo())) {
                repayTrialConfigs.put(item.getStageOrderNo(), item.getRepayTrialConfig());
            }
        });

        if (repayTrialConfigs.isEmpty()) {
            return null;
        }
        return JSONObject.toJSONString(repayTrialConfigs);
    }

    /**
     * 同步调用资方试算子流程
     */
    private RepayTrialResp syncRepayTrialFlow(RepayApplyContext repayContext, BaseRepaymentBill repaymentBill) {
        RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                .uid(repaymentBill.getUid())
                .bizSerial(repaymentBill.getRepaymentBillNo())
                .repayCategory(repayContext.getBo().getRepayCategory())
                .repayAmount(repaymentBill.getRepayAmount())
                .stageRepayTrialList(getStageRepayTrialList(repaymentBill.getStagePlanItemList()))
                .build();

        RepayTrialContext repayTrialContext = RepayTrialContext.builder()
                .req(repayTrialReq)
                .uid(repayTrialReq.getUid())
                .bizSerial(repayTrialReq.getBizSerial())
                .repayWay(repayContext.getRepayWay())
                .repayType(repayContext.getRepayType())
                .build();


        Map<String, Object> facts = new HashMap<>();
        facts.put("apiName", "/repay_trial/v2.0.0");


        //新流程
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_REPAY_TRIAL_APPLY))
                .bizSerial(repayTrialReq.getBizSerial())
                .facts(facts)
                .build();
        BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
            return repayTrialContext;
        }).getBizflowResp();


        RepayTrialResp repayTrialResp = ((RepayTrialContext) bizflowResp.getRequestParam()).getResp();

        if (repayTrialResp == null) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_RESULT_NOT_NULL, bizflowResp.getMessage());
        }
        return repayTrialResp;
    }

    private List<RepayTrialReq.StageRepayTrial> getStageRepayTrialList(List<RepaymentStagePlanItem> stagePlanItemList) {
        List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = org.apache.commons.compress.utils.Lists.newArrayList();

        stagePlanItemList.forEach(item -> {
            RepayTrialReq.StageRepayTrial stageRepayTrial = RepayTrialReq.StageRepayTrial.builder()
                    .stageOrderNo(item.getStageOrderNo())
                    .stageNo(Integer.valueOf(item.getStageNo()))
                    .stagePlanNo(item.getStagePlanNo())
                    .build();

            stageRepayTrialList.add(stageRepayTrial);
        });
        return stageRepayTrialList;
    }

    public Runnable getBatchCheckPreRepayTask(BaseRepaymentBill baseRepaymentBill, PayToolItem debitCardPay, CopyOnWriteArrayList<String> errorMsgList, CountDownLatch countDownLatch, RepayWay repayWay){
        return new Runnable() {
            @Override
            public void run() {
                ByStagePlanRepaymentBill byStagePlanRepaymentBill = new ByStagePlanRepaymentBill();
                if (baseRepaymentBill instanceof ByStagePlanRepaymentBill) {
                    byStagePlanRepaymentBill = (ByStagePlanRepaymentBill) baseRepaymentBill;
                }
                try {
                    List<StagePlanItem> stagePlanItemList = byStagePlanRepaymentBill.getStageOrderItemMap().values().stream().flatMap(Collection::stream).collect(Collectors.toList());
                    PreRepayResp preRepayResp = getPreRepayResp(byStagePlanRepaymentBill, debitCardPay, stagePlanItemList, byStagePlanRepaymentBill.getRepayAmount(),repayWay);
                    if (preRepayResp.getChannel() == null) {
                        byStagePlanRepaymentBill.setLightAssetFinishedflag(Boolean.FALSE);
                        byStagePlanRepaymentBill.fetchExtInfo().setMessage(String.format(ErrorCode.REPAYCAHNNEL_NOT_NULL.getMsg(),byStagePlanRepaymentBill.getAssetBank()));
                        errorMsgList.add((String.format(ErrorCode.REPAYCAHNNEL_NOT_NULL.getMsg(),byStagePlanRepaymentBill.getAssetBank())));
                        log.warn(ErrorCode.REPAYCAHNNEL_NOT_NULL.getMsg(), byStagePlanRepaymentBill.getAssetBank());
                        return;
                    }
                    refreshRepaymentBillExtInfo(byStagePlanRepaymentBill, preRepayResp);
                    byStagePlanRepaymentBill.setLightAssetFinishedflag(Boolean.TRUE);
                } catch (Exception e){
                    byStagePlanRepaymentBill.setLightAssetFinishedflag(Boolean.FALSE);
                    byStagePlanRepaymentBill.fetchExtInfo().setMessage(e.getMessage());
                    errorMsgList.add(REUtils.mappingResultDesc(e.getMessage()));
                    log.warn(e.getMessage());
                } finally {
                    countDownLatch.countDown();
                }

            }
        };
    }

    private PreRepayResp getPreRepayResp(ByStagePlanRepaymentBill repaymentBill, PayToolItem debitCardPay, List<StagePlanItem> stagePlanItemList, int remainAmount,RepayWay repayWay) {
        List<String> stagePlanNoList = stagePlanItemList.stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
        PreRepayReq preRepayReq = repaymentBillSplitter.buildPreRepayReq(repaymentBill.getUid(), debitCardPay.getPayInstrumentNo(), stagePlanNoList, repaymentBill.getAssetBank(), remainAmount, repaymentBill.getStageOrderItemMap(), repaymentBill.getDeductBillExtInfo(),repayWay);
        return bankGateWayClient.preRepay(preRepayReq);
    }

    private void refreshRepaymentBillExtInfo(ByStagePlanRepaymentBill byStagePlanRepaymentBill, PreRepayResp preRepayResp) {
        // docking 返回扣款渠道
        byStagePlanRepaymentBill.fetchExtInfo().setRepayChannel(preRepayResp.getChannel().name());
        byStagePlanRepaymentBill.fetchExtInfo().setCanSplit(BooleanUtils.isTrue(preRepayResp.getCanSplit()));
    }

}
