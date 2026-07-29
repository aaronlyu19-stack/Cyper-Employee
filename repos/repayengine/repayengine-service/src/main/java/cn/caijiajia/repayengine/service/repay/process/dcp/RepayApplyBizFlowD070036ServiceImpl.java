package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.CouponDeductVo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.IncomeTrialHandleBo;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.dcp.util.LoanIncomeUtils;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillUtils;
import cn.caijiajia.repayengine.service.monitor.incomeresulttoas.IncomeResultToAsService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 入账试算
 *
 * @author liMingLiang
 * @date 2020/10/27
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD070036ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    /**
     * 扣款结束状态
     */
    private static final Set<DeductStatus> DEDUCT_FINISH_SET = Sets.newHashSet(DeductStatus.DEDUCT_SUCCESS, DeductStatus.DEDUCT_FAILED);

    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayCommonTrialService repayCommonTrialService;

    @Autowired
    private IRepayTrialPerformer repayTrialPerformer;

    @Autowired
    private CouponClient couponClient;

    @Autowired
    private AccountClient accountClient;

    @Autowired
    private IRepayDataService repayDataService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D070036;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            doIncomeTrial(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "账期制入账试算「D070036」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void doIncomeTrial(RepayApplyContext repayContext) {

        List<DeductBill> allDeductBill4RepayApplyList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo()).stream()
                .filter(item -> item.getDeductStatus() != DeductStatus.ABORTED)
                .collect(Collectors.toList());

        if (!allDeductBill4RepayApplyList.stream().allMatch(item -> DEDUCT_FINISH_SET.contains(item.getDeductStatus()))) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR.getMsg(), repayContext.getBo().getRepayApplyNo()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR);
        }

        Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap = repayContext.getBo().getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        Map<String, List<DeductBill>> allDeductBill4RepaymentBillMap = allDeductBill4RepayApplyList.stream().collect(Collectors.groupingBy(DeductBill::getRepaymentBillNo));


        allDeductBill4RepaymentBillMap.forEach((repaymentBillNo, deductBill4RepaymentBill) -> {
            RepaymentBillHandleForDcp repaymentBillHandleForDcp = repaymentBillHandleForDcpMap.get(repaymentBillNo);
            IncomeTrialHandleBo incomeTrialHandleBo = repaymentBillHandleForDcp.getIncomeTrialHandleBo();

            // 构建本次试算的优惠券或扣款单(如有)
            DeductBill couponDeductBill = updateAndFetchCouponDeductBill(deductBill4RepaymentBill);
            if (couponDeductBill != null) {
                CouponDeductVo couponDeductVo = convert2CouponDeductVo(couponDeductBill);
                incomeTrialHandleBo.setCouponDeductVo(couponDeductVo);
                incomeTrialHandleBo.setCouponDeductBillNo(couponDeductBill.getDeductBillNo());
            }

            // 获取当前要入账的扣款单
            List<DeductBill> deductSuccessBillList = LoanIncomeUtils.fetchDeductSuccessBill(deductBill4RepaymentBill);
            // 扣款成功，则需要入账，否则直接更新当前扣款单为入账失败
            if (deductSuccessBillList.stream().noneMatch(item -> !PayType.isDeductPay(item.getPayType()) && !PayType.isCouponPay(item.getPayType()))) {
                incomeTrialHandleBo.setLoanIncomeStep(IncomeTrialHandleBo.LoanIncomeStepEnum.TRIAL_FINISH);
                return;
            }


            // 入账试算
            DeductBillUtils.arrangeDeductSeqNo(deductSuccessBillList);
            IncomeTrialRespV2 incomeTrialResp = incomeTrialV3(repayContext, repaymentBillHandleForDcp.getRepayTrialPlanListComponent(), deductSuccessBillList);
            incomeTrialHandleBo.setIncomeTrialResp(incomeTrialResp);
            incomeTrialHandleBo.setLoanIncomeStep(IncomeTrialHandleBo.LoanIncomeStepEnum.TRIAL_FINISH);
        });
    }

    /**
     * feecalculator 入账试算
     *
     * @param repayContext                - 本次还款请求相关信息
     * @param repayTrialPlanListComponent - 拆单信息
     * @return 入账试算结果
     */
    private IncomeTrialRespV2 incomeTrialV3(RepayApplyContext repayContext, RepayTrialPlanListComponent repayTrialPlanListComponent, List<DeductBill> deductBillList) {

        RepayTrialBoV3 repayTrialBo = initRepayTrialBoV3(repayContext.getBo(), repayTrialPlanListComponent, deductBillList);

        //调用底层算费系统进行还款试算，试算结果 BY 优惠券分组
        Map<String, RepaymentTrialRespV3> repaymentTrialRespV3Map = repayTrialPerformer.repayTrial4Bill(repayTrialBo);

        IncomeResultToAsService.assembleEarlySettleForStageOrderContext(repayContext, repayTrialBo);

        //试算结果解析
        RepaymentTrialRespV3 repaymentTrialRespV3 = repaymentTrialRespV3Map.get(repayTrialBo.getRepayCouponKey());

        return repayTrialV3Tool.convert2IncomeTrialRespV2(repayTrialBo, repaymentTrialRespV3);
    }

    /**
     * 构建入账试算请求对象
     */
    private RepayTrialBoV3 initRepayTrialBoV3(RepayApplyBo repayApplyBo, RepayTrialPlanListComponent repayTrialPlanListComponent, List<DeductBill> deductSuccessBillList) {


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
        List<String> stageOrderNoList = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getStageOrderNo).collect(Collectors.toList());
        List<String> stagePlanNoList = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getStagePlanNo).collect(Collectors.toList());
        repayTrialBo.setStageOrderNoList(stageOrderNoList);
        repayTrialBo.setStagePlanNoList(stagePlanNoList);
        repayTrialV3Tool.refreshRepayTrialBoByStage(repayTrialBo);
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
                //couponWrapper.setValue(deductBillItem.getRealDeductAmount());
                couponWrapper.setMaxCentAmt(deductBillItem.getRealDeductAmount());
                repayTrialBo.setRepayCouponKey(new StringBuffer(couponWrapper.getType().name()).append(CommonConst.CHAR_SEPARATOR_DELIMITER).append(couponWrapper.getCouponId()).toString());
                repayTrialBo.setCouponWrapperList(Lists.newArrayList(couponWrapper));
            }
            if (PayType.isDeductPay(deductBillItem.getPayType())) {
                CouponWrapper couponWrapper = couponClient.getCouponByCouponId(deductBillItem.getPayInstrumentNo());
                CouponWrapper.UseCondition useCondition = getUseConditions(couponWrapper);
                couponWrapper.setMaxCentAmt(deductBillItem.getRealDeductAmount());
                //useCondition.setDiscountRatioValue(new BigDecimalBuilder(deductBillItem.getRealDeductAmount()).multiply(100).intValue());
                //useCondition.setRedeemAmtMaxLimit(new BigDecimalBuilder(deductBillItem.getRealDeductAmount()).multiply(100).intValue());
                repayTrialBo.setRepayCouponKey(new StringBuffer(couponWrapper.getType().name()).append(CommonConst.CHAR_SEPARATOR_DELIMITER).append(couponWrapper.getCouponId()).toString());
                repayTrialBo.setCouponWrapperList(Lists.newArrayList(couponWrapper));
            }
            if (PayType.isOverPay(deductBillItem.getPayType())) {
                AccountWrapper accountWrapper = accountClient.getActiveDebitOverPayAccountByUid(repayApplyBo.getUid());
                accountWrapper.setAvailableBalance(deductBillItem.getRealDeductAmount());
                accountWrapper.setAvailableBalance(deductBillItem.getRealDeductAmount());
                accountWrapperReference.set(accountWrapper);
            }
        });
        repayTrialBo.setAccountWrapper(accountWrapperReference.get());
    }

    /**
     * 构造优惠券-折扣券对象
     */
    private CouponDeductVo convert2CouponDeductVo(BaseDeductBill deductBill) {
        if (deductBill == null) {
            return null;
        }
        CouponDeductVo coupon = new CouponDeductVo();
        CouponWrapper couponWrapper = couponClient.getCouponByCouponId(deductBill.getPayToolItem().getPayInstrumentNo());

        // 更新优惠券累计已使用金额(第一次使用则累计已使用金额为0)
        coupon.setUsedValue(0);
        coupon.setLeftValue(deductBill.getDeductAmount());
        coupon.setUid(deductBill.getUid());
        coupon.setCouponTypeEnum(couponWrapper.getType());
        // 未看到该字段的用途，此处保持原样，不进行变动
        coupon.setOrderId(deductBill.getDeductBillNo());
        coupon.setCouponId(deductBill.getPayToolItem().getPayInstrumentNo());
        coupon.setUseConditions(couponWrapper.getUseConditions());
        // 如果优惠券可用金额和实际提交金额不等，则使用其中金额较小者作为实际扣款金额,优惠券系统金额单位为元，交易流程金额单位为分
        // 优惠券 value - 传值，折扣券 value -折扣比例
        if (CouponTypeEnum.REPAY_INTEREST == coupon.getCouponTypeEnum()) {
            coupon.setValue(Math.min(TradeUtils.nvl(couponWrapper.getValue(), 0) * 100, deductBill.getDeductAmount()));
        } else if (CouponTypeEnum.REPAY_INTEREST_DISCOUNT == coupon.getCouponTypeEnum()) {
            coupon.setValue(Integer.parseInt(JSON.parseArray(couponWrapper.getUseConditions()).getJSONObject(0).getString("discountRatioValue")));
        } else {
            RE_LOG.warn(null, LogPayLoad.of("优惠券信息有误，可能有问题，请排查", coupon));
        }
        return coupon;
    }

    /**
     * 从扣款单列表中获取优惠券类型的扣款单，目前仅支持一个优惠券的情况,返回可能为null
     *
     * @param deductBillList 扣款单列表
     * @return 优惠券类型的扣款单
     */
    private DeductBill updateAndFetchCouponDeductBill(List<DeductBill> deductBillList) {
        if (deductBillList.stream()
                .filter(item -> !PayType.isCouponPay(item.getPayType()) && !PayType.isDeductPay(item.getPayType()))
                .allMatch(item -> item.getDeductStatus().equals(DeductStatus.DEDUCT_FAILED))) {
            deductBillList.stream()
                    .filter(item -> PayType.isCouponPay(item.getPayType()) || PayType.isDeductPay(item.getPayType()))
                    .filter(item -> item.getDeductStatus().equals(DeductStatus.DEDUCT_SUCCESS))
                    .forEach(deductBill -> {
                        DeductBill fetchDeductBill = deductBillService.getByDeductBillNo(deductBill.getDeductBillNo());
                        fetchDeductBill.setRealDeductAmount(0);
                        repayDataService.repayDeductBillFailure(fetchDeductBill);
                    });
            return null;
        }
        List<DeductBill> couponDeductBillList = deductBillList.stream()
                .filter(item -> PayType.isCouponPay(item.getPayType()) || PayType.isDeductPay(item.getPayType()))
                .filter(item -> item.getDeductStatus().equals(DeductStatus.DEDUCT_SUCCESS))
                .sorted(Comparator.comparingInt(DeductBill::getDeductSeqNo)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(couponDeductBillList)) {
            return null;
        }
        return couponDeductBillList.get(0);
    }


    private CouponWrapper.UseCondition getUseConditions(CouponWrapper couponWrapper) {
        String useConditions = couponWrapper.getUseConditions();
        if (StringUtils.isBlank(useConditions)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_COUPON_INFO_ERROR);
        }
        List<CouponWrapper.UseCondition> useConditionList = JSON.parseArray(useConditions, CouponWrapper.UseCondition.class);
        if (org.apache.commons.collections.CollectionUtils.isEmpty(useConditionList)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_COUPON_INFO_ERROR);
        }
        return useConditionList.get(0);
    }
}
