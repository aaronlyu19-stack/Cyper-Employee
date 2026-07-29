package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductTrailService;
import cn.caijiajia.accountingoperation.bo.trail.TrailCommonReq;
import cn.caijiajia.accountingoperation.bo.trail.TrailCommonResp;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionInput;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.StageOrderWrapper;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.RepayEnum;
import cn.caijiajia.accountingoperation.constant.StageOrderStatusEnum;
import cn.caijiajia.accountingoperation.service.impl.resolver.deduction.StagePlanResolver;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 新版试算服务
 * <p>
 * 提供还款试算、灰度路由、订单信息查询等功能。
 * 支持人工扣款、线下还款、灵活还款等多种还款场景的试算。
 * </p>
 *
 * @author lilongsheng
 * @date 2020/1/6
 */
@Component
@Slf4j
public class NewTrialService {

    @Autowired
    private RepayFeignClient repayFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private StagePlanResolver stagePlanResolver;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private ManualDeductTrailService manualDeductTrailService;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private ProductConfigService productConfigService;

    /**
     * 构建路由新版试算（已废弃）
     * <p>
     * 根据订单信息判断是否走新版试算逻辑：
     * 1. 随借随还产品根据灰度配置判断是否调用RE试算
     * 2. 其他订单根据AO灰度和RE灰度判断
     * </p>
     *
     * @param uid 用户ID
     * @param ordersInfo 订单信息
     * @param repayEnum 还款类型
     * @return 试算结果，如果不走新版试算则返回null
     * @deprecated 使用新的试算方法
     */
    @Deprecated
    public RepayTrialResp buildRouteNewTrial(String uid, OrdersInfo ordersInfo, RepayEnum repayEnum) {
        if (!isEarlySettlementFlag(ordersInfo)&&!BankEnum.CCICBANK.name().equals(ordersInfo.getBank())) {
            return null;
        }

        // 随借随还订ANY_REPAY单直接走RE
        if (ProductEnum.ANY_REPAY.name().equals(ordersInfo.getProduct())) {
            Map<String, Object> manualGrayTrial = configs.getManualGrayTrial();
            Object anyRepay = manualGrayTrial.get("anyRepay");
            if (!Objects.isNull(anyRepay) && Integer.valueOf(anyRepay.toString()) == 1) {
                log.debug("随借随还订单{}直接调用RE", ordersInfo.getOrderNo());
                return buildRepayTrialReq(uid, ordersInfo);
            }
        }

        if (isAOGrayFlag(uid, ordersInfo, repayEnum) && isNewTrial(uid, ordersInfo)) {
            return repayTrial(uid, ordersInfo);
        }
        return null;
    }

    /**
     * 执行还款试算
     * <p>
     * 对海尔银行订单进行特殊处理，校验是否可以提前结清，
     * 然后调用还款引擎进行试算。
     * </p>
     *
     * @param uid 用户ID
     * @param ordersInfo 订单信息
     * @return 还款试算结果
     */
    public RepayTrialResp repayTrial(String uid, OrdersInfo ordersInfo) {
        if (ordersInfo.getBank().equals(BankEnum.HAIER.name())) {
            // 能否提前结清
            OrderInfo orderInfo = BeanCopyUtil.depthCopy(ordersInfo, OrderInfo.class);
            stagePlanResolver.canAdvanceSettle(orderInfo);
        }
        return buildRepayTrialReq(uid, ordersInfo);
    }

