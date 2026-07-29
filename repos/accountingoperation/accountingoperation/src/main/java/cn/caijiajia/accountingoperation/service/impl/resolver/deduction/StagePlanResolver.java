package cn.caijiajia.accountingoperation.service.impl.resolver.deduction;

import cn.caijiajia.accountingoperation.bo.manualdeduction.RepaymentTrialFees;
import cn.caijiajia.accountingoperation.common.bo.DefaultDebitCardBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionInput;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.OrderInfoBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.RepaymentTrialInput;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.RepaymentTrialOutput;
import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardOut;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.LoanRepaymentTrialReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.RepayApplySubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.TradeSubmitReq.TradeSubmitReqBuilder;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.configuration.EarlySettleTimePeriodConf;
import cn.caijiajia.accountingoperation.constant.RepayEnum;
import cn.caijiajia.accountingoperation.constant.StageOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.StagePlanStatusEnum;
import cn.caijiajia.accountingoperation.service.CardCommonService;
import cn.caijiajia.accountingoperation.service.ManualDeductionRpcService;
import cn.caijiajia.accountingoperation.service.ManualRepayService;
import cn.caijiajia.accountingoperation.service.NewTrialService;
import cn.caijiajia.accountingoperation.service.dockingcenter.DockingAllocationCenterService;
import cn.caijiajia.accountingoperation.service.impl.querycard.AoCardServiceImpl;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.resolver.deduction.IManualDeductionResolver;
import cn.caijiajia.accountingoperation.service.resolver.deduction.ResolverManager;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountingoperation.util.HaiErRepayHelp;
import cn.caijiajia.bankgateway.common.constant.RepayBalanceType;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.GetStageOrdersReq;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.req.repay.RepayTrialReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp.PlanRepayTrial;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.common.constants.Constants.Error.Client.*;

/**
 * 以分期计划为最小维度的人工扣款相关的 resolver，
 * 如上海银行 v2、随借随还。
 *
 * @author Gintoki-97
 * @version 2019-03-19
 */
@Slf4j
@Service
public class StagePlanResolver implements IManualDeductionResolver, InitializingBean {

    @Autowired
    private ManualDeductionRpcService manualDeductionRpcService;

    @Autowired
    private Configs configs;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private DockingAllocationCenterService dockingAllocationCenterService;

    @Autowired
    private LoanFeignClient loanFeignClient;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private ManualRepayService manualRepayService;

    @Autowired
    private NewTrialService newTrialService;

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;

    @Autowired
    private CardCommonService cardCommonService;

    @Override
    public void afterPropertiesSet() {
        ResolverManager.regisiterResolver(Constants.RESOLVER_STAGE_PLAN, this);
    }

    /**
     * 对以分期计划为维度，进行还款试算。调用 loan
     * 系统的还款试算接口。
     */
    @Override
    public RepaymentTrialOutput resolveRepaymentTrial(RepaymentTrialInput repaymentTrialInput) {
        StageOrdersResp stageOrdersResp;
        // 单订单号查询
        if (StringUtils.isNotBlank(repaymentTrialInput.getOrderNo())) {
            stageOrdersResp = buildOrderRespWithOrderNo(repaymentTrialInput);

        } else {
            // 手机号或客户号查询
            stageOrdersResp = buildOrderRespWithMobileOrCustmoerNo(repaymentTrialInput);
        }

        List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
        //过滤轻资产订单
        ordersInfoList.removeIf(ordersInfo -> AssetAttributeEnum.LIGNT_ASSET
                .equals(fundsPartnerServiceUtil.getAssetAttributeEnumByBank(ordersInfo.getBank())));
        // 页面查询逾期状态过滤
        List<OrdersInfo> targetFilterOrdersInfos = filterExceedOrder(repaymentTrialInput.getExceedStatus(), ordersInfoList);
        if (CollectionUtils.isEmpty(targetFilterOrdersInfos)) {
            return null;
        }

        // 应还欠款试算只有逾期的REPAY
        // 剩余欠款试算所有REST
        buildTargetOrdersWithRepayType(repaymentTrialInput, targetFilterOrdersInfos);
        if (CollectionUtils.isEmpty(targetFilterOrdersInfos)) {
            return null;
        }
        // RE只支持单订单，故需要处理
        List<RepaymentTrialOutput> repaymentTrialOutputs = Lists.newArrayList();
        List<String> oldOrderNos = Lists.newArrayList();
        Map<String, Boolean> orderNoTrialMap = Maps.newHashMap();
        for (OrdersInfo v : targetFilterOrdersInfos) {
            cn.caijiajia.repayengine.common.resp.RepayTrialResp repayTrialRespRe = newTrialService.buildRouteNewTrial(repaymentTrialInput.getUid(), v, RepayEnum.MANUAL_DEDUCT);
            if (Objects.isNull(repayTrialRespRe)) {
                oldOrderNos.add(v.getOrderNo());
                orderNoTrialMap.put(v.getOrderNo(), false);
                continue;
            }
            RepaymentTrialOutput repaymentTrialOutput = convertResponse(transToRepayTrialRespWithRe(repayTrialRespRe), targetFilterOrdersInfos);
            orderNoTrialMap.put(v.getOrderNo(), true);
            repaymentTrialOutput.setNewFlag(true);
            repaymentTrialOutputs.add(repaymentTrialOutput);
        }

        RepaymentTrialOutput repaymentTrialOutputWithRE = transToRepaymentTrialOutputWithList(repaymentTrialOutputs);
        if (!Objects.isNull(repaymentTrialOutputWithRE)) {
            repaymentTrialOutputWithRE.setOrderNoTrialMap(orderNoTrialMap);
        }
        if (CollectionUtils.isEmpty(oldOrderNos)) {
            log.info("人工扣款老逻辑试算订单列表信息:{},新逻辑订单列表信息:{}", null, Objects.isNull(repaymentTrialOutputWithRE) ? null : repaymentTrialOutputWithRE.getOrderInfoList());
            return repaymentTrialOutputWithRE;
        }
        targetFilterOrdersInfos.removeIf(v -> !oldOrderNos.contains(v.getOrderNo()));

        if (CollectionUtils.isEmpty(targetFilterOrdersInfos)) {
            return repaymentTrialOutputWithRE;
        }

        return buildTrialOutput(repaymentTrialInput, targetFilterOrdersInfos, repaymentTrialOutputWithRE);
    }

