package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.LoanTagCalcExport;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.RepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.common.EarlySettleFeeRuleService;
import cn.caijiajia.repayengine.service.common.FundFeeLimitService;
import cn.caijiajia.repayengine.service.configuration.service.loantag.LoanStagePlanTagService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.util.ComponentsEnumConverter;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040010S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    protected BizFlowStatelessClient bizFlowStatelessClient;

    @Autowired
    private LoanClient loanClient;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EarlySettleFeeRuleService earlySettleFeeRuleService;

    @Autowired
    private FundFeeLimitService fundFeeLimitService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private LoanStagePlanTagService loanStagePlanTagService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040010S4;
    }

    @Override
    public void destroy() {

    }

    /**
     * 获取还款单
     */
    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {

        //添加还款视图埋点
        repayFlowTraceProxy.applyRepayTrial(FlowTraceBo.builder().uid(repayApplyContext.getUid()).repayLifeToken(repayApplyContext.getBizSerial()).build());

        RepayApplyBo repayApplyBo = repayApplyContext.getBo();

        RepayApplyReq repayApplyReq = repayApplyContext.getReq();

        AtomicReference<Integer> repayTrialAmount = new AtomicReference<>(0);

        AtomicReference<Boolean> lightAsset = new AtomicReference<>(Boolean.FALSE);

        try {
            //此处需要改成并发执行
            repayApplyBo.getRepaymentBillList().forEach(repaymentBill -> {

                RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                        .uid(repaymentBill.getUid())
                        .bizSerial(repaymentBill.getRepaymentBillNo())
                        .repayCategory(repayApplyBo.getRepayCategory())
                        .repayAmount(repaymentBill.getRepayAmount())
                        .stageRepayTrialList(buildStageRepayTrialList(repaymentBill.getStageOrderItemList()))
                        .build();
                RepayTrialBo repayTrialBo = RepayTrialBo.builder()
                        .currentRepaymentBill(repaymentBill)
                        .repayDate(repayApplyBo.getRepayApplyDate())
                        .build();


                RepayTrialContext repayTrialContext = RepayTrialContext.builder()
                        .req(repayTrialReq)
                        .bo(repayTrialBo)
                        .uid(repayTrialReq.getUid())
                        .bizSerial(repayTrialReq.getBizSerial())
                        .repayWay(repayApplyContext.getRepayWay())
                        .repayType(repayApplyContext.getRepayType())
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
                // repayApplyContext.setStageOrderWrapperList(repayTrialBo.getStageOrderWrapperList());

                repayTrialAmount.updateAndGet(v -> v + repayTrialResp.getRepayAmount());

                Integer planAmount = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(item -> IntegerUtil.valueof(item.getPlanRepayAmount())).sum();
                repaymentBill.fetchExtInfo().setPlansAmount(planAmount);

                Integer totalPrincipal = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getPrincipal).sum();
                Integer totalFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getFee).sum();
                Integer totalWarrantyFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(item -> IntegerUtil.valueof(item.getWarrantyFee())).sum();
                Integer totalInterest = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getInterest).sum();
                Integer totalLateFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getLateFee).sum();
                Integer totalEarlySettleFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(item -> IntegerUtil.valueof(item.getEarlySettleFee())).sum();

                repaymentBill.fetchExtInfo().setRepayTrialV3StrategyUsedFlag(repayTrialContext.getBo().getRepayTrialV3StrategyUsedFlag());
                repaymentBill.fetchExtInfo().setPrincipalAmount(IntegerUtil.valueof(totalPrincipal));
                repaymentBill.fetchExtInfo().setFeeAmount(IntegerUtil.valueof(totalFee));
                repaymentBill.fetchExtInfo().setWarrantyFeeAmount(IntegerUtil.valueof(totalWarrantyFee));
                repaymentBill.fetchExtInfo().setInterestAmount(IntegerUtil.valueof(totalInterest));
                repaymentBill.fetchExtInfo().setLateFeeAmount(IntegerUtil.valueof(totalLateFee));
                repaymentBill.fetchExtInfo().setEarlySettleFee(IntegerUtil.valueof(totalEarlySettleFee));
                repaymentBill.fetchExtInfo().setEarlySettle(repayTrialResp.getOrderRepayTrialList().get(0).getEarlySettle());
                repaymentBill.fetchExtInfo().setPlanSettle(repayTrialResp.getOrderRepayTrialList().get(0).getPlanSettle());

                repaymentBill.fetchExtInfo().setOrderRepayTrialList(repayTrialResp.getOrderRepayTrialList());

                //核算入账推送修正是否提前结清标识 2021年02月02日11:17:33 by wqw
                isEarlySettleUp(repayApplyContext, repayTrialResp.getOrderRepayTrialList());

                if (CollectionUtils.isNotEmpty(repayTrialResp.getOrderRepayTrialList()) && repayTrialResp.getStagePlanInfoByDockingList() != null && repayTrialResp.getStagePlanRepayComponentList() != null) {
                    ComponentsEnumConverter.assembleDeductBillExtInfo(repaymentBill.fetchExtInfo(), repayTrialResp.getStagePlanRepayComponentList());
                    repaymentBill.fetchExtInfo().setPlansAmount(repayTrialResp.getRepayAmount());
                }

                List<StageOrderWrapper> stageOrderWrapperList = fetchStageOrderWrapper4RepaymentBill(repaymentBill);


                refreshStagePlan(repayApplyBo.getStagePlanItemList(), stageOrderWrapperList);

                repaymentBill.fetchExtInfo().setAssetId(fetchAssetId(stageOrderWrapperList).orElse(null));
                // 是否是轻资产,目前还款提交时前段有限制，都是单笔订单提交，后续即便多笔提交，轻重资产也不能一起还，且轻资产不同资方不能一起提交
                stageOrderWrapperList.forEach(stageOrderWrapper -> {
                    if (isSeamless(stageOrderWrapper.getBank().name(), stageOrderWrapper.getAssetId())) {
                        repaymentBill.fetchExtInfo().setLightAsset(Boolean.TRUE);
                        lightAsset.set(Boolean.TRUE);
                    }
                });

                // 获取资金配置中心提前结清规则
                String earlySettleFeeRule = getEarlySettleFeeRule(stageOrderWrapperList);
                if (StringUtils.isNotBlank(earlySettleFeeRule)) {
                    repaymentBill.fetchExtInfo().setEarlySettleFeeRule(earlySettleFeeRule);
                }

                // 获取资金配置中心费率挡板配置
                String fundFeeLimit = setFundFeeLimitForStageOrder(stageOrderWrapperList);
                if (StringUtils.isNotBlank(fundFeeLimit)) {
                    repaymentBill.fetchExtInfo().setFundFeeLimit(fundFeeLimit);
                }

                String bankEarlySettleInfo = fetchBankEarlySettleInfo(repayTrialResp);
                if (StringUtils.isNotBlank(earlySettleFeeRule)) {
                    repaymentBill.fetchExtInfo().setBankEarlySettleInfo(bankEarlySettleInfo);
                }

                //更新还款试算结果配置信息
                String repayTrialConfigs = fetchRepayTrialConfigs(repayTrialResp);
                if (StringUtils.isNotBlank(repayTrialConfigs)) {
                    repaymentBill.fetchExtInfo().setRepayTrialConfigs(repayTrialConfigs);
                }

                //不走试算3.0策略且资方要求保存试算结果
                if (BooleanUtils.isNotTrue(repayTrialBo.getRepayTrialV3StrategyUsedFlag()) && stageOrderWrapperList.stream().map(StageOrderWrapper::getBank).anyMatch(item -> configFunctions.insertRepayTrialBill(item))) {
                    repayTrialService.saveTrialResult(repaymentBill, repayTrialReq, repayTrialResp, stageOrderWrapperList, repayApplyBo);
                }

                //走试算3.0策略的保存试算结果，目前只适用于分期制
                if (BooleanUtils.isTrue(repayTrialBo.getRepayTrialV3StrategyUsedFlag()) && RepayCategory.isStage(repayApplyBo.getRepayCategory())) {
                    RepayTrialV3Resp repayTrialV3Resp = (RepayTrialV3Resp) repayTrialBo.getRepayTrialV3Result();
                    repayTrialService.saveTrialResultV3(repaymentBill, repayTrialV3Resp, stageOrderWrapperList, repayApplyBo);
                }

                // 保存loan分期信息中记录的标签
                saveStagePlanTag(repaymentBill.fetchExtInfo(), stageOrderWrapperList);

            });

            // 还款金额和试算金额校验，不一致抛错
            if (repayTrialAmount.get().compareTo(repayApplyReq.getRepayAmount()) != 0 && BooleanUtils.isNotTrue(lightAsset.get())) {
                //添加还款视图埋点
                repayFlowTraceProxy.trialInterrupt(FlowTraceBo.builder().uid(repayApplyReq.getUid()).repayLifeToken(repayApplyReq.getBizSerial()).build());

                throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT,
                        String.valueOf(repayApplyReq.getRepayAmount()),
                        String.valueOf(repayTrialAmount.get()));
            }

        } catch (Exception e) {
            RE_LOG.warn(e, "P040010试算发生异常");
            return createErrorProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }

    /**
     * deal是否提前结清标识
     *
     * @param repayApplyContext
     * @param orderRepayTrialList
     */
    private void isEarlySettleUp(RepayApplyContext repayApplyContext, List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList) {
        if (repayApplyContext.getStageOrderContextMap() == null) {
            repayApplyContext.setStageOrderContextMap(Maps.newHashMap());
        }
        Map<String, StageOrderContext> stageOrderContextMap = repayApplyContext.getStageOrderContextMap();
        orderRepayTrialList.forEach(orderRepayTrial -> {
            stageOrderContextMap.computeIfAbsent(orderRepayTrial.getStageOrderNo(), stageOrderNo ->
                    StageOrderContext.builder()
                            .stageOrderNo(stageOrderNo)
                            .build()
            );
            if (orderRepayTrial.getEarlySettle() != null) {
                stageOrderContextMap.get(orderRepayTrial.getStageOrderNo()).setEarlySettleType(orderRepayTrial.getEarlySettle() ? EarlySettleTypeEnum.ALL_EARLY_SETTLE : EarlySettleTypeEnum.NOT_EARLY_SETTLE);
            }
        });
    }

    private void refreshStagePlan(List<StagePlanItem> stagePlanItemList, List<StageOrderWrapper> stageOrderWrapperList) {
        if (CollectionUtils.isEmpty(stagePlanItemList) || CollectionUtils.isEmpty(stageOrderWrapperList)) {
            return;
        }
        Map<String, StageOrderWrapper.StagePlan> planMap = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        for (StagePlanItem planItem : stagePlanItemList) {
            if (StringUtils.isBlank(planItem.getStagePlanNo())) {
                continue;
            }
            StageOrderWrapper.StagePlan stagePlan = planMap.get(planItem.getStagePlanNo());
            if (stagePlan == null) {
                continue;
            }
            planItem.setPlanTotalAmount(stagePlan.getAmount());
        }
    }

    private void saveStagePlanTag(DeductBillExtInfo fetchExtInfo, List<StageOrderWrapper> stageOrderWrapperList) {
        Set<String> tagSet = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .map(StageOrderWrapper.StagePlan::getHandleTagType)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        Set<String> assetBankSet = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getBank)
                .map(Enum::name)
                .collect(Collectors.toSet());
        LoanTagCalcExport export = loanStagePlanTagService.calcExport(tagSet, assetBankSet).orElse(null);
        fetchExtInfo.setLoanTagCalcExport(export);
    }

    private Optional<String> fetchAssetId(List<StageOrderWrapper> stageOrderWrapperList) {
        List<String> assetIdList = stageOrderWrapperList.stream().map(StageOrderWrapper::getAssetId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(assetIdList)) {
            RE_LOG.warn(null, LogPayLoad.of("试算后获取订单详情，未能获取AssetId", assetIdList));
            return Optional.empty();
        }
        return Optional.of(assetIdList.get(0));
    }

    private List<StageOrderWrapper> fetchStageOrderWrapper4RepaymentBill(BaseRepaymentBill repaymentBill) {
        List<String> orderNoList = repaymentBill.getStageOrderItemList().stream().map(StageOrderItem::getStageOrderNo).distinct().collect(Collectors.toList());
        return loanClient.getOrderDetailNoActByConditions(
                repaymentBill.getUid(), null, orderNoList,
                com.google.common.collect.Lists.newArrayList(StageOrderStatus.THIRD_PAYING.name(), StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name()));
    }

    private String setFundFeeLimitForStageOrder(List<StageOrderWrapper> orderWrappers) {
        Map<String, BigDecimal> fundFeeLimitMap = new HashMap<>();
        orderWrappers.forEach(stageOrderWrapper -> {
            fundFeeLimitService.refreshFundFeeLimit4StageOrder(stageOrderWrapper);
            fundFeeLimitMap.put(stageOrderWrapper.getOrderNo(), stageOrderWrapper.getFundFeeLimit());
        });

        if (fundFeeLimitMap.isEmpty()) {
            return null;
        }
        return JSONObject.toJSONString(fundFeeLimitMap);
    }

    /**
     * 是否是轻资产
     *
     * @param bank
     * @param assetId
     * @return
     */
    private boolean isSeamless(String bank, String assetId) {
        String key = new StringBuilder(bank).append("-").append(assetId).toString();
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(key)) {
            return Constant.LIGHT_ASSET.equals(configs.getFundsPartnerConfig().get(key).getAssetsAttribute());
        }

        return false;
    }

    private String getEarlySettleFeeRule(List<StageOrderWrapper> stageOrderWrapperList) {

        Map<String, String> earlySettleFeeRuleMap = new HashMap<>();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            earlySettleFeeRuleService.refreshEarlySettleFeeConfig4StageOrder(stageOrderWrapper);
            if (StringUtils.isNotBlank(stageOrderWrapper.getEarlySettleFeeRule())) {
                earlySettleFeeRuleMap.put(stageOrderWrapper.getOrderNo(), stageOrderWrapper.getEarlySettleFeeRule());
            }
        });

        if (earlySettleFeeRuleMap.isEmpty()) {
            return null;
        }
        return JSONObject.toJSONString(earlySettleFeeRuleMap);
    }


    private String fetchBankEarlySettleInfo(RepayTrialResp repayTrialResp) {

        Map<String, Object> bankEarlySettleInfo = new HashMap<>();
        repayTrialResp.getOrderRepayTrialList().forEach(item -> {
            if (ObjectUtils.allNotNull(item, item.getStageOrderNo())) {
                bankEarlySettleInfo.put(item.getStageOrderNo(), item.getBankEarlySettleInfo());
            }
        });

        if (bankEarlySettleInfo.isEmpty()) {
            return null;
        }
        return JSONObject.toJSONString(bankEarlySettleInfo);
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

    private List<RepayTrialReq.StageRepayTrial> buildStageRepayTrialList(List<StageOrderItem> stageOrderItemList) {
        List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = Lists.newArrayList();

        stageOrderItemList.forEach(stageOrderItem -> {
            stageOrderItem.getStagePlanItemList().forEach(stagePlanItem -> {
                        RepayTrialReq.StageRepayTrial stageRepayTrial = RepayTrialReq.StageRepayTrial.builder()
                                .stageOrderNo(stagePlanItem.getStageOrderNo())
                                .stageNo(Integer.valueOf(stagePlanItem.getStageNo()))
                                .stagePlanNo(stagePlanItem.getStagePlanNo())
                                .build();
                        stageRepayTrialList.add(stageRepayTrial);
                    }
            );
        });
        return stageRepayTrialList;

    }
}
