package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 客账入账前资方入账
 * @author: wuqingwu
 * @create: 2024/01/08 15:57
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070031)
public class RepayApplyBizFlowPE070031ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    private static final RELog RE_LOG = RELog.of(log);
    /**
     * 扣款结束状态
     */
    private static final Set<DeductStatus> DEDUCT_FINISH_SET = Sets.newHashSet(DeductStatus.DEDUCT_SUCCESS, DeductStatus.DEDUCT_FAILED);
    private static final String BEFORE_LOAN = "BEFORE_LOAN";
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IRepayCommonTrialService repayCommonTrialService;

    @Autowired
    private IRepayTrialPerformer repayTrialPerformer;
    @Autowired
    private CouponClient couponClient;

    @Autowired
    private AccountClient accountClient;
    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;
    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070031;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        RepayApplyBo repayApplyBo = repayContext.getBo();
        try {
            dealProcess(repayApplyBo,repayContext.getDcpEarlyRepayCurrPlanFlag());
        } catch (Exception e) {
            RE_LOG.warn(e, "客账入账前资方入账「PE070031」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyBo repayApplyBo,Boolean earlyRepayCurrPlan) {
        List<DeductBill> allDeductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo()).stream()
                .filter(item -> item.getDeductStatus() != DeductStatus.ABORTED)
                .collect(Collectors.toList());

        if (!allDeductBillList.stream().allMatch(item -> DEDUCT_FINISH_SET.contains(item.getDeductStatus()))) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR.getMsg(), repayApplyBo.getRepayApplyNo()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR);
        }

        Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap = repayApplyBo.getRepaymentBillHandleForDcpList()
                .stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        Map<String, List<DeductBill>> allDeductBill4RepaymentBillMap = allDeductBillList.stream().collect(Collectors.groupingBy(DeductBill::getRepaymentBillNo));

        allDeductBill4RepaymentBillMap.forEach((repaymentBillNo, deductBillList) -> {
            RepaymentBillHandleForDcp repaymentBillHandleForDcp = repaymentBillHandleForDcpMap.get(repaymentBillNo);

            //扣款失败不处理
            if(CollectionUtils.isEmpty(deductBillList) || deductBillList.stream().noneMatch(item -> DeductStatus.DEDUCT_SUCCESS == item.getDeductStatus())){
                return;
            }
            List<DeductBill> successDeductBillList = deductBillList.stream().filter(item -> DeductStatus.DEDUCT_SUCCESS == item.getDeductStatus()).collect(Collectors.toList());
            //资方扣款则不需要处理，不存在既有DOCKING也有PAYMENT
            if(successDeductBillList.stream().map(DeductBill::getPayChannel).anyMatch(PayChannel::isDocking)){
                return;
            }
            //未配置资金包不进行处理
            if(repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList().stream().noneMatch(item -> configFunctions.needFundIncomeEarly(item.getAssetBank(), item.getAssetId()))){
                return;
            }
            List<RepayTrialPlanListComponent>  planListComponentList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList();

            List<String> incomeOrderNoList = planListComponentList.stream()
                    .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                    .flatMap(Collection::stream)
                    .filter(item -> repayTrialV3Tool.checkRechargeType(item.getRechargeType()))
                    .map(StagePlanRepayComponent::getStageOrderNo).distinct()
                    .collect(Collectors.toList());
            //不存在需要回灌的分期订单信息
            if(CollectionUtils.isEmpty(incomeOrderNoList)){
                return;
            }
            //试算
            List<OrderRepayTrial> orderIncomeTrialList = incomeTrialV3(repayApplyBo,planListComponentList,successDeductBillList);

            //过滤出需要通知的订单
            orderIncomeTrialList = orderIncomeTrialList.stream().filter(item -> configFunctions.needFundIncomeEarly(BankEnum.valueOf(item.getAssetBank()), item.getAssetId())
                                        && incomeOrderNoList.contains(item.getStageOrderNo())).collect(Collectors.toList());

            if(CollectionUtils.isEmpty(orderIncomeTrialList)){
                return;
            }
            DeductBill deductBill = filterDeductBill(successDeductBillList);
            //资方入账
            HashMap<String, Object> extMap = Maps.newHashMap();
            extMap.put(CommonConst.BIZ_FACTS_KEY_DCP_EARLY_REPAY_CURR_PLAN, earlyRepayCurrPlan);
            incomeNotifyBank(orderIncomeTrialList,deductBill, extMap);
            //更新流水号，表明该还款单已完成资方入账
            repaymentBillHandleForDcp.setIncomeNotifyBizSerial(deductBill.getRepaymentBillNo());
        });
    }

    private void incomeNotifyBank(List<OrderRepayTrial> orderIncomeTrialList, DeductBill deductBill,Map<String,Object> extMap) {
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(deductBill.getRepayApplyNo(), false);

        Map<String, List<OrderRepayTrial>> orderIncomeTriaMap = orderIncomeTrialList.stream().collect(Collectors.groupingBy(OrderRepayTrial::getAssetBank));
        orderIncomeTriaMap.forEach((assetBank,orderTrialList) ->{
            List<IncomeNotify> incomeNotifyList = Lists.newArrayList();
            orderIncomeTrialList.forEach( orderRepayTrial -> {
                IncomeNotify incomeNotify = IncomeNotify.builder()
                        .bank(orderRepayTrial.getAssetBank())
                        .stageOrderNo(orderRepayTrial.getStageOrderNo())
                        .bizSerial(assetBank + "_" + deductBill.getRepaymentBillNo())
                        .uid(repayApply.getUid())
                        .deductChannel(deductBill.fetchExtInfo().getRepayChannel())
                        .thidPartSerial(deductBill.fetchExtInfo().getThirdPartySerial())
                        .accountingStage(BEFORE_LOAN)
                        .repaymentDate(repayApply.getCreateAt())
                        .ext(JSON.toJSONString(extMap))
                        .build();
                List<IncomeNotify.NotifyPlan> notifyPlanList = Lists.newArrayList();
                orderRepayTrial.getPlanRepayTrialList().forEach( planRepayTrial -> {
                    IncomeNotify.NotifyPlan notifyPlan = IncomeNotify.NotifyPlan.builder()
                            .stageOrderNo(orderRepayTrial.getStageOrderNo())
                            .stageNo(planRepayTrial.getStageNo())
                            .realRepayAmount(planRepayTrial.getPlanRepayAmount())
                            .principle(sumComponentAmount(ComponentsEnum.PRINCIPAL, planRepayTrial.getRepayComponentInfo()))
                            .fee(sumComponentAmount(ComponentsEnum.FEE, planRepayTrial.getRepayComponentInfo()))
                            .warrantyFee(sumComponentAmount(ComponentsEnum.WARRANTY_FEE, planRepayTrial.getRepayComponentInfo()))
                            .repayDate(repayApply.getCreateAt())
                            .build();
                    notifyPlanList.add(notifyPlan);
                });
                incomeNotify.setNotifyPlans(notifyPlanList);
                incomeNotifyList.add(incomeNotify);
            });

            //通知资金
            try {
                bankGateWayClient.incomeNotifyList(assetBank, incomeNotifyList);
            } catch (Exception e) {
                RE_LOG.warn(e, LogPayLoad.of("向BG通知资方先入账结果数据,发生异常:{}", incomeNotifyList));
                throw e;
            }
        });
    }

    private Integer sumComponentAmount(ComponentsEnum componentsEnum, List<RepayComponentInfo> repayComponentInfoList) {
        return repayComponentInfoList.stream().filter(item -> componentsEnum == item.getComponentsEnum()).mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getRepayAmount(), 0)).sum();
    }

    private List<OrderRepayTrial> incomeTrialV3(RepayApplyBo repayApplyBo, List<RepayTrialPlanListComponent> planListComponentList, List<DeductBill> successDeductBillList) {
        RepayTrialBoV3 repayTrialBo = initRepayTrialBoV3(repayApplyBo, planListComponentList, successDeductBillList);

        //调用底层算费系统进行还款试算，试算结果 BY 优惠券分组
        repayTrialPerformer.repayTrial4Bill(repayTrialBo);

        //试算结果解析
        return repayTrialBo.getOrderRepayTrialList();

    }

    /**
     * 构建入账试算请求对象
     */
    private RepayTrialBoV3 initRepayTrialBoV3(RepayApplyBo repayApplyBo, List<RepayTrialPlanListComponent> planListComponentList, List<DeductBill> deductSuccessBillList) {

        JSONObject repayTrialConfigsMap = null;
        RepayTrialBill repayTrialBill = repayCommonTrialService.safetyGetOneByTrialBillNo(repayApplyBo.getRepayApplyNo());
        if (ObjectUtils.isNotEmpty(repayTrialBill) && ObjectUtils.isNotEmpty(repayTrialBill.getExtInfo())) {
            repayTrialConfigsMap = repayTrialBill.getExtInfo().getRepayTrialConfigsMap();
        }

        List<DeductBill> trialDeductBillList = deductSuccessBillList.stream()
                .filter(deductBillItem -> !PayType.isCouponPay(deductBillItem.getPayType()))
                .filter(deductBillItem -> !PayType.isDeductPay(deductBillItem.getPayType()))
                .collect(Collectors.toList());

        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(repayApplyBo.getUid())
                .bizSerial(repayApplyBo.getBizSerial())
                .repayApplyNo(repayApplyBo.getRepayApplyNo())
                .repayDate(repayApplyBo.getRepayApplyDate())
                .repayTrialConfig(ObjectUtils.defaultIfNull(repayTrialConfigsMap, null))
                .deductBillList(trialDeductBillList)
                .businessTypeList(Lists.newArrayList(BusinessTypeEnum.ENJOY_PAY,BusinessTypeEnum.FUN_PAY))
                .stageOrderStatusList(Lists.newArrayList(StageOrderStatus.THIRD_PAYING))
                .repayWay(repayApplyBo.getRepayWay())
                .repayCategory(repayApplyBo.getRepayCategory())
                .repayReqAmount(deductSuccessBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum())
                .build();

        //更新订单信息
        List<String> stageOrderNoList = planListComponentList.stream().map(RepayTrialPlanListComponent::getStagePlanRepayComponentList).flatMap(Collection::stream).map(StagePlanRepayComponent::getStageOrderNo).collect(Collectors.toList());
        List<String> stagePlanNoList = planListComponentList.stream().map(RepayTrialPlanListComponent::getStagePlanRepayComponentList).flatMap(Collection::stream).map(StagePlanRepayComponent::getStagePlanNo).collect(Collectors.toList());
        repayTrialBo.setStageOrderNoList(stageOrderNoList);
        repayTrialBo.setStagePlanNoList(stagePlanNoList);
        repayTrialV3Tool.refreshRepayTrialBoOrderInfo(repayTrialBo);
        //更新特殊扣款单信息
        refreshCouponAndOverPayDeduct(repayApplyBo, deductSuccessBillList, repayTrialBo);

        return repayTrialBo;
    }

    private void refreshCouponAndOverPayDeduct(RepayApplyBo repayApplyBo, List<DeductBill> deductSuccessBillList, RepayTrialBoV3 repayTrialBo) {
        AtomicReference<AccountWrapper> accountWrapperReference = new AtomicReference<>();
        repayTrialBo.setRepayCouponKey(new StringBuffer(CouponTypeEnum.NONE.name()).append(CommonConst.CHAR_SEPARATOR_DELIMITER).toString());
        deductSuccessBillList.stream().forEach(deductBillItem -> {
            if (PayType.isCouponPay(deductBillItem.getPayType())) {
                CouponWrapper couponWrapper = couponClient.getCouponByCouponId(deductBillItem.getPayInstrumentNo());
                couponWrapper.setMaxCentAmt(deductBillItem.getRealDeductAmount());
                repayTrialBo.setRepayCouponKey(new StringBuffer(couponWrapper.getType().name()).append(CommonConst.CHAR_SEPARATOR_DELIMITER).append(couponWrapper.getCouponId()).toString());
                repayTrialBo.setCouponWrapperList(Lists.newArrayList(couponWrapper));
            }
            if (PayType.isDeductPay(deductBillItem.getPayType())) {
                CouponWrapper couponWrapper = couponClient.getCouponByCouponId(deductBillItem.getPayInstrumentNo());
                couponWrapper.setMaxCentAmt(deductBillItem.getRealDeductAmount());
                repayTrialBo.setRepayCouponKey(new StringBuffer(couponWrapper.getType().name()).append(CommonConst.CHAR_SEPARATOR_DELIMITER).append(couponWrapper.getCouponId()).toString());
                repayTrialBo.setCouponWrapperList(Lists.newArrayList(couponWrapper));
            }
            if (PayType.isOverPay(deductBillItem.getPayType())) {
                AccountWrapper accountWrapper = accountClient.getActiveDebitOverPayAccountByUid(repayApplyBo.getUid());
                accountWrapper.setAvailableBalance(deductBillItem.getRealDeductAmount());
                accountWrapperReference.set(accountWrapper);
            }
        });
        repayTrialBo.setAccountWrapper(accountWrapperReference.get());
    }

    private DeductBill filterDeductBill(List<DeductBill> deductBillList) {
        if (deductBillList.size() == 1) {
            return deductBillList.get(0);
        }
        if(deductBillList.stream().anyMatch(item -> item.getPayChannel().isDocking())){
            return deductBillList.stream().filter(deductBill -> deductBill.getPayChannel().isDocking()).findFirst().get();
        }
        deductBillList.sort(Comparator.comparingInt(BaseDeductBill::getDeductSeqNo).thenComparing(BaseDeductBill::getDeductBillNo));
        return deductBillList.get(0);
    }

}