    public RepaymentTrialOutput buildTrialOutput(RepaymentTrialInput repaymentTrialInput, List<OrdersInfo> targetFilterOrdersInfos, RepaymentTrialOutput repaymentTrialOutputWithRE) {
        RepaymentTrialOutput repaymentTrialOutput = buildHaierSpecial(repaymentTrialInput, targetFilterOrdersInfos);
        if (repaymentTrialOutput != null) {
            buildTargetRepaymentTrialOutputWithMiddleOutPut(repaymentTrialOutput, repaymentTrialOutputWithRE);
            return repaymentTrialOutput;
        }

        LoanRepaymentTrialReq loanRepaymentTrialReq = new LoanRepaymentTrialReq();
        loanRepaymentTrialReq.setUid(repaymentTrialInput.getUid());
        List<String> allPlanNos = Lists.newArrayList();
        targetFilterOrdersInfos.forEach(v -> {
            List<String> planNos = v.getPlanInfoList().stream().map(OrdersInfo.PlanInfo::getStagePlanNo).collect(Collectors.toList());
            allPlanNos.addAll(planNos);
        });
        loanRepaymentTrialReq.setStagePlanNoList(allPlanNos);
        RepayTrialReq repayTrialReq = transToRepayTrialReq(loanRepaymentTrialReq);
        if (CollectionUtils.isEmpty(repayTrialReq.getStagePlanNoList())) {
            List<String> orderNos = targetFilterOrdersInfos.stream().map(OrdersInfo::getOrderNo).collect(Collectors.toList());
            log.warn("分期号为空请核对,订单号：{}", JSON.toJSONString(orderNos));
            throw new CjjClientException(12001, "分期号为空请核对，请核对查询条件");
        }
        RepayTrialResp repayTrialResp = loanFeignClientProxy.repayInfoTrial(repayTrialReq);
        RepaymentTrialOutput commonRepaymentTrialOutput = convertResponse(repayTrialResp, targetFilterOrdersInfos);
        buildTargetRepaymentTrialOutputWithMiddleOutPut(commonRepaymentTrialOutput, repaymentTrialOutputWithRE);
        return commonRepaymentTrialOutput;
    }

    private void buildTargetRepaymentTrialOutputWithMiddleOutPut(RepaymentTrialOutput repaymentTrialOutput, RepaymentTrialOutput repaymentTrialOutputWithRE) {
        if (Objects.isNull(repaymentTrialOutputWithRE)) {
            return;
        }
        repaymentTrialOutput.setLeftAmount(repaymentTrialOutput.getLeftAmount() + repaymentTrialOutputWithRE.getLeftAmount());
        repaymentTrialOutput.setLeftEarlySettleFee(repaymentTrialOutput.getLeftEarlySettleFee() + repaymentTrialOutputWithRE.getLeftEarlySettleFee());
        repaymentTrialOutput.setLeftFee(repaymentTrialOutput.getLeftFee() + repaymentTrialOutputWithRE.getLeftFee());
        repaymentTrialOutput.setLeftInterest(repaymentTrialOutput.getLeftInterest() + repaymentTrialOutputWithRE.getLeftInterest());
        repaymentTrialOutput.setLeftLateFee(repaymentTrialOutput.getLeftLateFee() + repaymentTrialOutputWithRE.getLeftLateFee());
        repaymentTrialOutput.setLeftPrincipal(repaymentTrialOutput.getLeftPrincipal() + repaymentTrialOutputWithRE.getLeftPrincipal());
        repaymentTrialOutput.setLeftWarranty(repaymentTrialOutput.getLeftWarranty() + repaymentTrialOutputWithRE.getLeftWarranty());
        repaymentTrialOutput.setTotalAmount(repaymentTrialOutput.getTotalAmount() + repaymentTrialOutputWithRE.getTotalAmount());
        repaymentTrialOutput.setNewFlag(repaymentTrialOutputWithRE.getNewFlag());
        repaymentTrialOutput.setOrderNoTrialMap(repaymentTrialOutputWithRE.getOrderNoTrialMap());
        List<OrderInfoBo> orderInfoList = repaymentTrialOutput.getOrderInfoList();
        orderInfoList.addAll(repaymentTrialOutputWithRE.getOrderInfoList());
        log.info("人工扣款老逻辑试算订单列表信息:{},新逻辑订单列表信息:{}", orderInfoList, repaymentTrialOutputWithRE.getOrderInfoList());
        repaymentTrialOutput.setOrderInfoList(orderInfoList);
    }

    private RepaymentTrialOutput transToRepaymentTrialOutputWithList(List<RepaymentTrialOutput> repaymentTrialOutputs) {
        if (CollectionUtils.isEmpty(repaymentTrialOutputs)) {
            return null;
        }
        int leftAmount = 0;
        int leftEarlySettleFee = 0;
        int leftFee = 0;
        int leftInterest = 0;
        int leftLateFee = 0;
        int leftPrincipal = 0;
        int leftWarranty = 0;
        int totalAmount = 0;
        List<OrderInfoBo> orderInfoBos = Lists.newArrayList();
        RepaymentTrialOutput repaymentTrialOutput = new RepaymentTrialOutput();
        for (RepaymentTrialOutput v : repaymentTrialOutputs) {
            leftAmount += v.getLeftAmount();
            leftEarlySettleFee += v.getLeftEarlySettleFee();
            leftFee += v.getLeftFee();
            leftInterest += v.getLeftInterest();
            leftLateFee += v.getLeftLateFee();
            leftPrincipal += v.getLeftPrincipal();
            leftWarranty += v.getLeftWarranty();
            totalAmount += v.getTotalAmount();
            orderInfoBos.add(v.getOrderInfoList().get(0));
        }
        RepaymentTrialOutput sourceInfo = repaymentTrialOutputs.get(0);
        repaymentTrialOutput.setCustomerNo(sourceInfo.getCustomerNo());
        repaymentTrialOutput.setDefaultDebitCardId(sourceInfo.getDefaultDebitCardId());
        repaymentTrialOutput.setDefaultDebitCardNo(sourceInfo.getDefaultDebitCardNo());
        repaymentTrialOutput.setIdentificationNo(sourceInfo.getIdentificationNo());
        repaymentTrialOutput.setDebitCardList(sourceInfo.getDebitCardList());
        repaymentTrialOutput.setMobile(sourceInfo.getMobile());
        repaymentTrialOutput.setNewFlag(sourceInfo.getNewFlag());
        repaymentTrialOutput.setName(sourceInfo.getName());
        repaymentTrialOutput.setLeftAmount(leftAmount);
        repaymentTrialOutput.setLeftEarlySettleFee(leftEarlySettleFee);
        repaymentTrialOutput.setLeftFee(leftFee);
        repaymentTrialOutput.setLeftInterest(leftInterest);
        repaymentTrialOutput.setLeftLateFee(leftLateFee);
        repaymentTrialOutput.setLeftPrincipal(leftPrincipal);
        repaymentTrialOutput.setLeftWarranty(leftWarranty);
        repaymentTrialOutput.setTotalAmount(totalAmount);
        repaymentTrialOutput.setOrderInfoList(orderInfoBos);
        return repaymentTrialOutput;

    }

