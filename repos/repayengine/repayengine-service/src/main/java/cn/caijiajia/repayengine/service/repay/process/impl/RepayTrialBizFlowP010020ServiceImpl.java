package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.domain.StagePlanBO;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.common.EarlySettleFeeRuleService;
import cn.caijiajia.repayengine.service.common.FundFeeLimitService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.dcp.service.DcpDataArrangeService;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayTrialBizFlowP010020ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private AccountClient accountClient;

    @Autowired
    private CouponClient couponClient;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FundConfig fundConfig;

    @Autowired
    private EarlySettleFeeRuleService earlySettleFeeRuleService;

    @Autowired
    private FundFeeLimitService fundFeeLimitService;

    @Autowired
    private IGrayRouteService grayRouteService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private DcpDataArrangeService dcpDataArrangeService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_TRIAL_PROCESS_NODE_P010020;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayTrialContext repayTrialContext) {
        RepayTrialBo repayTrialBo = repayTrialContext.getBo();
        try {
            // 订单及配置信息
            List<StageOrderWrapper> stageOrderWrapperList = getStageOrderWrapperList(repayTrialContext);
            repayTrialBo.setStageOrderWrapperList(stageOrderWrapperList);
            dcpDataArrangeService.checkStageOrderList(stageOrderWrapperList);

            if (RepayCategory.isBill(repayTrialBo.getRepayCategory())) {
                // 优惠券数据
                List<CouponWrapper> couponWrappers = couponClient.getCouponsByUid(repayTrialContext.getUid());
                if (CollectionUtils.isNotEmpty(couponWrappers)) {
                    repayTrialBo.setCouponList(couponWrappers);
                }

                // 溢缴款信息
                AccountWrapper accountWrapper = getOverPayAmount(repayTrialContext);
                if (accountWrapper != null) {
                    repayTrialBo.setOverPayAmount(ObjectUtils.defaultIfNull(accountWrapper.getAvailableBalance(), 0));
                    repayTrialBo.setOverPayAmount(TradeUtils.nvl(repayTrialBo.getSelectedOverPayAmount(), repayTrialBo.getOverPayAmount()));
                    repayTrialBo.setOverPayAccount(accountWrapper.getAccountNo());
                }
            }

        } catch (Exception cce) {
            RE_LOG.suppressWarn(cce, LogPayLoad.of("还款试算出现异常", cce.getMessage()));
            repayTrialContext.setMessage("还款试算出现异常，异常信息：" + cce);
            return createErrorProcessResult(repayTrialContext.getMessage());
        }
        return createSuccessProcessResult();
    }

    private List<StageOrderWrapper> getStageOrderWrapperList(RepayTrialContext repayTrialContext) {
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        RepayTrialReq repayTrialReq = repayTrialContext.getReq();

        if (repayTrialReq.getRepayCategory() == RepayCategory.BILL) {

            // 获取订单账单制信息
            List<StageOrderWrapper> orderWrapperList = getStageOrderWrapperListByBill(repayTrialContext, repayTrialReq);
            stageOrderWrapperList.addAll(orderWrapperList);

        }
        if (repayTrialContext.getReq().getRepayCategory() == RepayCategory.STAGE) {

            // 获取分期制订单信息
            List<StageOrderWrapper> orderWrapperList =
                    getStageOrderWrapperListByStage(repayTrialContext, repayTrialReq);
            stageOrderWrapperList.addAll(orderWrapperList);
        }
        //2021.02.02 productConfig 下线，该赋值操作忽略
        //setOrderProductConfig(stageOrderWrapperList);
        return stageOrderWrapperList;
    }

    private List<StageOrderWrapper> getStageOrderWrapperListByStage(RepayTrialContext repayTrialContext,
                                                                    RepayTrialReq repayTrialReq) {
        // 分期制 获取订单及分期信息
        List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = repayTrialReq.getStageRepayTrialList();
        List<String> orderNoList = stageRepayTrialList.stream().map(RepayTrialReq.StageRepayTrial::getStageOrderNo)
                .collect(Collectors.toList());

        // 从 loan 获取 StageOrderWrapper
        List<StageOrderWrapper> orderWrappers =
                loanClient.getOrderDetailNoActByConditions(repayTrialReq.getUid(), null, orderNoList, null);

        grayRouteService.refreshOrderAssetFeeRule(orderWrappers);

        // 从资金配置中心取费率挡板信息，后续算费系统用
        grayRouteService.refreshOrderAssetFeeLimit(orderWrappers);

        // 轻重资产不会一起还
        long lightAssetCount =
                orderWrappers.stream().filter(item -> Constant.LIGHT_ASSET.equals(item.getAssetsAttribute())).count();
        if (lightAssetCount > 0) {
            refreshStageOrderWrapperForLightAsset(repayTrialContext, orderWrappers);
        }

        return filterStageOrderWrapperList(stageRepayTrialList, orderWrappers);
    }

    private List<StageOrderWrapper> getStageOrderWrapperListByBill(RepayTrialContext repayTrialContext,
                                                                   RepayTrialReq repayTrialReq) {

        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();

        List<BillDetailBo> billDetailBoList = queryBillPlans(repayTrialReq);
        refreshRepayAmount(billDetailBoList, repayTrialReq, repayTrialContext.getBo());

        billDetailBoList.forEach(item -> {
            // 按订单号分组
            if (CollectionUtils.isEmpty(item.getPlanNos())) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND);
            }

            refreshPlanNos(item, repayTrialReq);

            Map<String, List<StagePlanBO>> stagePlanBOMap = refreshStagePlanGroup(repayTrialContext, item);

            if (stagePlanBOMap.isEmpty()) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND);
            }

            Map<String, List<StageOrderWrapper.StagePlan>> stagePlanListByOrderNo = Maps.newHashMap();
            for (String orderNo : stagePlanBOMap.keySet()) {
                List<StageOrderWrapper.StagePlan> stagePlans = buildStagePlanList(stagePlanBOMap, orderNo);
                stagePlanListByOrderNo.put(orderNo, stagePlans);
            }
            stageOrderWrapperList.addAll(getStageOrderWrapperList(repayTrialContext.getUid(), item, stagePlanBOMap.keySet(), stagePlanListByOrderNo));

            // 根据V2和V3灰度条件决定是否调用资金配置中心
            grayRouteService.refreshOrderAssetAttributeByGrayApi(repayTrialContext.getUid(), stageOrderWrapperList);
        });

        return stageOrderWrapperList;
    }

    private void refreshRepayAmount(List<BillDetailBo> billDetailBoList, RepayTrialReq repayTrialReq, RepayTrialBo bo) {
        if (repayTrialReq.getBillRepayTrialList().stream().map(RepayTrialReq.BillRepayTrial::getIgnoreRepayAmount).anyMatch(BooleanUtils::isTrue)) {
            repayTrialReq.setRepayAmount(billDetailBoList.stream().mapToInt(BillDetailBo::getLeftAmount).sum());
            bo.setRepayAmount(billDetailBoList.stream().mapToInt(BillDetailBo::getLeftAmount).sum());
        }
    }

    private void refreshPlanNos(BillDetailBo item, RepayTrialReq repayTrialReq) {
        if (repayTrialReq.getBillRepayTrialList().stream().map(RepayTrialReq.BillRepayTrial::getPlanAllocated).anyMatch(BooleanUtils::isTrue)) {
            Set<String> stagePlanNoSet = repayTrialReq.getStageRepayTrialList().stream().map(RepayTrialReq.StageRepayTrial::getStagePlanNo).collect(Collectors.toSet());
            item.setPlanNos(item.getPlanNos().stream().filter(stagePlanNoSet::contains).collect(Collectors.toList()));
        }
    }


    private Map<String, List<StagePlanBO>> refreshStagePlanGroup(RepayTrialContext repayTrialContext,
                                                                 BillDetailBo item) {
        Set<String> stageOrderNoSet = Sets.newHashSet();
        List<String> stageOrderNoList = Lists.newArrayList();
        item.getPlanNos().stream().forEach(stagePlanNo -> {
            stageOrderNoSet.add(stagePlanNo.substring(0, stagePlanNo.length() - 4));
        });
        stageOrderNoList.addAll(stageOrderNoSet);
        return classifyByOrderNo(repayTrialContext.getUid(), Lists.newArrayList(BusinessTypeEnum.ENJOY_PAY.name(),BusinessTypeEnum.FUN_PAY.name()),
                stageOrderNoList, item.getPlanNos());
    }


    private List<StageOrderWrapper> filterStageOrderWrapperList(List<RepayTrialReq.StageRepayTrial> stageRepayTrialList,
                                                                List<StageOrderWrapper> orderWrappers) {
        List<StageOrderWrapper> orderWrapperList = Lists.newArrayList();
        Map<String, StageOrderWrapper> stageOrderWrapperMap =
                orderWrappers.stream().collect(Collectors.toMap(StageOrderWrapper::getOrderNo, Function.identity()));

        Map<String, List<RepayTrialReq.StageRepayTrial>> stringListMap =
                stageRepayTrialList.stream().collect(Collectors.groupingBy(RepayTrialReq.StageRepayTrial::getStageOrderNo));

        // 根据入参过滤出所需的分期信息
        stringListMap.forEach((orderNo, stageRepayTrials) -> {
            List<Integer> stageNoList =
                    stageRepayTrials.stream().map(RepayTrialReq.StageRepayTrial::getStageNo).collect(Collectors.toList());
            StageOrderWrapper stageOrderWrapper = stageOrderWrapperMap.get(orderNo);
            List<StageOrderWrapper.StagePlan> requestStagePlan = Lists.newArrayList();
            stageOrderWrapper.getStagePlanList().forEach(stagePlan -> {
                stageNoList.forEach(stageNo -> {
                    if (stagePlan.getStageNo().equals(stageNo)) {
                        requestStagePlan.add(stagePlan);
                    }
                });
            });
            stageOrderWrapper.setStagePlanList(requestStagePlan);
            orderWrapperList.add(stageOrderWrapper);
        });

        // 轻资产判断是否提起结清
        lightAssetGetEarlySettle(orderWrapperList);

        // 重资产判断是否本息和手续费已结清
        obtainStageorderPrincipleAndFeeIsPayOff(orderWrapperList);

        return orderWrapperList;
    }

    private void lightAssetGetEarlySettle(List<StageOrderWrapper> orderWrapperList) {
        // 调用资方试算之前，判断轻资产是否提前结清逻辑，目前重资产是否提前结清会在 调用资方试算之前先调用算费来判断，且给字段赋值
        // 轻资产判断逻辑：如果所还分期包含最后一期并且在还款日之前，则认为是提前结清，可以调用资方提前结清试算接口
        orderWrapperList.forEach(stageOrderWrapper -> {
            List<StageOrderWrapper.StagePlan> stagePlanList = stageOrderWrapper.getStagePlanList();
            if (CollectionUtils.isEmpty(stagePlanList)
                    || Constant.HEAVY_ASSET.equals(stageOrderWrapper.getAssetsAttribute())) {
                return;
            }
            StageOrderWrapper.StagePlan stagePlan =
                    stagePlanList.stream().min(Comparator.comparing(StageOrderWrapper.StagePlan::getStageNo)).get();
            Boolean noExceed = Boolean.TRUE;
            if (DateUtil.firstDateBeforeSecond(stagePlan.getRepaymentDate(), cn.caijiajia.repayengine.util.DateUtil.toDate(LocalDateTime.now()))) {
                noExceed = Boolean.FALSE;
            }
            // 是否包含最后一期
            Boolean containLastPlan =
                    stagePlanList.stream().anyMatch(plan -> plan.getStageNo().equals(stageOrderWrapper.getTotalStage()));
            stageOrderWrapper.setIsEarlySettle(noExceed && containLastPlan);
        });
    }

    /**
     * 重资产： 该订单本次还款的分期上，本息和为0，且leftAmount和大于0，则认为是本息已结清，此时，不调用资方试算接口
     */
    private void obtainStageorderPrincipleAndFeeIsPayOff(List<StageOrderWrapper> orderWrapperList) {
        orderWrapperList.forEach(stageOrderWrapper -> {
            List<StageOrderWrapper.StagePlan> stagePlanList = stageOrderWrapper.getStagePlanList();
            if (CollectionUtils.isEmpty(stagePlanList)
                    || Constant.LIGHT_ASSET.equals(stageOrderWrapper.getAssetsAttribute())) {
                return;
            }
            int principalAndFeeAmountSum = stagePlanList.stream()
                    .mapToInt(item -> IntegerUtil.add(item.getLeftPrincipal(), item.getLeftFee())).sum();
            int leftAmountSum =
                    stagePlanList.stream().mapToInt(item -> ObjectUtils.defaultIfNull(item.getLeftAmount(), 0)).sum();
            stageOrderWrapper.setPrincipalAndFeePayOff(principalAndFeeAmountSum == 0 && leftAmountSum > 0);
        });
    }

    private void refreshStageOrderWrapperForLightAsset(RepayTrialContext repayTrialContext,
                                                       List<StageOrderWrapper> orderWrappers) {
        orderWrappers.forEach(item -> {
            GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder().bank(item.getBank().name())
                    .orderNo(item.getOrderNo()).uid(repayTrialContext.getReq().getUid()).build();
            BankStageOrderBo bankStageOrderBo = bankGateWayClient.getStageOrder(getStageOrderReq);

            item.setTotalStage(bankStageOrderBo.getTotalStage());
            item.setStagePlanList(convertToStagePlan(bankStageOrderBo.getStagePlans()));
        });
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
                    .stagePlanNo(planBo.getStagePlanNo()).stageNo(planBo.getStageNo()).repaymentDate(planBo.getRepayDate())
                    .amount(amount).leftAmount(amount).principal(principal).leftPrincipal(principal).fee(fee).leftFee(fee)
                    .lateFee(lateFee).leftLateFee(lateFee).interest(interest).leftInterest(interest).build();
            stagePlanList.add(stagePlan);
        });
        return stagePlanList;
    }

    /**
     * 构建plan信息，此处提前结清手续费强行赋值为0， todo 后续需要计算提前结清时重新赋值
     *
     * @param stagePlanBOMap
     * @param orderNo
     * @return
     */
    private List<StageOrderWrapper.StagePlan> buildStagePlanList(Map<String, List<StagePlanBO>> stagePlanBOMap,
                                                                 String orderNo) {
        List<StageOrderWrapper.StagePlan> stagePlans = Lists.newArrayList();
        stagePlanBOMap.get(orderNo).forEach(obj -> {
            StageOrderWrapper.StagePlan plan = StageOrderWrapper.StagePlan.builder().stagePlanNo(obj.getStagePlanNo())
                    .stageNo(obj.getStageNo()).repaymentDate(obj.getRepaymentDate()).amount(obj.getAmount())
                    .leftAmount(obj.getLeftAmount()).principal(obj.getPrinciple()).leftPrincipal(obj.getLeftPrincipal())
                    .fee(obj.getFee()).leftFee(obj.getLeftFee()).interest(nullToZero(obj.getInterest()))
                    .leftInterest(nullToZero(obj.getLeftInterest())).lateFee(nullToZero(obj.getLateFee()))
                    .leftLateFee(nullToZero(obj.getLeftLateFee())).interest(nullToZero(obj.getInterest()))
                    .leftInterest(nullToZero(obj.getLeftInterest())).warrantyFee(nullToZero(obj.getWarrantyFee()))
                    .leftWarrantyFee(nullToZero(obj.getLeftWarrantyFee())).earlySettleFee(0).leftEarlySettleFee(0)
                    .firstInterestDate(obj.getFirstInterestDate()).build();
            stagePlans.add(plan);
        });
        return stagePlans;
    }

    private Integer nullToZero(Integer i) {
        return ObjectUtils.defaultIfNull(i, 0);
    }

    private List<StageOrderWrapper> getStageOrderWrapperList(String uid, BillDetailBo billDetailBo, Set<String> orderNoSet, Map<String, List<StageOrderWrapper.StagePlan>> stagePlanListByOrderNo) {
        orderNoSet = Sets.newHashSet(orderNoSet);
        List<StageOrderWrapper> stageOrderWrapperList = getStageOrderByOrderNoList(uid, Lists.newArrayList(orderNoSet));
        for (StageOrderWrapper stageOrderWrapper : stageOrderWrapperList) {
            List<StageOrderWrapper.StagePlan> stagePlanList = stagePlanListByOrderNo.get(stageOrderWrapper.getStageOrderNo());
            if (CollectionUtils.isEmpty(stagePlanList)) {
                RE_LOG.warn(null, LogPayLoad.of("查询订单列表的还款计划可能出错", stagePlanListByOrderNo));
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND);
            }
            stageOrderWrapper.setBillCycle(billDetailBo.getBillCycle());
            stageOrderWrapper.setBillStatus(billDetailBo.getStatus());
            stageOrderWrapper.setStagePlanList(stagePlanList);
            orderNoSet.remove(stageOrderWrapper.getStageOrderNo());
        }
        if (CollectionUtils.isNotEmpty(orderNoSet)) {
            RE_LOG.warn(null, LogPayLoad.of("查询订单列表的还款计划可能出错", orderNoSet));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND);
        }
        return stageOrderWrapperList;
    }

    /**
     * 还款分期查询性能优化统一入口
     */
    private Map<String, List<StagePlanBO>> classifyByOrderNo(String uid, List<String> businessTypeList,
                                                             List<String> orderNoList, List<String> planNoList) {
        if (configs.getStagePlanQueryOptimizedSwitch()) {
            return classifyByOrderNoV2(uid, businessTypeList, orderNoList, planNoList);
        }
        return classifyByOrderNoV1(planNoList);
    }

    /**
     * 原查询分期信息是通过分期号轮询查询，在分期较多时查询性能存在问题
     *
     * @param planNoList 分期号列表
     * @return
     */
    @Deprecated
    private Map<String, List<StagePlanBO>> classifyByOrderNoV1(List<String> planNoList) {
        Map<String, List<StagePlanBO>> stringListHashMap = Maps.newHashMap();

        Map<String, List<StagePlanBO>> stagePlanBoMap = Maps.newHashMap();
        for (String stagePlanNo : planNoList) {
            StagePlanBO stagePlanBO = loanClient.getStagePlanByStagePlanNo(stagePlanNo);
            if (StageOrderStatus.EXCEED.name().equals(stagePlanBO.getStatus())
                    || StageOrderStatus.LENDING.name().equals(stagePlanBO.getStatus())) {
                String orderNo = stagePlanBO.getOrderNo();
                List<StagePlanBO> stageOrderList =
                        stagePlanBoMap.computeIfAbsent(orderNo, list -> Lists.newArrayList());
                stageOrderList.add(stagePlanBO);
                stringListHashMap.put(orderNo, stageOrderList);
            }
        }
        return stringListHashMap;
    }


    /**
     * 过渡方案： 因新老核心没有支持用分期号一次性查询多个指定分期详情的接口 暂时通过订单查询接口一次性查询订单的所有分期，然后自行用分期号过滤
     *
     * @param uid         用户Id
     * @param orderNoList 订单号列表
     * @param planNoList  分期号列表
     * @return
     */
    private Map<String, List<StagePlanBO>> classifyByOrderNoV2(String uid, List<String> businessTypeList,
                                                               List<String> orderNoList, List<String> planNoList) {
        Map<String, List<StagePlanBO>> stagePlanGroup = Maps.newHashMap();
        Map<String, List<StagePlanBO>> stagePlanBoMap = Maps.newHashMap();
        List<StagePlanBO> stagePlanBOList = Lists.newArrayList();
        List<StageOrderWrapper> stageOrderWrapperList =
                loanClient.getOrderDetailByConditions(uid, businessTypeList, orderNoList, null);

        stageOrderWrapperList.stream().forEach(stageOrderWrapper -> {
            stageOrderWrapper.getPlanInfoList().stream().forEach(stagePlan -> {
                if (planNoList.contains(stagePlan.getStagePlanNo())) {
                    // 把 StagePlan 转换为 StagePlanBO 并加入 stagePlanBOList
                    StagePlanBO stagePlanBO = StagePlanBO.builder().build();
                    BeanUtils.copyProperties(stagePlan, stagePlanBO);
                    stagePlanBO.setStagePlanNo(stagePlan.getStagePlanNo());
                    stagePlanBO.setOrderNo(stageOrderWrapper.getOrderNo());
                    stagePlanBO.setUid(stageOrderWrapper.getUid());
                    stagePlanBO.setAccountNo(stageOrderWrapper.getAccountNo());
                    stagePlanBO
                            .setBank(stageOrderWrapper.getBank() == null ? null : stageOrderWrapper.getBank().name());
                    stagePlanBO.setBusinessType(stageOrderWrapper.getBusinessType() == null ? null
                            : stageOrderWrapper.getBusinessType().name());
                    stagePlanBO.setPrinciple(stagePlan.getPrincipal());
                    stagePlanBO.setFirstInterestDate(stageOrderWrapper.getFirstInterestDate());
                    stagePlanBO.setIsEarlySettle(stageOrderWrapper.getIsEarlySettle());
                    stagePlanBO.setLeftPrePaymentFee(stagePlan.getLeftPrepaymentFee());
                    stagePlanBO.setRepaidAt(stagePlan.getRepaidAt());
                    stagePlanBO.setRepaymentDate(stagePlan.getRepaymentDate());
                    stagePlanBO.setStageTotal(stageOrderWrapper.getTotalStage());
                    stagePlanBO.setStatus(stagePlan.getLendStatus());
                    stagePlanBO.setExceedStatus(stagePlan.getExceedStatus());
                    stagePlanBO.setDeductType(stagePlan.getDeductType());
                    stagePlanBOList.add(stagePlanBO);
                }
            });
        });

        for (StagePlanBO stagePlanBO : stagePlanBOList) {
            if (StageOrderStatus.EXCEED.name().equals(stagePlanBO.getStatus())
                    || StageOrderStatus.LENDING.name().equals(stagePlanBO.getStatus())) {
                List<StagePlanBO> stageOrderList =
                        stagePlanBoMap.computeIfAbsent(stagePlanBO.getOrderNo(), list -> Lists.newArrayList());

                stageOrderList.add(stagePlanBO);
                stagePlanGroup.put(stagePlanBO.getOrderNo(), stageOrderList);
            }
        }
        return stagePlanGroup;
    }

    /**
     * 查询billPlans
     *
     * @param repayTrialReq repayTrialReq
     * @return BillQueryResp
     */
    private List<BillDetailBo> queryBillPlans(RepayTrialReq repayTrialReq) {
        List<RepayTrialReq.BillRepayTrial> billRepayTrialList = repayTrialReq.getBillRepayTrialList();
        if (CollectionUtils.isEmpty(billRepayTrialList)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_REQ_NOT_NULL);
        }

        BillQueryReq billQueryReq = buildBillQueryReq(repayTrialReq, billRepayTrialList);
        // 新核心查询账期信息
        BillQueryResp billResp = loanCoreQueryService.listBill(billQueryReq);
        if (billResp == null || CollectionUtils.isEmpty(billResp.getBills())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_PLAN_NOT_FOUND);
        }
        return billResp.getBills();
    }

    /**
     * 构建查询bill请求对象
     *
     * @param repayTrialReq      repayTrialReq
     * @param billRepayTrialList billRepayTrialList
     * @return BillQueryReq
     */
    private BillQueryReq buildBillQueryReq(RepayTrialReq repayTrialReq,
                                           List<RepayTrialReq.BillRepayTrial> billRepayTrialList) {
        String startBillCycle = billRepayTrialList.stream()
                .min(Comparator.comparing(RepayTrialReq.BillRepayTrial::getBillNo)).get().getBillNo();
        String endBillCycle = billRepayTrialList.stream()
                .max(Comparator.comparing(RepayTrialReq.BillRepayTrial::getBillNo)).get().getBillNo();
        BillQueryReq billQueryReq = new BillQueryReq();
        billQueryReq.setUid(repayTrialReq.getUid());
        billQueryReq.setExcludePayOff(true);
        BillQueryReq.QueryBillCycleRage billCycleRage = new BillQueryReq.QueryBillCycleRage();
        billCycleRage.setStartBillCycle(startBillCycle);
        billCycleRage.setEndingBillCycle(endBillCycle);
        billQueryReq.setQueryBillCycleRage(billCycleRage);
        return billQueryReq;
    }

    /**
     * 根据查询 productconfig 参数组合分类
     *
     * @param
     * @return
     */
    private Map<Map<String, String>, List<StageOrderWrapper>>
    classifByProductQueryConditions(List<StageOrderWrapper> stageOrderWrapperList) {
        Map<Map<String, String>, List<StageOrderWrapper>> ordersMap = Maps.newHashMap();

        for (StageOrderWrapper item : stageOrderWrapperList) {
            Map<String, String> queryConditionMap = Maps.newHashMap();
            queryConditionMap.put("businessType", item.getBusinessType().name());
            queryConditionMap.put("product", item.getProduct() == null ? null : item.getProduct().name());
            queryConditionMap.put("bank", item.getBank().name());
            queryConditionMap.put("totalStage", String.valueOf(item.getTotalStage()));
            queryConditionMap.put("channel", item.getChannel());

            List<StageOrderWrapper> infos = ordersMap.computeIfAbsent(queryConditionMap, list -> Lists.newArrayList());
            infos.add(item);
            ordersMap.put(queryConditionMap, infos);
        }
        return ordersMap;
    }

    private List<StageOrderWrapper> getStageOrderByOrderNoList(String uid, List<String> orderNoList) {
        return loanClient.getOrderDetailByConditions(uid, null, orderNoList,
                Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name()));
    }

    private AccountWrapper getOverPayAmount(RepayTrialContext repayTrialContext) {
        // 获取accountbalance数据
        List<AccountWrapper> accountBalanceResps = getAccountBalanceResp(repayTrialContext);
        Optional<AccountWrapper> optional =
                accountBalanceResps.stream().filter(gbr -> gbr.getAccountType() == AccountTypeEnum.DEBIT).findFirst();
        return optional.orElse(null);
    }

    private List<AccountWrapper> getAccountBalanceResp(RepayTrialContext repayTrialContext) {
        return accountClient.getAccount(repayTrialContext.getUid(), AccountTypeEnum.DEBIT, null);
    }
}