    /**
     * 构建还款试算请求并调用还款引擎
     *
     * @param uid 用户ID
     * @param ordersInfo 订单信息
     * @return 还款试算结果
     */
    private RepayTrialResp buildRepayTrialReq(String uid, OrdersInfo ordersInfo) {
        cn.caijiajia.repayengine.common.req.RepayTrialReq repayTrialReq = new cn.caijiajia.repayengine.common.req.RepayTrialReq();
        repayTrialReq.setUid(uid);
        repayTrialReq.setRepayCategory(RepayCategory.STAGE);
        // 按分期还，据repayengine说，传分期的left_amount
        int totalLeftAmount = ordersInfo.getPlanInfoList().stream().mapToInt(OrdersInfo.PlanInfo::getLeftAmount).sum();
        repayTrialReq.setRepayAmount(totalLeftAmount);
        repayTrialReq.setBizSerial(UUID.randomUUID().toString());
        List<RepayTrialReq.StageRepayTrial> stageRepayTrials = Lists.newArrayList();
        ordersInfo.getPlanInfoList().forEach(k -> {
            RepayTrialReq.StageRepayTrial stageRepayTrial = new RepayTrialReq.StageRepayTrial();
            stageRepayTrial.setStageOrderNo(ordersInfo.getOrderNo());
            stageRepayTrial.setStageNo(k.getStageNo());
            stageRepayTrial.setStagePlanNo(k.getStagePlanNo());
            stageRepayTrials.add(stageRepayTrial);
        });
        repayTrialReq.setStageRepayTrialList(stageRepayTrials);
        repayTrialReq.setBillRepayTrialList(null);

        return repayFeignClient.repayTrial(repayTrialReq);
    }
    /**
     * 提交还款试算
     * <p>
     * 支持多订单打包还款试算，根据输入金额和订单信息计算试算结果
     * </p>
     *
     * @param uid 用户ID
     * @param ordersInfos 订单列表
     * @param amount 还款金额
     * @return 还款试算结果
     */
    public RepayTrialResp submitRepayTrial(String uid, List<OrdersInfo> ordersInfos,int amount) {
        cn.caijiajia.repayengine.common.req.RepayTrialReq repayTrialReq = new cn.caijiajia.repayengine.common.req.RepayTrialReq();
        repayTrialReq.setUid(uid);
        repayTrialReq.setRepayCategory(RepayCategory.STAGE);
        repayTrialReq.setBizSerial(UUID.randomUUID().toString());
        List<RepayTrialReq.StageRepayTrial> stageRepayTrials = Lists.newArrayList();
        int totalLeftAmount = 0;
        for (OrdersInfo ordersInfo : ordersInfos) {
            for (OrdersInfo.PlanInfo planInfo : ordersInfo.getPlanInfoList()) {
                RepayTrialReq.StageRepayTrial stageRepayTrial = new RepayTrialReq.StageRepayTrial();
                stageRepayTrial.setStageOrderNo(ordersInfo.getOrderNo());
                stageRepayTrial.setStageNo(planInfo.getStageNo());
                stageRepayTrial.setStagePlanNo(planInfo.getStagePlanNo());
                totalLeftAmount += planInfo.getLeftAmount();
                stageRepayTrials.add(stageRepayTrial);
            }
        }
        // 按分期还，据repayengine说，传分期的left_amount
        repayTrialReq.setRepayAmount(Math.min(totalLeftAmount, amount));
        repayTrialReq.setStageRepayTrialList(stageRepayTrials);
        repayTrialReq.setBillRepayTrialList(null);
        return repayFeignClient.repayTrial(repayTrialReq);
    }

    /**
     * 海尔银行订单校验
     * <p>
     * 检查订单列表中的海尔银行订单是否满足提前结清条件
     * </p>
     *
     * @param ordersInfos 订单列表
     */
    public void haiErBankCheck(List<OrdersInfo> ordersInfos) {
        for (OrdersInfo ordersInfo : ordersInfos) {
            if (ordersInfo.getBank().equals(BankEnum.HAIER.name())) {
                // 能否提前结清
                OrderInfo orderInfo = BeanCopyUtil.depthCopy(ordersInfo, OrderInfo.class);
                stagePlanResolver.canAdvanceSettle(orderInfo);
            }
        }
    }