    private RepayTrialResp transToRepayTrialRespWithRe(cn.caijiajia.repayengine.common.resp.RepayTrialResp repayTrialRespRe) {
        RepayTrialResp repayTrialResp = depthCopy(repayTrialRespRe, RepayTrialResp.class);
        repayTrialResp.getPlanRepayTrialList().forEach(v -> {
            v.setUid(repayTrialRespRe.getUid());
            repayTrialRespRe.getPlanRepayTrialList().forEach(k -> {
                if (StringUtils.equals(k.getStagePlanNo(), v.getStagePlanNo())) {
                    v.setAmount(k.getPlanRepayAmount());
                }
            });
        });
        return repayTrialResp;
    }

    private void buildTargetOrdersWithRepayType(RepaymentTrialInput repaymentTrialInput, List<OrdersInfo> targetFilterOrdersInfos) {
        if (Constants.TRADE_BIZ_TYPE_REPAY.equals(repaymentTrialInput.getCalType())) {
            targetFilterOrdersInfos.forEach(v -> {
                if (CollectionUtils.isEmpty(v.getPlanInfoList())) {
                    return;
                }
                Date trialDate = DateUtil.convert2Date(repaymentTrialInput.getTrialDate(), Constants.DATE_FORMAT_SHORT);
//                v.getPlanInfoList().stream().filter(k -> k.getRepaymentDate().getTime() <= trialDate.getTime()).collect(Collectors.toList());
                v.getPlanInfoList().removeIf(k -> k.getRepaymentDate().getTime() > trialDate.getTime());
            });
            targetFilterOrdersInfos.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
        }
    }

