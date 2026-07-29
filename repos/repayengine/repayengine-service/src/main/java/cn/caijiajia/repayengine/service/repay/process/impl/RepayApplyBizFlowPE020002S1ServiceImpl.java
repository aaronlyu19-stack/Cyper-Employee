package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialRespV3;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.domain.bo.StageOrderTrialResult;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.dcp.IncomeTrialHandleBo;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.dcp.repository.DcpRepayApplyRepository;
import cn.caijiajia.repayengine.service.dcp.service.DcpLoanCoreService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Sets;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 还款单拆分初始化
 * @author: wuqingwu
 * @create: 2024/01/04 11:29
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE020002S1)
public class RepayApplyBizFlowPE020002S1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE020002S1;
    }

    @Autowired
    private DcpLoanCoreService dcpLoanCoreService;

    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    @Autowired
    private DcpRepayApplyRepository dcpRepayApplyRepository;


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            RE_LOG.warn(e, "还款试算结果处理及保存还款申请信息「PE020002」异常");
            return createErrorProcessResult(repayContext.getMessage());
        }
        return createSuccessProcessResult();
    }


    @Override
    public void refreshRepayContext(RepayContext repayContext) {
        if (repayContext instanceof RepayApplyContext) {
            ((RepayApplyContext) repayContext).setRepayTrialRespV3(null);
            ((RepayApplyContext) repayContext).setStageOrderTrialResultList(null);
        }
    }


    private void dealProcess(RepayApplyContext repayContext) {
        //根据还款试算结果 按照assetKey(bankName+@+assetId)拆分还款单
        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = fetchRepayTrialPlanListComponents(repayContext.getRepayTrialRespV3(), repayContext.getStageOrderTrialResultList());

        //试算结果整理
        refreshRepayTrialPlanListComponentList(repayTrialPlanListComponentList);

        // 集成试算结果到业务上下文
        repayContext.setStageOrderContextMap(createStageOrderContextMapByRepayTrialResp(repayContext.getRepayTrialRespV3(), repayTrialPlanListComponentList));

        //根据支付方式刷新支付方式参数
        refreshAndCheckRepaymentType(repayTrialPlanListComponentList, repayContext.getReq());

        //合并试算结果的成分（如有)
        RepayTrialPlanListComponent mergeRepayTrialPlanListComponent = mergeAndRefreshRepayTrialPlanListComponent(repayTrialPlanListComponentList, repayContext.getReq().getPayToolList());

        //更新repaymentBillHandleForDcpList
        refreshRepayApplyBoByTrialResult(repayContext, repayTrialPlanListComponentList, mergeRepayTrialPlanListComponent);

        //更新试算后订单信息
        List<StageOrderWrapper> stageOrderWrapperList = dcpLoanCoreService.queryStageOrderWrapperList(repayContext.getReq().getUid(), repayTrialPlanListComponentList, Lists.newArrayList(StageOrderStatus.LENDING, StageOrderStatus.EXCEED));
        repayContext.setStageOrderWrapperList(stageOrderWrapperList);

        //检查本次还款摊分金额不应该大于分期的应还款金额
        checkRepayTrialAmount(repayTrialPlanListComponentList, stageOrderWrapperList);

        //摊分分期与应还分期的一致性校验，且分期不应该是处于锁定状态中的
        checkRepayTrialPlanListComponentList(repayTrialPlanListComponentList, stageOrderWrapperList);

        // 保存还款申请
        dcpRepayApplyRepository.saveRepayApply(repayContext.getReq(), repayContext.getBo());
    }

    /**
     * 试算结果整理
     * 试算结果有很多内容并不符合原还款流程的设计，可以在该方法中对试算结果进行整理，以兼容还款流程
     */
    private void refreshRepayTrialPlanListComponentList(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList) {
        repayTrialPlanListComponentList.stream()
                .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .forEach(stagePlanRepayComponent -> {
                    stagePlanRepayComponent.setRepayComponentInfoList(stagePlanRepayComponent.getRepayComponentInfoList().stream()
                            .filter(repayComponentInfo -> repayComponentInfo.getComponentsEnum() != ComponentsEnum.AMOUNT)
                            .collect(Collectors.toList()));
                });
        repayTrialPlanListComponentList.forEach(item -> {
            item.getPaymentTypeList().removeIf(payToolItem -> payToolItem.getLimitedAmount() <= 0 || payToolItem.getPayableAmount() <= 0);
        });
    }

    /**
     * 根据还款试算结果创建借款订单业务上下文
     */
    private Map<String, StageOrderContext> createStageOrderContextMapByRepayTrialResp(RepayTrialRespV3 repayTrialRespV3, List<RepayTrialPlanListComponent> repayTrialPlanListComponentList) {
        Map<String, StageOrderContext> orderContextMap = Maps.newHashMap();
        Map<String, OrderRepayTrial> orderRepayTrialMap = repayTrialRespV3.getOrderRepayTrialList().stream().collect(Collectors.toMap(OrderRepayTrial::getStageOrderNo, Function.identity()));
        Map<String, OrderRepayTrial.StageRepayTrial> stageRepayTrialMap = repayTrialRespV3.getOrderRepayTrialList().stream()
                .map(OrderRepayTrial::getPlanRepayTrialList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(OrderRepayTrial.StageRepayTrial::getStagePlanNo, Function.identity()));
        for (RepayTrialPlanListComponent repayTrialPlanListComponent : repayTrialPlanListComponentList) {
            repayTrialPlanListComponent.getStagePlanRepayComponentList().forEach(stagePlanRepayComponent -> {
                StageOrderContext stageOrderContext = orderContextMap.computeIfAbsent(stagePlanRepayComponent.getStageOrderNo(),
                        stageOrderNo -> StageOrderContext.builder().stageOrderNo(stageOrderNo).build());
                OrderRepayTrial orderRepayTrial = orderRepayTrialMap.get(stagePlanRepayComponent.getStageOrderNo());
                OrderRepayTrial.StageRepayTrial stageRepayTrial = stageRepayTrialMap.get(stagePlanRepayComponent.getStagePlanNo());
                stageOrderContext.setEarlySettleType(orderRepayTrial.getEarlySettleTypeEnum());
                stageOrderContext.fetchStagePlanContextList().add(buildStagePlanContext(stageRepayTrial));
            });
        }
        return orderContextMap;
    }

    private StageOrderContext.StagePlanContext buildStagePlanContext(OrderRepayTrial.StageRepayTrial stageRepayTrial) {
        StageOrderContext.StagePlanContext stagePlanContext = new StageOrderContext.StagePlanContext();
        stagePlanContext.setStagePlanNo(stageRepayTrial.getStagePlanNo());
        stagePlanContext.setStageNo(stageRepayTrial.getStageNo());
        stagePlanContext.setPlanAllPayOff(stageRepayTrial.getPlanAllPayOff());
        return stagePlanContext;
    }

    private List<RepayTrialPlanListComponent> fetchRepayTrialPlanListComponents(RepayTrialRespV3 repayTrialRespV3, List<StageOrderTrialResult> stageOrderTrialResultList) {
        //BY assetBank+'@'+assetId 分组
        Map<String, List<OrderRepayTrial>> orderRepayTrialMapByAssetKey = Maps.newConcurrentMap();
        //把所有分期的还款明细全部找出来
        repayTrialRespV3.getOrderRepayTrialList()
                .forEach(orderRepayTrialItem -> {
                    String fundTag = StringUtils.isBlank(orderRepayTrialItem.getFundTag()) ? "DEFAULT" : orderRepayTrialItem.getFundTag();
                    String assetKey = orderRepayTrialItem.getAssetBank() + CommonConst.CHAR_SEPARATOR_DELIMITER + orderRepayTrialItem.getAssetId() + CommonConst.CHAR_SEPARATOR_DELIMITER + fundTag;
                    stageOrderTrialResultList.forEach(stageOrderTrialResult -> {
                        if (orderRepayTrialItem.getStageOrderNo().equals(stageOrderTrialResult.getStageOrderNo())) {
                            stageOrderTrialResult.setAssetBank(orderRepayTrialItem.getAssetBank());
                            stageOrderTrialResult.setAssetId(orderRepayTrialItem.getAssetId());
                            stageOrderTrialResult.setAssetKey(assetKey);
                        }
                    });
                    List<OrderRepayTrial> orderRepayTrialList = orderRepayTrialMapByAssetKey.getOrDefault(assetKey, Lists.newArrayList());
                    orderRepayTrialList.add(orderRepayTrialItem);
                    orderRepayTrialMapByAssetKey.remove(assetKey);
                    orderRepayTrialMapByAssetKey.put(assetKey, orderRepayTrialList);
                });

        //相同资产包的支付方式进行合并汇总
        Map<String, List<PayToolItem>> payToolItemListMap = repayTrialV3Tool.mergePayToolItemByAssetKey(stageOrderTrialResultList);

        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = Lists.newArrayList();
        orderRepayTrialMapByAssetKey.forEach((kAssetKey, vOrderRepayTrialList) -> {
            String assetBank = kAssetKey.split(CommonConst.CHAR_SEPARATOR_DELIMITER)[0];
            String assetId = kAssetKey.split(CommonConst.CHAR_SEPARATOR_DELIMITER)[1];
            String fundTag = kAssetKey.split(CommonConst.CHAR_SEPARATOR_DELIMITER)[2];
            //组装所有资方和资产包一致的支付方式合集
            RepayTrialPlanListComponent repayTrialPlanComponent = RepayTrialPlanListComponent.builder()
                    .assetBank(BankEnum.valueOf(assetBank))
                    .assetId(assetId)
                    .fundTag(fundTag)
                    .repayAmount(vOrderRepayTrialList.stream().mapToInt(OrderRepayTrial::getOrderRepayAmount).sum())
                    .stagePlanRepayComponentList(convert2StagePlanRepayComponentList(vOrderRepayTrialList))
                    .paymentTypeList(payToolItemListMap.get(kAssetKey))
                    .build();
            repayTrialPlanListComponentList.add(repayTrialPlanComponent);
        });
        return repayTrialPlanListComponentList;
    }


    private List<StagePlanRepayComponent> convert2StagePlanRepayComponentList(List<OrderRepayTrial> orderRepayTrialList) {
        List<StagePlanRepayComponent> repayComponentList = Lists.newArrayList();
        Map<String, List<OrderRepayTrial>> orderTrialByOrderMap = orderRepayTrialList.stream().collect(Collectors.groupingBy(OrderRepayTrial::getStageOrderNo));
        List<OrderRepayTrial.StageRepayTrial> stageRepayTrialList = orderRepayTrialList.stream()
                .map(OrderRepayTrial::getPlanRepayTrialList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        stageRepayTrialList.forEach(stageRepayTrial -> {
            StagePlanRepayComponent stagePlanRepayComponent = StagePlanRepayComponent.builder()
                    .stageOrderNo(stageRepayTrial.getStageOrderNo())
                    .stagePlanNo(stageRepayTrial.getStagePlanNo())
                    .stageNo(stageRepayTrial.getStageNo())
                    .billNo(stageRepayTrial.getBillNo())
                    .repayTxnModel(orderTrialByOrderMap.get(stageRepayTrial.getStageOrderNo()).get(0).getRepayTxnModel())
                    .rechargeType(orderTrialByOrderMap.get(stageRepayTrial.getStageOrderNo()).get(0).getRechargeType())
                    .repayComponentInfoList(stageRepayTrial.getRepayComponentInfo())
                    .build();
            repayComponentList.add(stagePlanRepayComponent);
        });
        return repayComponentList;
    }


    private List<PayToolItem> convert2PayToolItemList(RepayTrialRespV3 repayTrialRespV3) {
        List<PayToolItem> payToolItemList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(repayTrialRespV3.getPaymentTypeList()) && CollectionUtils.isNotEmpty(repayTrialRespV3.getPaymentTypeList().get(0))) {
            repayTrialRespV3.getPaymentTypeList().get(0).stream().forEach(paymentType -> {
                PayToolItem payToolItem = PayToolItem.builder()
                        .payAmount(paymentType.getPaymentAmount())
                        .payableAmount(paymentType.getPaymentAmount())
                        .limitedAmount(paymentType.getPaymentAmount())
                        .payType(paymentType.getPayType())
                        .payInstrumentNo(paymentType.getPaymentId())
                        .build();
                payToolItemList.add(payToolItem);
            });
        }

        return payToolItemList;
    }


    private void checkRepayTrialPlanListComponentList(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, List<StageOrderWrapper> stageOrderWrapperList) {
        Set<String> set = Sets.newHashSet();
        repayTrialPlanListComponentList.forEach(component -> {
            component.getStagePlanRepayComponentList().forEach(plan -> {
                set.add(plan.getStageOrderNo() + "-" + plan.getStagePlanNo());
            });
        });

        stageOrderWrapperList.forEach(orderWrapper -> {
            orderWrapper.getStagePlanList().forEach(plan -> {
                if (!set.remove(orderWrapper.getStageOrderNo() + "-" + plan.getStagePlanNo())) {
                    throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, orderWrapper.getStageOrderNo() + "-" + plan.getStagePlanNo());
                }
            });
        });
        if (!set.isEmpty()) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, JSON.toJSONString(set));
        }

        // 如果有处于锁定中的分期，则抛出错误
        if (stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .anyMatch(stagePlanItem -> StageOrderStatus.THIRD_PAYING.name().equals(stagePlanItem.getLendStatus()))) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
        }
    }

    private RepayTrialPlanListComponent mergeAndRefreshRepayTrialPlanListComponent(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, List<RepayApplyReq.PayTool> payToolList) {
        Optional<RepayApplyReq.PayTool> payToolOpt = payToolList.stream()
                .filter(payType -> payType.getPayType() == PayType.AO_OFFLINE_PAY || payType.getPayType() == PayType.WECHAT_PAY
                        || payType.getPayType() == PayType.ALIPAY_SDK)
                .findAny();
        if (payToolOpt.isPresent()) {
            return mergeRepayTrialPlanListComponentList(repayTrialPlanListComponentList);
        }
        return null;
    }


    private void refreshAndCheckRepaymentType(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, RepayApplyReq repayApplyReq) {
        if (CollectionUtils.isEmpty(repayTrialPlanListComponentList)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_NOT_NULL_ERROR);
        }
        Map<PayType, RepayApplyReq.PayTool> map = repayApplyReq.getPayToolList().stream().collect(Collectors.toMap(RepayApplyReq.PayTool::getPayType, Function.identity()));

        repayTrialPlanListComponentList.forEach(component -> {
            component.getPaymentTypeList().forEach(payType -> {
                payType.setUid(repayApplyReq.getUid());
                if (payType.getPayType() == PayType.DEBIT_CARD) {
                    refreshPayType(payType, map);
                }
                RepayApplyReq.PayTool payTool = map.get(payType.getPayType());
                if (payTool == null) {
                    return;
                }
                payType.setPayInstrumentNo(payTool.getPayInstrumentNo());
            });
        });

        repayTrialPlanListComponentList.forEach(component -> {
            component.getPaymentTypeList().forEach(this::checkPayType);
        });
    }

    private void refreshPayType(PayToolItem payType, Map<PayType, RepayApplyReq.PayTool> map) {
        if (map.containsKey(PayType.WECHAT_PAY)) {
            payType.setPayType(PayType.WECHAT_PAY);
        }
        if (map.containsKey(PayType.ALIPAY_SDK)) {
            payType.setPayType(PayType.ALIPAY_SDK);
        }
        if (map.containsKey(PayType.ALIPAY_API)) {
            payType.setPayType(PayType.ALIPAY_API);
        }
        if (map.containsKey(PayType.AO_OFFLINE_PAY)) {
            payType.setPayType(PayType.AO_OFFLINE_PAY);
        }
    }

    private RepayTrialPlanListComponent mergeRepayTrialPlanListComponentList(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList) {
        RepayTrialPlanListComponent repayTrialPlanListComponent = new RepayTrialPlanListComponent();
        repayTrialPlanListComponent.setRepayAmount(repayTrialPlanListComponentList.stream().mapToInt(RepayTrialPlanListComponent::getRepayAmount).sum());
        repayTrialPlanListComponent.setAssetBank(repayTrialPlanListComponentList.stream().map(RepayTrialPlanListComponent::getAssetBank).distinct().count() > 1 ? BankEnum.SELF:repayTrialPlanListComponentList.get(0).getAssetBank());
        repayTrialPlanListComponent.setAssetId(repayTrialPlanListComponentList.stream().map(RepayTrialPlanListComponent::getAssetId).distinct().count() > 1 ? BankEnum.SELF.name():repayTrialPlanListComponentList.get(0).getAssetId());
        repayTrialPlanListComponent.setFundTag(repayTrialPlanListComponentList.get(0).getFundTag());
        repayTrialPlanListComponent.setPaymentTypeList(mergePaymentTypeList(repayTrialPlanListComponentList));
        repayTrialPlanListComponent.setStagePlanRepayComponentList(repayTrialPlanListComponentList.stream()
                .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList()));
        return repayTrialPlanListComponent;
    }

    private List<PayToolItem> mergePaymentTypeList(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList) {
        Map<PayType, PayToolItem> map = Maps.newHashMap();
        repayTrialPlanListComponentList.stream()
                .map(RepayTrialPlanListComponent::getPaymentTypeList)
                .flatMap(Collection::stream)
                .forEach(item -> {
                    PayToolItem payItem = map.computeIfAbsent(item.getPayType(), payType -> buildInitPayItem(item));
                    payItem.setPayableAmount(item.getPayableAmount() + payItem.getPayableAmount());
                    payItem.setLimitedAmount(item.getLimitedAmount() + payItem.getLimitedAmount());
                });
        return Lists.newArrayList(map.values());
    }

    private void checkPayType(PayToolItem payType) {
        if (payType.getPayableAmount() == null || payType.getPayableAmount() <= 0) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payType));
        }
        if (payType.getPayType() == null || StringUtils.isBlank(payType.getPayInstrumentNo())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payType));
        }
    }

    private void checkRepayTrialAmount(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, List<StageOrderWrapper> stageOrderWrapperList) {
        int leftAmountSum = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .map(StageOrderWrapper.StagePlan::getLeftAmount)
                .mapToInt(Integer::intValue)
                .sum();
        int repayTrialPlanListComponentAmountSum = repayTrialPlanListComponentList.stream()
                .map(RepayTrialPlanListComponent::getPaymentTypeList)
                .flatMap(Collection::stream)
                .filter(payType -> payType.getPayType() != PayType.DEDUCT_PAY && payType.getPayType() != PayType.COUPON_PAY)
                .mapToInt(PayToolItem::getLimitedAmount)
                .sum();
        // 如果本次还款金额大于涉及的分期的应还款金额，则还款提交报错
        if (leftAmountSum < repayTrialPlanListComponentAmountSum) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_AMOUNT_ERROR.getMsg(), "分期总待还金额:" + leftAmountSum + ", 试算还款金额:" + repayTrialPlanListComponentAmountSum));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_ERROR);
        }
    }

    private void refreshRepayApplyBoByTrialResult(RepayApplyContext repayContext, List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, RepayTrialPlanListComponent mergeRepayTrialPlanListComponent) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        if (mergeRepayTrialPlanListComponent != null) {
            repayApplyBo.setRepayAmount(mergeRepayTrialPlanListComponent.getRepayAmount());
            repayApplyBo.setRepaymentBillHandleForDcpList(Lists.newArrayList(RepaymentBillHandleForDcp.builder()
                    .repayTrialPlanListComponent(mergeRepayTrialPlanListComponent)
                    .repayTrialPlanListComponentList(repayTrialPlanListComponentList)
                    .incomeTrialHandleBo(IncomeTrialHandleBo.create())
                    .build()));
            return;
        }
        repayApplyBo.setRepayAmount(repayTrialPlanListComponentList.stream().mapToInt(RepayTrialPlanListComponent::getRepayAmount).sum());
        repayApplyBo.setRepaymentBillHandleForDcpList(
                repayTrialPlanListComponentList.stream()
                        .map(item -> RepaymentBillHandleForDcp.builder()
                                .repayTrialPlanListComponent(item)
                                .incomeTrialHandleBo(IncomeTrialHandleBo.create())
                                .build())
                        .collect(Collectors.toList())
        );
    }


    private PayToolItem buildInitPayItem(PayToolItem paymentType) {
        return PayToolItem.builder()
                .uid(paymentType.getUid())
                .payType(paymentType.getPayType())
                .payInstrumentNo(paymentType.getPayInstrumentNo())
                .payedAmount(0)
                .payableAmount(0)
                .limitedAmount(0)
                .build();
    }
}