    /**
     * 判断是否使用新版试算
     * <p>
     * 与repayengine还款试算一致
     * 提前结清：非逾期、包含最后一期
     * aSwitch = 0 走正常的人工扣款逻辑
     * aSwitch = 1 走AO的灰度(对于多订单，校验uid；单订单可以校验订单号)，后走RE的灰度控制
     * aSwitch = 2 走RE的灰度控制
     * </p>
     *
     * @param uid 用户ID
     * @param ordersInfo 订单信息
     * @return 是否使用新版试算
     */
    public Boolean isNewTrial(String uid, OrdersInfo ordersInfo) {
        List<StageOrderWrapper> stageOrderWrapperList = getOrderDetailByConditions(uid, null, Lists.newArrayList(ordersInfo.getOrderNo()), null);
        List<GrayRouteOrderInfo> orderInfos = Lists.newArrayList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            GrayRouteOrderInfo grayRouteOrderInfo = GrayRouteOrderInfo
                    .builder()
                    .firstInterestDate(stageOrderWrapper.getFirstInterestDate())
                    .bankAssertIdList(Lists.newArrayList(new StringBuffer(stageOrderWrapper.getBank().name()).append("-").append(stageOrderWrapper.getAssetId()).toString()))
                    .repaymentBankList(Lists.newArrayList(stageOrderWrapper.getBank().name()))
                    .build();
            orderInfos.add(grayRouteOrderInfo);
        });

        return GrayRoute.repayUseBizFlow(configs, uid, null, Constants.BY_STAGE_PLAN, orderInfos);

    }

    /**
     * 判断是否命中AO灰度开关
     * <p>
     * aSwitch = 0 走正常的人工扣款逻辑
     * aSwitch = 1 走AO的灰度(对于多订单，校验uid；单订单可以校验订单号)，后走RE的灰度控制
     * aSwitch = 2 走RE的灰度控制
     * </p>
     *
     * @param uid 用户ID
     * @param ordersInfo 订单信息
     * @param repayEnum 还款类型
     * @return 是否命中AO灰度
     */
    private Boolean isAOGrayFlag(String uid, OrdersInfo ordersInfo, RepayEnum repayEnum) {
        Map<String, Object> manualGrayTrial = configs.getManualGrayTrial();
        if (!Objects.isNull(manualGrayTrial)) {
            int aSwitch = 0;
            switch (repayEnum) {
                case MANUAL_DEDUCT:
                    aSwitch = Integer.parseInt(manualGrayTrial.get("switch").toString());
                    if (aSwitch == 0) {
                        return false;
                    } else if (aSwitch == 1) {
                        List<String> uids = (List<String>) manualGrayTrial.get("uid");
                        List<String> orderNos = (List<String>) manualGrayTrial.get("orderNo");
                        if (uids.contains(uid) || isNewTrialOrder(orderNos, ordersInfo)) {
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return true;
                    }
                case OFFLINE_REPAY:
                    aSwitch = Integer.parseInt(manualGrayTrial.get("offlineRepaySwtich").toString());
                    if (aSwitch == 0) {
                        return false;
                    }  else {
                        return true;
                    }
                default:
                    throw new CjjClientException(12001, "请核对还款方式");
            }


        }
        return false;
    }

    /**
     * 判断订单号是否在新版试算白名单中
     *
     * @param orderNos 订单号白名单
     * @param ordersInfo 订单信息
     * @return 是否在白名单中
     */
    private boolean isNewTrialOrder(List<String> orderNos, OrdersInfo ordersInfo) {
        if (orderNos.contains(ordersInfo.getOrderNo())) {
            return true;
        } else {
            return false;
        }

    }

    /**
     * 根据条件查询订单详情
     *
     * @param uid 用户ID
     * @param businessTypeList 业务类型列表
     * @param orderNoList 订单号列表
     * @param status 订单状态列表
     * @return 订单详情列表
     */
    private List<StageOrderWrapper> getOrderDetailByConditions(String uid, List<String> businessTypeList, List<String> orderNoList, List<String> status) {
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();

        StageOrdersResp response = loanFeignClientProxy.getOrdersInfo(uid, businessTypeList, orderNoList, status, Boolean.TRUE, Boolean.FALSE);
        if (response == null || CollectionUtils.isEmpty(response.getOrdersInfoList())) {
            log.warn("订单不存在，UID = " + uid + ",订单号 = " + JSONObject.toJSONString(orderNoList));
            throw new CjjClientException(1001, "系统忙不过来啦，稍等一下");
        }
        response.getOrdersInfoList().forEach(ordersInfo -> {
            StageOrderWrapper stageOrderWrapper = StageOrderWrapper.builder().build();
            stageOrderWrapper.setTotalStage(ordersInfo.getStage());
            stageOrderWrapper.setPayOffDate(ordersInfo.getSettleDate());
            stageOrderWrapper.setUid(ordersInfo.getUid());
            //modelMapper.map(ordersInfo, stageOrderWrapper);
            stageOrderWrapper.setFirstInterestDate(ordersInfo.getFirstInterestDate());
            BeanUtils.copyProperties(ordersInfo, stageOrderWrapper);
            stageOrderWrapper.setBusinessType(BusinessTypeEnum.valueOf(ordersInfo.getBusinessType()));
            stageOrderWrapper.setProduct(ordersInfo.getProduct() != null ? ProductEnum.valueOf(ordersInfo.getProduct()) : null);
            stageOrderWrapper.setBank(BankEnum.valueOf(ordersInfo.getBank()));
            stageOrderWrapper.setTotalStage(ordersInfo.getStage());
            stageOrderWrapper.setPrincipal(ordersInfo.getPrincipal());
            stageOrderWrapper.setPlanInfoList(ordersInfo.getPlanInfoList());
            List<StageOrderWrapper.StagePlan> stagePlanList = Lists.newArrayList();
            for (OrdersInfo.PlanInfo item : ordersInfo.getPlanInfoList()) {
                StageOrderWrapper.StagePlan stagePlan = StageOrderWrapper.StagePlan.builder().build();
                BeanUtils.copyProperties(item, stagePlan);
                stagePlanList.add(stagePlan);
            }
            stageOrderWrapper.setStagePlanList(stagePlanList);
            stageOrderWrapperList.add(stageOrderWrapper);
        });
        return stageOrderWrapperList;
    }

    /**
     * 判断是否为提前结清（已废弃）
     * <p>
     * 判断条件：
     * 1. 包含最后一期
     * 2. 所有分期都未到还款日（提前还款）
     * </p>
     *
     * @param ordersInfo 订单信息
     * @return 是否提前结清
     * @deprecated 使用新的结清判断逻辑
     */
    @Deprecated
    public boolean isEarlySettlementFlag(OrdersInfo ordersInfo) {
        boolean haveLastStageFlag = false;
        boolean isEarly = true;
        for (OrdersInfo.PlanInfo v : ordersInfo.getPlanInfoList()) {
            boolean isBeforeNow = new DateTime(v.getRepaymentDate()).withTimeAtStartOfDay().isBefore(new DateTime().withTimeAtStartOfDay());
            if (isBeforeNow) {
                isEarly = false;
                break;
            }
            if (ordersInfo.getStage().intValue() == v.getStageNo()) {
                haveLastStageFlag = true;
            }
        }
        return haveLastStageFlag && isEarly;
    }

    /**
     * 构建人工扣款路由新版试算
     * <p>
     * 根据人工扣款输入信息，查询订单并过滤指定分期计划，
     * 然后调用新版试算逻辑
     * </p>
     *
     * @param manualDeductionInput 人工扣款输入参数
     * @return 试算结果
     */
    public RepayTrialResp buildDeductRouteNewTrial(ManualDeductionInput manualDeductionInput) {
        StageOrdersReq stageOrdersReq = StageOrdersReq.builder()
                .orderNo(Lists.newArrayList(manualDeductionInput.getOrderNo()))
                .includePlan(true)
                .build();
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(stageOrdersReq);
        if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            throw new CjjClientException(12001, "根据订单号找不到对应订单信息");
        }
        List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
        OrdersInfo ordersInfo = ordersInfoList.get(0);
        ordersInfo.getPlanInfoList().removeIf(v -> !manualDeductionInput.getStagePlanNoList().contains(v.getStagePlanNo()));
        return buildRouteNewTrial(manualDeductionInput.getUid(), ordersInfo, RepayEnum.MANUAL_DEDUCT);
    }

    /**
     * 通用试算入口
     * <p>
     * 支持灵活还款和非灵活还款产品的试算，
     * 自动拆分逾期和未逾期分期进行试算
     * </p>
     *
     * @param requestOrderInfoList 待试算订单信息列表
     * @param uid 用户ID
     * @param trailDate 试算日期
     * @param submitRepayAmount 提交还款金额
     * @return 试算结果
     */
    public TrailCommonResp callTrailCommonMethod(List<TrailOrderInfo> requestOrderInfoList, String uid, Date trailDate,
                                                 Integer submitRepayAmount) {
        return callTrailCommonMethod(requestOrderInfoList, uid, trailDate, submitRepayAmount, null);
    }

    /**
     * 通用试算入口（支持扩展信息）
     * <p>
     * 支持灵活还款和非灵活还款产品的试算，
     * 自动拆分逾期和未逾期分期进行试算，
     * 支持传入扩展信息
     * </p>
     *
     * @param requestOrderInfoList 待试算订单信息列表
     * @param uid 用户ID
     * @param trailDate 试算日期
     * @param submitRepayAmount 提交还款金额
     * @param extInfo 扩展信息
     * @return 试算结果
     */
    public TrailCommonResp callTrailCommonMethod(List<TrailOrderInfo> requestOrderInfoList, String uid, Date trailDate,
                                                 Integer submitRepayAmount, JSONObject extInfo){
        TrailCommonResp trailCommonResp = new TrailCommonResp();
        if(CollectionUtils.isEmpty(requestOrderInfoList) || StringUtils.isBlank(uid) || trailDate == null){
            return trailCommonResp;
        }
        TrailCommonReq  trailCommonReq = new TrailCommonReq();
        trailCommonReq.setRequestOrderInfoList(requestOrderInfoList);
        trailCommonReq.setTrailDate(trailDate);
        trailCommonReq.setUid(uid);
        trailCommonReq.setExtraInfo(extInfo);
        buildTrailCommonReq(trailCommonReq);

        List<TrailOrderInfo> trailOrderInfos = trailCommonReq.getRequestOrderInfoList();
        List<TrailOrderInfo> trailOrderInfosNew = filterPayOffOrderInfo(trailCommonReq, trailOrderInfos);

        // TODO 不能每次试算都用submitRepayAmount，每次试算金融应为【剩余金额-上一次试算使用金额】，但因现有场景不存在输金额试算且需要拆分试算的情况，可先不改；
        /*
        1。灵活还款不支持打包还款
        2。非灵活还款-人工扣款-逾期试算：可以输金额，但不需要拆分试算
        3。非灵活还款-人工扣款-结清试算：不可以输金额，需要拆分逾期非逾期试算
        4。非灵活还款-预约还款：预约时不输金额，需要拆分逾期非逾期试算
         */
        // 灵活还款产品试算
        List<TrailPlanInfoBo> trialResult = freeRepayPlanTrial(trailOrderInfosNew, trailCommonReq, submitRepayAmount);
        // 非灵活还款产品试算
        List<TrailPlanInfoBo> noFreeRepayTrialResult = normalOrderTrial(trailOrderInfosNew, trailCommonReq, submitRepayAmount);
        trialResult.addAll(noFreeRepayTrialResult);

        trailCommonResp.setOverDueOrderInfoList(getOverduePlans(trailOrderInfosNew, trailCommonReq.getPlanInfoMap()));
        trailCommonResp.setUnDueOrderInfoList(getUnOverduePlans(trailOrderInfosNew, trailCommonReq.getPlanInfoMap()));
        trailCommonResp.setTrailPlanInfoBos(trialResult);
        return trailCommonResp;

    }

    /**
     * 非灵活还款产品试算
     * <p>
     * 将订单分为逾期和未逾期两部分，分别进行试算
     * </p>
     *
     * @param trailOrderInfosNew 待试算订单列表（已过滤结清分期）
     * @param trailCommonReq 试算请求对象
     * @param submitRepayAmount 提交还款金额
     * @return 试算结果列表
     */
    private List<TrailPlanInfoBo> normalOrderTrial(List<TrailOrderInfo> trailOrderInfosNew, TrailCommonReq trailCommonReq, Integer submitRepayAmount) {
        // 过滤非灵活还款产品
        List<TrailOrderInfo> noFreeRepayOrders = trailOrderInfosNew.stream().filter(e->{
            OrdersInfo ordersInfo = trailCommonReq.getOrdersInfoMap().get(e.getOrderNo());
            return !productConfigService.isFreeRepayProduct(ordersInfo.getProductCd());
        }).collect(Collectors.toList());
        List<TrailPlanInfoBo> trailPlanInfoBos = Lists.newArrayList();
        // 非灵活还款产品，逾期部分试算
        List<TrailOrderInfo> overDueOrderInfoList = getOverduePlans(noFreeRepayOrders, trailCommonReq.getPlanInfoMap());
        trailPlanInfoBos.addAll(manualDeductTrailService.callFeecalculatorTrail(trailCommonReq, overDueOrderInfoList, submitRepayAmount));
        // 非灵活还款产品，未逾期部分试算
        List<TrailOrderInfo> unDueOrderInfoList = getUnOverduePlans(noFreeRepayOrders, trailCommonReq.getPlanInfoMap());
        trailPlanInfoBos.addAll(manualDeductTrailService.callFeecalculatorTrail(trailCommonReq, unDueOrderInfoList, submitRepayAmount));
        return trailPlanInfoBos;
    }

    /**
     * 灵活还款产品试算
     * <p>
     * 灵活还款产品不需要拆分逾期和未逾期，统一进行试算。
     * 如果没有指定还款金额，则按照所选分期的剩余金额总和进行试算。
     * </p>
     *
     * @param trailOrderInfosNew 待试算订单列表（已过滤结清分期）
     * @param trailCommonReq 试算请求对象
     * @param submitRepayAmount 提交还款金额
     * @return 试算结果列表
     */
    private List<TrailPlanInfoBo> freeRepayPlanTrial(List<TrailOrderInfo> trailOrderInfosNew, TrailCommonReq trailCommonReq, Integer submitRepayAmount) {
        // 筛选出灵活还款产品
        List<TrailOrderInfo> freeRepayOrders =  trailOrderInfosNew.stream().filter(e->{
            OrdersInfo ordersInfo = trailCommonReq.getOrdersInfoMap().get(e.getOrderNo());
            return productConfigService.isFreeRepayProduct(ordersInfo.getProductCd());
        }).collect(Collectors.toList());

        if(submitRepayAmount == null) {
            if (CollectionUtils.isNotEmpty(freeRepayOrders)) {
                //灵活还款订单提交分期号获取
                List<String> freeRepayPlanNos = freeRepayOrders.stream().map(TrailOrderInfo::getStagePlanNo).distinct().collect(Collectors.toList());
                submitRepayAmount = 0;
                // 临时兼容，包含灵活还款订单时，按指定分期金额byAmount提交试算
                for (Map.Entry<String, OrdersInfo.PlanInfo> planInfoEntry : trailCommonReq.getPlanInfoMap().entrySet()) {
                    if(freeRepayPlanNos.contains(planInfoEntry.getKey())) {
                        OrdersInfo.PlanInfo plan = planInfoEntry.getValue();
                        submitRepayAmount += plan.getLeftAmount();
                    }
                }
            }
        }

        // 灵活还款产品试算时，不需要拆分逾期非逾期
        return manualDeductTrailService.callFeecalculatorTrail(trailCommonReq, freeRepayOrders, submitRepayAmount);
    }

    /**
     * 获取未逾期分期列表
     * <p>
     * 过滤出未结清且还款日期大于等于当前日期的分期
     * </p>
     *
     * @param noFreeRepayOrders 非灵活还款订单列表
     * @param planInfoMap 分期计划映射表
     * @return 未逾期分期列表
     */
    private static List<TrailOrderInfo> getUnOverduePlans(List<TrailOrderInfo> noFreeRepayOrders, Map<String, OrdersInfo.PlanInfo> planInfoMap) {
        return noFreeRepayOrders.stream()
                .filter(item -> !StageOrderStatusEnum.PAY_OFF.name().equals(planInfoMap.get(item.getStagePlanNo()).getLendStatus())
                        && DateUtil.compareDate(planInfoMap.get(item.getStagePlanNo()).getRepaymentDate(), new Date()) >=0).collect(Collectors.toList());
    }

    /**
     * 获取逾期分期列表
     * <p>
     * 过滤出未结清且还款日期小于当前日期的分期
     * </p>
     *
     * @param noFreeRepayOrders 非灵活还款订单列表
     * @param planInfoMap 分期计划映射表
     * @return 逾期分期列表
     */
    private static List<TrailOrderInfo> getOverduePlans(List<TrailOrderInfo> noFreeRepayOrders, Map<String, OrdersInfo.PlanInfo> planInfoMap) {
        return noFreeRepayOrders.stream()
                .filter(item -> !StageOrderStatusEnum.PAY_OFF.name().equals(planInfoMap.get(item.getStagePlanNo()).getLendStatus())
                        && DateUtil.compareDate(planInfoMap.get(item.getStagePlanNo()).getRepaymentDate(), new Date()) <0).collect(Collectors.toList());
    }

    /**
     * 过滤结清分期
     * <p>
     * 从待试算订单列表中过滤掉已结清的分期，
     * 只保留状态为LENDING（放款中）的分期
     * </p>
     *
     * @param trailCommonReq 试算请求对象
     * @param trailOrderInfos 待试算订单列表
     * @return 过滤后的订单列表
     */
    protected List<TrailOrderInfo> filterPayOffOrderInfo(TrailCommonReq trailCommonReq, List<TrailOrderInfo> trailOrderInfos){
        log.debug("trailCommonReq = {}, trailOrderInfos = {}", JSON.toJSONString(trailCommonReq), JSON.toJSONString(trailOrderInfos));
        Map<String, OrdersInfo.PlanInfo>planInfoMap = trailCommonReq.getPlanInfoMap();
        List<TrailOrderInfo> trailOrderInfosNew= trailOrderInfos.stream()
                .filter(item -> StageOrderStatus.LENDING.name().equals(planInfoMap.get(item.getStagePlanNo()).getLendStatus())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(trailOrderInfosNew)){
            throw new CjjClientException(12001, "无待还分期，请核对");
        }
        return trailOrderInfosNew;

    }

    /**
     * 构建试算请求对象
     * <p>
     * 根据订单号查询订单详情，并构建订单信息和分期计划的映射关系
     * </p>
     *
     * @param trailCommonReq 试算请求对象，包含订单号列表等信息
     */
    private void buildTrailCommonReq(TrailCommonReq trailCommonReq){

        List<String> orderNoList = trailCommonReq.getRequestOrderInfoList().stream().map(TrailOrderInfo::getOrderNo).distinct().collect(Collectors.toList());

        StageOrdersResp stageOrdersResp = manualDeductCommonService.queryOrderInfo(trailCommonReq.getUid(), orderNoList);
        log.debug("stageOrdersResp = {}", JSON.toJSONString(stageOrdersResp));
        if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            throw new CjjClientException(12001, String.format("该订单号[%s]查找不到对应订单信息", orderNoList));
        }
        Map<String, OrdersInfo> ordersInfoMap = stageOrdersResp.getOrdersInfoList().stream()
                .collect(Collectors.toMap(OrdersInfo::getOrderNo, Function.identity()));
        trailCommonReq.setOrdersInfoMap(ordersInfoMap);
        Map<String, OrdersInfo.PlanInfo> planInfoMap = new HashMap<>();
        stageOrdersResp.getOrdersInfoList().forEach(v ->{
            v.getPlanInfoList().forEach(p ->{
                planInfoMap.put(p.getStagePlanNo(), p);
            });
        });
        trailCommonReq.setPlanInfoMap(planInfoMap);

    }
}