    private StageOrdersResp buildOrderRespWithMobileOrCustmoerNo(RepaymentTrialInput repaymentTrialInput) {
        StageOrdersResp stageOrdersResp;
        if (StringUtils.isNotBlank(repaymentTrialInput.getCustomerNo()) || StringUtils.isNotBlank(repaymentTrialInput.getMobile())) {
            String uid = this.manualDeductionRpcService.getUidByTrialInputItems(repaymentTrialInput);
            manualRepayService.validateLoginUserRole(uid);
            StageOrdersReq stageOrdersReq = new StageOrdersReq();
            stageOrdersReq.setUid(uid);
            stageOrdersReq.setIncludePlan(true);
            stageOrdersResp = loanRpcService.getOrdersInfo(stageOrdersReq);
            if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
                throw new CjjClientException(12001, "请正确输入客户号或者手机号");
            }
            repaymentTrialInput.setUid(uid);

        } else {
            throw new CjjClientException(12001, "请输入客户号或者手机号");
        }
        return stageOrdersResp;
    }

    private StageOrdersResp buildOrderRespWithOrderNo(RepaymentTrialInput repaymentTrialInput) {
        StageOrdersResp stageOrdersResp;
        StageOrdersReq stageOrdersReq = new StageOrdersReq();
        stageOrdersReq.setIncludePlan(true);
        stageOrdersReq.setOrderNo(Lists.newArrayList(repaymentTrialInput.getOrderNo()));
        stageOrdersResp = loanRpcService.getOrdersInfo(stageOrdersReq);
        if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            throw new CjjClientException(12001, String.format("该订单号[%s]查找不到对应订单信息", repaymentTrialInput.getOrderNo()));
        } else {
            String uid = stageOrdersResp.getOrdersInfoList().get(0).getUid();
            manualRepayService.validateLoginUserRole(uid);
            repaymentTrialInput.setUid(uid);
        }
        return stageOrdersResp;
    }

    private List<OrdersInfo> filterExceedOrder(String exceedStatus, List<OrdersInfo> ordersInfoList) {
        List<OrdersInfo> filters = ordersInfoList.stream().filter(v -> {
            if (StringUtils.equals(v.getLendStatus(), StageOrderStatusEnum.LENDING.name())) {
                return true;
            } else {
                return StringUtils.equals(v.getLendStatus(), StageOrderStatusEnum.EXCEED.name());
            }

        }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filters)) {
            return null;
        }
        filters.forEach(v -> v.getPlanInfoList().removeIf(k -> !cn.caijiajia.accountingoperation.constant.Constants.STAGE_PLAN_STATUS_SHOW.contains(k.getLendStatus())));
        filters.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
        if (CollectionUtils.isEmpty(filters)) {
            return null;
        }
        if (StringUtils.isNotBlank(exceedStatus)) {
            if (StringUtils.equals(exceedStatus, Constants.ALL)) {
                return filters;
            } else if (StringUtils.equals(exceedStatus, Constants.EXCEED)) {
                return filters.stream().filter(v -> !StringUtils.equals(Constants.M0, v.getExceedStatus())).collect(Collectors.toList());

            } else {
                return filters.stream().filter(v -> StringUtils.equals(v.getExceedStatus(), exceedStatus)).collect(Collectors.toList());
            }
        } else {
            return filters;
        }
    }

    private RepaymentTrialOutput buildHaierSpecial(RepaymentTrialInput repaymentTrialInput, List<OrdersInfo> targetFilterOrdersInfos) {
        // 海尔规则校验
        // 海尔的剩余欠款试算只能使用于订单号且LENDING的订单
        if (StringUtils.isBlank(repaymentTrialInput.getOrderNo())) {
            targetFilterOrdersInfos = targetFilterOrdersInfos.stream().filter(v -> !StringUtils.equals(BankEnum.HAIER.name(), v.getBank())).collect(Collectors.toList());
        }

        if (CollectionUtils.isEmpty(targetFilterOrdersInfos)) {
            return null;
        }

        if (targetFilterOrdersInfos.size() == 1 && targetFilterOrdersInfos.get(0).getBank().equals(BankEnum.HAIER.name())) {
            if ((configs.getHaiErEarlySettleTrialSwitch() == 1)
                    && Constants.TRIAL_TYPE_REST.equals(repaymentTrialInput.getCalType())
                    && (!StringUtils.isBlank(repaymentTrialInput.getOrderNo()))) {

                OrdersInfo ordersInfo = targetFilterOrdersInfos.get(0);
                OrderInfo orderInfo = depthCopy(ordersInfo, OrderInfo.class);
                if (!orderInfo.getLendStatus().equals(StageOrderStatusEnum.LENDING.name())) {
                    log.info("订单{}状态不满足lending", orderInfo.getOrderNo());
                    return null;
                }
                log.info("海尔订单尝试调用prerepay试算,订单号:{}", orderInfo.getOrderNo());
                PreRepayResp preRepayResp = haierManualDeductionTrail(orderInfo);
                if (preRepayResp == null) {
                    throw new CjjClientException(2007, HAI_ER_TRAIL_NO_RESULT);
                }

                // 提取 利息 及 提前结清手续费
                Map<String, Integer> haierTrial = preRepayResp.getAmountDetailList().stream()
                        .filter(amountDetail -> amountDetail.getRepayBalanceType().equals(RepayBalanceType.INTEREST.name()) ||
                                amountDetail.getRepayBalanceType().equals(RepayBalanceType.EARLY_SETTLE_FEE.name()))
                        .collect(Collectors.toMap(PreRepayResp.AmountDetail::getRepayBalanceType, PreRepayResp.AmountDetail::getAmount));

                LoanRepaymentTrialReq loanRepaymentTrialReq = buildRepaymentTrialReq(repaymentTrialInput, orderInfo, haierTrial);

                // 发起分期计划的试算请求
                RepayTrialReq repayTrialReq = transToRepayTrialReq(loanRepaymentTrialReq);
                if (CollectionUtils.isEmpty(repayTrialReq.getStagePlanNoList())) {
                    List<String> orderNos = targetFilterOrdersInfos.stream().map(OrdersInfo::getOrderNo).collect(Collectors.toList());
                    log.warn("分期号为空请核对,订单号：{}", JSON.toJSONString(orderNos));
                    throw new CjjClientException(12001, "分期号为空请核对，请核对查询条件");
                }
                RepayTrialResp repayTrialResp = loanFeignClientProxy.repayInfoTrial(repayTrialReq);
                if (Objects.isNull(repayTrialResp.getRepayAmount())) {
                    throw new CjjClientException(12001, String.format("海尔订单「%s」试算应还金额为空", orderInfo.getOrderNo()));
                }

                // loan中订单 计划应还总金额
                Integer leftTotalAmount = orderInfo.getPlanInfoList().stream()
                        .map(OrderInfo.PlanInfo::getAmount)
                        .reduce(0, Integer::sum);

                // 海尔消金试算实际还款总金额
                Integer repayAmount = preRepayResp.getRepayAmount();
                // 需要多扣用户的钱：资方试算应还款总额 - loan订单中（所有分期剩余利息 + 剩余本金 + 剩余保费）
                Integer differenceAmount = repayAmount - leftTotalAmount;

                // ~ 转换响应数据
                OrdersInfo ordersInfo1 = depthCopy(orderInfo, OrdersInfo.class);
                RepaymentTrialOutput repaymentTrialOutput = this.convertResponse(repayTrialResp, Lists.newArrayList(ordersInfo1));
                if (Objects.isNull(repaymentTrialOutput)) {
                    return null;
                }
                OrderInfoBo orderInfoBo = repaymentTrialOutput.getOrderInfoList().get(0);
                orderInfoBo.setDifferenceAmount(differenceAmount);
                repaymentTrialOutput.setLeftEarlySettleFee(haierTrial.get(RepayBalanceType.EARLY_SETTLE_FEE.name()));
                return repaymentTrialOutput;
            }
        }
        return null;
    }

    private LoanRepaymentTrialReq buildRepaymentTrialReq(RepaymentTrialInput repaymentTrialInput, OrderInfo orderInfo, Map<String, Integer> haierTrial) {
        LoanRepaymentTrialReq loanRepaymentTrialReq = new LoanRepaymentTrialReq();
        loanRepaymentTrialReq.setUid(repaymentTrialInput.getUid());
        List<String> planNos = orderInfo.getPlanInfoList().stream().map(OrderInfo.PlanInfo::getStagePlanNo).collect(Collectors.toList());
        loanRepaymentTrialReq.setStagePlanNoList(planNos);
        // 利息
        loanRepaymentTrialReq.setLeftEarlySettleFee(haierTrial.get(RepayBalanceType.INTEREST.name()));
        // 提前结清手续费
        loanRepaymentTrialReq.setEarlySettleFee(haierTrial.get(RepayBalanceType.EARLY_SETTLE_FEE.name()));
        // 提前结清标识
        loanRepaymentTrialReq.setEarlySettle(true);
        return loanRepaymentTrialReq;
    }

    public static <T> T depthCopy(Object src, Class<T> entity) {
        return JSON.parseObject(JSON.toJSONString(src), entity);
    }

    private RepayTrialReq transToRepayTrialReq(LoanRepaymentTrialReq loanRepaymentTrialReq) {
        RepayTrialReq repayTrialReq = depthCopy(loanRepaymentTrialReq, RepayTrialReq.class);
        return repayTrialReq;

    }

    private PreRepayResp haierManualDeductionTrail(OrderInfo orderInfo) {

        if (configs.getEarlySettleTrailMock() != null
                && configs.getEarlySettleTrailMock().getMockSwitch() == 1) {
            // mock 海尔提前结清试算接口返回的数据
            log.info("mock海尔提前结清试算接口返回的数据:{}", JSON.toJSONString(configs.getEarlySettleTrailMock().getPreRepayResp()));
            return configs.getEarlySettleTrailMock().getPreRepayResp();
        }

        // 能否提前结清
        canAdvanceSettle(orderInfo);

        List<OrderInfo.PlanInfo> planInfoList = orderInfo.getPlanInfoList();

        List<RepayReq.StagePlanBo> stagePlanBos = planInfoList.stream()
                .map(planInfo -> RepayReq.StagePlanBo.builder()
                        .stageOrderNo(orderInfo.getOrderNo())
                        .stage(planInfo.getStageNo())
                        .build())
                .collect(Collectors.toList());

        // 构建海尔试算请求
        PreRepayReq preRepayReq = PreRepayReq.builder()
                .bank(BankEnum.HAIER.name())
                // 还款卡
                .cardNo(orderInfo.getCardNo())
                .repayTypeEnum(RepayTypeEnum.ONLINE)
                .uid(orderInfo.getUid())
                // 还款账户
                .accountNo(orderInfo.getAccountNo())
                .stagePlans(stagePlanBos)
                .build();

        // 海尔试算接口
        return bankGatewayProxyService.preRepay(preRepayReq);
    }

    /**
     * 能提前结清
     *
     * @param orderInfo
     * @return
     */
    public void canAdvanceSettle(OrderInfo orderInfo) {

        List<OrderInfo.PlanInfo> planInfoList = orderInfo.getPlanInfoList();

        if (CollectionUtils.isEmpty(planInfoList)) {

            throw new CjjClientException(2001, PLAN_INFO_NOT_EXIST);
        }

        if (planInfoList.size() == 1) {
            // 单期还款

            HaiErRepayHelp.signRepayLimit(orderInfo, planInfoList.get(0), configs);
        } else {
            // 多期还款

            DateTime nowDate = DateTime.now();
            EarlySettleTimePeriodConf earlySettleTimePeriodConf = configs.getEarlySettleTimePeriodConf();

            if (earlySettleTimePeriodConf.getBeginHour() > nowDate.getHourOfDay()
                    || earlySettleTimePeriodConf.getEndHour() < nowDate.getHourOfDay()) {
                // 当前时间(提前结清时间)不在可还款时间范围内

                throw new CjjClientException(2002, REPAY_TIME_ERROR);
            }

            HaiErRepayHelp.canRepay(orderInfo, configs);
        }
    }


    /**
     * 对以分期计划为维度，进行扣款提交。调用 tradeorder 系统的扣款
     * 接口，tradeorder 会透传 tradeInfo 信息到 repayengine 系
     * 统，所以需要在此方法内组装 repayengine 扣款需要的参数。
     */
    @Override
    public TradeSubmitReqBuilder resolveManualDeduction(
            TradeSubmitReqBuilder tradeSubmitReqBuilder, ManualDeductionInput manualDeductionInput) {

        // ~ 获取 uid
        final String uid = manualDeductionInput.getUid();
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(422, Constants.Error.Client.MANUAL_DEDUCTION_INVALID_USER_INFO);
        }

        // ~ 构建 repayengine 扣款的请求对象，由 tradeorder 使用此参数去调用 repayengine
        RepayApplySubmitReq.RepayApplySubmitReqBuilder repayApplySubmitReqBuilder = RepayApplySubmitReq.builder()
                .uid(uid)
                .bizSerial(manualDeductionInput.getBizSerial())
                .requestSource(Constants.REQUEST_SOURCE)
                .repayType(RepayType.BY_STAGE_PLAN.toString())
                .repayWay(RepayWay.MANUAL_DEDUCT.toString())
                .repayAmount(manualDeductionInput.getDeductAmount());

        // ~~ Convert the stage plan item list
        // 1. Get the stagePlanNoList
        List<String> stagePlanNoList = manualDeductionInput.getStagePlanNoList();
        // 2. Get the stagePlanNo <=> OrderInfoBo mapping
        GetStageOrdersReq stageOrdersReq = GetStageOrdersReq.builder()
                .uid(uid).orderNo(manualDeductionInput.getOrderNo())
                .includePlan(true).statuses(Constants.ORDER_STATUS_LENDING).build();
        Map<String, OrderInfo> orderInfoMap = this.manualDeductionRpcService.getOrderInfoMap(stageOrdersReq, null);

        if (MapUtils.isEmpty(orderInfoMap)) {
            throw new CjjClientException(422, Constants.Error.Client.REPAYMENT_TRIAL_INVALID_ORDER);
        }

        // 3. Get the stagePlanItemList by step.1 and step.2
        // 还款规则检验
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = this.getStagePlanItemList(orderInfoMap, manualDeductionInput);

        // 4. 对分期列表做分摊处理（需要分摊则使用分摊后的分期计划列表；否则仍然使用第3步的分期计划列表）
        if (BooleanUtils.toBoolean(manualDeductionInput.getAllocationTag())) {
            List<RepayApplySubmitReq.StagePlanItem> allocateStagePlanList =
                    this.manualDeductionRpcService.allocateStagePlanList(stagePlanItemList, manualDeductionInput.getDeductAmount());
            repayApplySubmitReqBuilder.stagePlanItemList(allocateStagePlanList);
        } else {
            repayApplySubmitReqBuilder.stagePlanItemList(stagePlanItemList);
        }

        Map<String, String> extInfoMap = Maps.newHashMapWithExpectedSize(4);
        // ~ 对随借随还订单进行验证
        if (this.validateAnyRepayOrder(orderInfoMap, stagePlanNoList)) {
            extInfoMap.put(Constants.TAG, BizTypeTag.REPAY_ANY);
        }

        // 扩展字段增加扣款类型  全额扣款 or 部分扣款
        String value = manualDeductionInput.getAllocationTag() ? Constants.MANUAL_PARTIAL_DEDUCT : Constants.MANUAL_DEDUCT_ALL;
        extInfoMap.put(Constants.MANUAL_DEDUCT_TYPE, value);

        tradeSubmitReqBuilder.extend(extInfoMap);

        // 扩展字段增加扣款类型  全额扣款 or 部分扣款
        repayApplySubmitReqBuilder.extInfoMap(new ImmutableMap.Builder<String, String>().put(Constants.MANUAL_DEDUCT_TYPE, value).build());

        // ~~ Convert the pay item list (This service just need one way: bank card)
        this.manualDeductionRpcService.appendPayItemListToBuilder(
                tradeSubmitReqBuilder, repayApplySubmitReqBuilder, manualDeductionInput, false);

        return tradeSubmitReqBuilder;
    }

    private RepaymentTrialOutput convertResponse(RepayTrialResp repayTrialResp, List<OrdersInfo> ordersInfos) {

        if (repayTrialResp == null || CollectionUtils.isEmpty(ordersInfos)) {
            return null;
        }

        List<PlanRepayTrial> planRepayTrials = repayTrialResp.getPlanRepayTrialList();
        if (CollectionUtils.isEmpty(repayTrialResp.getPlanRepayTrialList())) {
            return null;
        }

        // ~ Grouping the planRepayTrialList to the map (orderNo <=> stagePlanList)
        Map<String, List<PlanRepayTrial>> orderAndPlanListMapping = planRepayTrials.stream().filter(planRepayTrial -> {

            // 对于订单号为空的分期计划，尝试去获取该分期所属订单。若订单号仍无法获取则该条数据异常
            String orderNo = planRepayTrial.getStageOrderNo();
            String planNo = planRepayTrial.getStagePlanNo();

            if (StringUtils.isBlank(orderNo)) {
                try {
                    orderNo = this.manualDeductionRpcService.getStagePlan(planRepayTrial.getUid(), planNo).getOrderNo();
                    if (StringUtils.isBlank(orderNo)) {
                        throw new CjjServerException(500, String.format("分期计划的订单号为空，stagePlanNo = %s", planNo));
                    }
                    planRepayTrial.setStageOrderNo(orderNo);
                } catch (Exception exception) {
                    throw new CjjServerException(exception);
                }
            }
            return true;
        }).collect(Collectors.groupingBy(PlanRepayTrial::getStageOrderNo));

        // ~ Build the response
        RepaymentTrialOutput.RepaymentTrialOutputBuilder repaymentTrialOutputBuilder = RepaymentTrialOutput.builder();
        Map<String, OrderInfoBo> orderInfoMap = Maps.newHashMapWithExpectedSize(orderAndPlanListMapping.size());

        // ~ Handle the customer info
        final String uid = planRepayTrials.get(0).getUid();
        CustomerResp customerResp = this.manualDeductionRpcService.getCustomerByUid(uid);
        //
        DefaultDebitCardResp debitCardResp = cardCommonService.getDebitCardResp(uid, ordersInfos.get(0).getChannel());
        this.manualDeductionRpcService.appendToBuilder(repaymentTrialOutputBuilder, customerResp, debitCardResp);

        RepaymentTrialFees fees = new RepaymentTrialFees();

        orderAndPlanListMapping.forEach((orderNo, planRepayTrialList) -> {
            List<OrdersInfo> ordersInfoList = ordersInfos.stream().filter(v -> StringUtils.equals(orderNo, v.getOrderNo())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(ordersInfoList)) {
                return;
            }
            OrderInfoBo orderInfo = depthCopy(ordersInfoList.get(0), OrderInfoBo.class);
//            OrderInfoBo orderInfo = this.manualDeductionRpcService.getStageOrder(orderNo, uid);

            if (orderInfo != null) {

                // Calculate the order fees by fees rate
                orderInfo = this.manualDeductionRpcService.calcOrder(orderInfo, planRepayTrialList);

                if (orderInfo != null) {
                    fees.appendTotalLeftAmount(orderInfo.getLeftAmount())
                            .appendTotalAmount(orderInfo.getTotalAmount())
                            .appendTotalFee(orderInfo.getLeftFee())
                            .appendTotalInterest(orderInfo.getLeftInterest())
                            .appendTotalLateFee(orderInfo.getLeftLateFee())
                            .appendTotalPrincipal(orderInfo.getLeftPrincipal())
                            .appendTotalWarrantyFee(orderInfo.getLeftWarrantyFee())
                            .appendTotalEarlySettleFee(orderInfo.getLeftEarlySettleFee())
                            .appendTotalMerchantFee(orderInfo.getLeftMerchantFee());

                    // 验证随借随还订单的特殊扣款限制逻辑
                    orderInfo.setAnyRepayFlag(this.validateAnyRepayOrder(orderInfo));

                    // ~ Handle funds default card
                    CardBo cardBo = new CardBo();
                    if (configs.getManualDeductConfigBo().isGrayDefaultCard()){
                        DefaultDebitCardBo debitCardBo = cardCommonService.getDefaultDebitCardV2(uid, null, orderInfo.getBank(), orderInfo.getChannel());
                        if (debitCardBo != null) {
                            cardBo.setCardId(debitCardBo.getCardId());
                            cardBo.setCardNo(debitCardBo.getCardNo());
                            cardBo.setBankName(debitCardBo.getBankName());
                        }
                    }else {
                        DefaultDebitCardResp fundsDebitCardResp = this.manualDeductionRpcService.getFundsDebitCardResp(uid, orderInfo.getBank(), orderInfo.getChannel());
                        if (fundsDebitCardResp != null) {
                            cardBo.setCardId(fundsDebitCardResp.getCardId());
                            cardBo.setCardNo(fundsDebitCardResp.getCardNo());
                            cardBo.setBankName(fundsDebitCardResp.getCardBankName());
                        }
                    }

                    // 卡号脱敏
                    String maskCardNo = AoCardServiceImpl.maskCardNo(cardBo.getCardNo());
                    cardBo.setCardNo(maskCardNo);
                    orderInfo.setFundsDefaultDebitgCard(cardBo);

                    // ~ Handle the card list

                    /*List<QueryCardOut> allDebitCardResp = this.manualDeductionRpcService.getAllDebitCardResp(uid, orderInfo.getBank(), orderInfo.getChannel());
                    List<CardBo> cardBos = this.manualDeductionRpcService.wrapperAllDebitCards(allDebitCardResp);*/
                    orderInfo.setDebitCardList(cardCommonService.canDeductCardList(uid, orderInfo.getBank(), orderInfo.getChannel(), orderInfo.getBusinessType()));

                    String bank = orderInfo.getBank();

                    if (!CollectionUtils.isEmpty(configs.getNoSupportPartDeductionFunds())
                            && configs.getNoSupportPartDeductionFunds().contains(bank)) {
                        // 不支持部分扣款
                        orderInfo.setSupportPartDeduction(false);
                    } else {

                        orderInfo.setSupportPartDeduction(true);
                    }

                    // 是否可以手动输入金额(该订单分期计划有一个未逾期，则不允许手动输入金额)
//                    if (orderInfo.getSupportPartDeduction()) {
//                        List<OrderInfo.PlanInfo> exceedStatusList = orderInfo.getPlanInfoList().stream().filter(v -> StringUtils.equals("M0", v.getExceedStatus())).collect(Collectors.toList());
//                        if (CollectionUtils.isNotEmpty(exceedStatusList)) {
////                            orderInfo.setSupportManualInputAmount(false);
//                        } else {
////                            orderInfo.setSupportManualInputAmount(true);
//                        }
//                    }

                    orderInfoMap.put(orderNo, orderInfo);
                }
            }
        });

        repaymentTrialOutputBuilder.orderInfoList(new ArrayList<>(orderInfoMap.values()));
        repaymentTrialOutputBuilder
                .leftAmount(repayTrialResp.getRepayAmount())
                .totalAmount(repayTrialResp.getTotalAmount())
                .leftPrincipal(fees.getTotalPrincipal())
                .leftFee(fees.getTotalFee())
                .leftLateFee(fees.getTotalLateFee())
                .leftInterest(fees.getTotalInterest())
                .leftWarranty(fees.getTotalWarrantyFee())
                .leftEarlySettleFee(fees.getTotalEarlySettleFee());

        return repaymentTrialOutputBuilder.build();
    }

    /**
     * <p>Get the <code>StagePlanItem</code> list by <code>
     * stagePlanNoList</code>, all the stage plan info
     * contains in the <code>orderInfoMap</code>, so just
     * need index the map for each stage plan no.</p>
     *
     * @param orderInfoMap         Map of stagePlanNo <=> OrderInfoBo (Contains stagePlanItemInfo)
     * @param manualDeductionInput
     * @return List of stage plan item
     */
    public List<RepayApplySubmitReq.StagePlanItem> getStagePlanItemList(Map<String, OrderInfo> orderInfoMap, ManualDeductionInput manualDeductionInput) {

        List<String> stagePlanNoList = manualDeductionInput.getStagePlanNoList();
        if (CollectionUtils.isEmpty(stagePlanNoList)) {
            return Collections.emptyList();
        }

        // 海尔订单金额需要试算得到
        Map<String, OrderInfo.PlanInfo> haierTrailResult = haierTrail(stagePlanNoList, orderInfoMap);
        checkRepayRule(manualDeductionInput, haierTrailResult);

        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList =
                Lists.newArrayListWithExpectedSize(stagePlanNoList.size());

        for (String stagePlanNo : stagePlanNoList) {

            // Get the order info that current stagePlanNo belongs to
            final OrderInfo orderInfo = orderInfoMap.get(stagePlanNo);
            if (orderInfo == null) {
                log.warn("Cannot find the matched order for stagePlanNo: {}", stagePlanNo);
                continue;
            }

            // 判断当前订单是否存在正在处理分期
            this.validateMultiCommit(orderInfo.getUid(), orderInfo.getOrderNo());

            // Get the stage plan info that current stagePlanNo belongs to
            List<OrderInfo.PlanInfo> planInfoList = orderInfo.getPlanInfoList();
            OrderInfo.PlanInfo currPlanInfo = null;

            for (OrderInfo.PlanInfo planInfo : planInfoList) {
                if (StringUtils.equals(stagePlanNo, planInfo.getStagePlanNo())) {
                    currPlanInfo = planInfo;
                    break;
                }
            }

            if (currPlanInfo == null) {
                continue;
            }

            // 幂等判断，如果当前提交扣款分期列表中已有分期处于 "扣款中" 状态，则将本次扣款请求视为重复提交
            this.validateRepeatedCommit(currPlanInfo);

            RepayApplySubmitReq.StagePlanItem stagePlanItem = RepayApplySubmitReq.StagePlanItem.builder()
                    .orderNo(orderInfo.getOrderNo())
                    .stagePlanNo(stagePlanNo)
                    .amount(getTrailAmount(haierTrailResult, stagePlanNo) == null ? currPlanInfo.getLeftAmount() : getTrailAmount(haierTrailResult, stagePlanNo)).build();
            stagePlanItemList.add(stagePlanItem);
        }

        return stagePlanItemList;
    }

    private void checkRepayRule(ManualDeductionInput manualDeductionInput, Map<String, OrderInfo.PlanInfo> haierTrailResult) {
        if (!Objects.isNull(configs.getManualCommonConfig()) && "1".equals(configs.getManualCommonConfig().get("REPAY_RULE_SWITCH").toString())) {
            // 人工扣款还款规则校验
            Integer targetAmount;
            if (haierTrailResult == null || haierTrailResult.size() < 1) {
                targetAmount = 0;
            } else {
                targetAmount = haierTrailResult.values().stream().mapToInt(OrderInfo.PlanInfo::getLeftAmount).sum();
            }
            dockingAllocationCenterService.dockingRepayRule(targetAmount, manualDeductionInput);
        }
    }

    /**
     * 获取分期试算金额
     *
     * @param trailResult
     * @param planNo
     * @return
     */
    private Integer getTrailAmount(Map<String, OrderInfo.PlanInfo> trailResult, String planNo) {
        if (trailResult != null && trailResult.containsKey(planNo)) {
            return trailResult.get(planNo).getLeftAmount();
        }
        return null;
    }

    /**
     * 海尔试算
     *
     * @param stagePlanNoList
     * @param orderInfoMap
     * @return
     */
    private Map<String, OrderInfo.PlanInfo> haierTrail(List<String> stagePlanNoList, Map<String, OrderInfo> orderInfoMap) {
        Map<String, OrderInfo.PlanInfo> planInfoMap = Maps.newHashMap();
        Map<String, OrderInfo> orderInfoMapByOrderNo = orderInfoMap.values()
                .stream().collect(Collectors.toMap(OrderInfo::getOrderNo, Function.identity(), (oldData, newData) -> newData));

        orderInfoMapByOrderNo.forEach((orderNo, orderInfo) -> {

            // 资金方是海尔 且 包含最后一期即结清 且是提前结清，调试算接口
            if (!BankEnum.HAIER.name().equals(orderInfo.getBank())) {
                return;
            }

            Integer stage = orderInfo.getStage();
            List<OrderInfo.PlanInfo> planInfos = orderInfo.getPlanInfoList().stream().filter(planInfo -> stagePlanNoList.contains(planInfo.getStagePlanNo())).collect(Collectors.toList());
            Long collect = planInfos.stream().filter(planInfo -> planInfo.getStageNo().equals(stage)
                    && DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) == 1).collect(Collectors.counting());
            if (collect < 1) {
                return;
            }

            orderInfo.setPlanInfoList(planInfos);

            try {
                if (!orderInfo.getLendStatus().equals(StageOrderStatusEnum.LENDING.name())) {
                    log.info("订单{}状态不满足lending", orderInfo.getOrderNo());
                    return;
                }
                PreRepayResp preRepayResp = haierManualDeductionTrail(orderInfo);
                // 提取 利息 及 提前结清手续费
                Map<String, Integer> haierTrial = preRepayResp.getAmountDetailList().stream()
                        .filter(amountDetail -> amountDetail.getRepayBalanceType().equals(RepayBalanceType.INTEREST.name()) ||
                                amountDetail.getRepayBalanceType().equals(RepayBalanceType.EARLY_SETTLE_FEE.name()))
                        .collect(Collectors.toMap(PreRepayResp.AmountDetail::getRepayBalanceType, PreRepayResp.AmountDetail::getAmount));


                LoanRepaymentTrialReq loanRepaymentTrialReq = LoanRepaymentTrialReq.builder().uid(orderInfo.getUid()).stagePlanNoList(stagePlanNoList).build();
                // 提前结清手续费
                loanRepaymentTrialReq.setEarlySettleFee(haierTrial.get(RepayBalanceType.EARLY_SETTLE_FEE.name()));
                // 利息
                loanRepaymentTrialReq.setLeftEarlySettleFee(haierTrial.get(RepayBalanceType.INTEREST.name()));
                // 提前结清标识
                loanRepaymentTrialReq.setEarlySettle(true);

                // 发起分期计划的试算请求
//                RepayTrialResp repayTrialResp = loanFeignDelegator.repaymentTrial(loanRepaymentTrialReq);
                if (CollectionUtils.isEmpty(loanRepaymentTrialReq.getStagePlanNoList())) {
                    log.warn("分期号为空请核对,订单号：{}", JSON.toJSONString(orderInfo.getOrderNo()));
                    throw new CjjClientException(12001, "分期号为空请核对，请核对查询条件");
                }
                RepayTrialReq repayTrialReq = transToRepayTrialReq(loanRepaymentTrialReq);
                RepayTrialResp repayTrialResp = loanFeignClientProxy.repayInfoTrial(repayTrialReq);
                if (repayTrialResp == null || CollectionUtils.isEmpty(repayTrialResp.getPlanRepayTrialList())) {
                    return;
                }

                OrderInfoBo orderInfoBo = manualDeductionRpcService.getStageOrder(orderNo, orderInfo.getUid());
                orderInfo = manualDeductionRpcService.calcOrder(orderInfoBo, repayTrialResp.getPlanRepayTrialList());
                orderInfo.getPlanInfoList().forEach(planInfo -> planInfoMap.put(planInfo.getStagePlanNo(), planInfo));
            } catch (Exception e) {
                log.warn("uid {} orderNo {} trial error.", orderInfo.getUid(), orderNo, e);
            }
        });

        return planInfoMap;
    }

    /**
     * 对于同一个订单 O，其下的分期计划 S1、S2。如果 S1 已提交扣款
     * 并且正在处理中，此时间段内提交 S2 扣款请求，则认为是多次提交。
     * 不允许出现这种情况，因为无法确定 S1 能否扣款成功，而分期计划
     * 扣款是要求按顺序扣款的。
     */
    private void validateMultiCommit(String uid, String orderNo) {

        if (StringUtils.isAnyBlank(uid, orderNo)) {
            throw new CjjServerException(500, String.format("订单数据不完整，uid=%s, orderNo=%s", uid, orderNo));
        }

        if (!this.manualDeductionRpcService.isFinalStatus(uid, orderNo)) {
            throw new CjjClientException(422, Constants.Error.Client.MANUAL_DEDUCTION_MULTI_COMMIT_PLAN);
        }
    }

    /**
     * 幂等判断，如果当前提交扣款分期列表中已有分期处于 "扣款中" 状态，则将本次扣款请求视为重复提交
     */
    private void validateRepeatedCommit(OrderInfo.PlanInfo planInfo) {

        if (planInfo != null && StagePlanStatusEnum.THIRD_PAYING.name().equals(planInfo.getLendStatus())) {
            throw new CjjClientException(422, Constants.Error.Client.MANUAL_DEDUCTION_REPEATED_COMMIT_PLAN);
        }
    }

    /**
     * 为人工扣款请求验证随借随还的订单，如果当前扣款的订单是随借随还
     * 的订单，本次扣款是全部还款，并且最后一期的还款日在今天之后，则
     * 满足提前结清的规则，则打上随借随还特殊标记（此标记提供给扣款下
     * 游系统）；如果包含预期分期需要抛出异常。
     *
     * @param orderInfoMap    订单详情，包含其下的分期计划详情
     * @param stagePlanNoList 分期计划号列表，客户端传入的扣款参数
     * @return 是否需要添加随借随还的提前结清标记
     */
    private boolean validateAnyRepayOrder(Map<String, OrderInfo> orderInfoMap, List<String> stagePlanNoList) {

        // ~ 获取当前扣款订单
        OrderInfo orderInfo = orderInfoMap.get(stagePlanNoList.get(0));

        // ~ 是否是随借随还订单
        if (!this.manualDeductionRpcService.isAnyPayOrder(orderInfo)) {
            return false;
        }

        List<OrderInfo.PlanInfo> planInfoList = orderInfo.getPlanInfoList();
        // ~ 判断是否是全部还款，如果不是全部还款不需要添加标记
        //   判断方式：所有待还分期（lendingStagePlanNo）都在本次客户端提交的（stagePlanNoList）中
        @SuppressWarnings("Duplicates")
        List<String> lendingStagePlanNoList = planInfoList.stream()
                .filter(planInfo -> StagePlanStatusEnum.LENDING.name().equals(planInfo.getLendStatus()))
                .map(OrderInfo.PlanInfo::getStagePlanNo)
                .collect(Collectors.toList());
        if (lendingStagePlanNoList.retainAll(stagePlanNoList)) {
            return false;
        }

        final Integer stage = orderInfo.getStage();
        boolean result = true;
        List<String> exceedPlanNoList = Lists.newArrayList();
        for (OrderInfo.PlanInfo planInfo : planInfoList) {
            // 跳过非 "还款中" 分期
            if (!StagePlanStatusEnum.LENDING.name().equals(planInfo.getLendStatus())) {
                continue;
            }

            if (planInfo.exceed()) {
                exceedPlanNoList.add(planInfo.getStagePlanNo());
            }

            // ~ 判断最后一期的还款日在今天之后
            if (stage != null && (stage.equals(planInfo.getStageNo()))) {
                result = DateUtil.isAfterToday(planInfo.getRepaymentDate());
            }
        }

        // ~ 是否包含逾期分期，包含逾期且提取结清时，需要抛出提前结清异常
        if (CollectionUtils.isNotEmpty(exceedPlanNoList) && result) {
            // 当前分期逾期，随借随还订单需要先还逾期才能提前结清
            throw new CjjClientException(422, String.format(Constants.Error.Client.MANUAL_DEDUCTION_ANY_REPAY_EXCEED,
                                                            JSONObject.toJSONString(exceedPlanNoList)));
        }

        return result;
    }

    /**
     * 为试算请求验证随借随还的订单，如果当前订单中包含逾期分期，
     * 并且最后一期的还款日在今天之后，则为当前订单打上标记（此
     * 标记提供给前端系统），此类订单不允许对部分分期进行扣款，
     * 只能以账单维度进行整体扣款。
     *
     * @param orderInfo 需要验证的订单，包含其下的分期计划详情
     * @return 当前订单是否需要标记
     */
    private boolean validateAnyRepayOrder(OrderInfo orderInfo) {

        if (orderInfo == null) {
            return false;
        }

        // ~ 是否是随借随还订单
        if (!this.manualDeductionRpcService.isAnyPayOrder(orderInfo)) {
            return false;
        }

        List<OrderInfo.PlanInfo> planInfoList = orderInfo.getPlanInfoList();
        if (CollectionUtils.isEmpty(planInfoList)) {
            return false;
        }

        final Integer stage = orderInfo.getStage();
        boolean result = true;

        for (OrderInfo.PlanInfo planInfo : orderInfo.getPlanInfoList()) {
            // 跳过非 "还款中" 分期
            if (!StagePlanStatusEnum.LENDING.name().equals(planInfo.getLendStatus())) {
                continue;
            }

            // ~ 是否包含逾期分期，包含逾期则不需要添加标记
            if (planInfo.exceed()) {
                return false;
            }

            // ~ 判断最后一期的还款日在今天之后
            if (stage != null && (stage.equals(planInfo.getStageNo()))) {
                result = DateUtil.isAfterToday(planInfo.getRepaymentDate());
            }
        }

        return result;
    }

}
