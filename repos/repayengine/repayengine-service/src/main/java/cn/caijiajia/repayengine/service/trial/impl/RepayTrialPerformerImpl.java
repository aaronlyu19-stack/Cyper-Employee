package cn.caijiajia.repayengine.service.trial.impl;

import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v3.bo.OverPay;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.req.*;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepaySubComponentInfo;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.sunline.cls.param.enums.FundTag;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/12/15 15:24
 **/

@Service("repayTrialPerformer")
@Slf4j
public class RepayTrialPerformerImpl implements IRepayTrialPerformer {

    private static final RELog RE_LOG = RELog.of(log);

    private static List<ComponentsEnum> normalDeductComponentList = new ArrayList<>();
    private static List<ComponentsEnum> principalComponentList = new ArrayList<>();
    @Autowired
    private FeecalculatorClient feecalculatorClient;
    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    static {
        normalDeductComponentList.add(ComponentsEnum.PRINCIPAL);
        normalDeductComponentList.add(ComponentsEnum.FEE);
        normalDeductComponentList.add(ComponentsEnum.EARLY_SETTLE_FEE);
        normalDeductComponentList.add(ComponentsEnum.WARRANTY_FEE);
        normalDeductComponentList.add(ComponentsEnum.INTEREST);
        normalDeductComponentList.add(ComponentsEnum.LATE_FEE);
        normalDeductComponentList.add(ComponentsEnum.COMPOUND_INTEREST);
        principalComponentList.add(ComponentsEnum.PRINCIPAL);
        principalComponentList.add(ComponentsEnum.FEE);
    }

    /**
     * feecalculator 分期制还款试算接口
     *
     * @param repayTrialBo
     */
    @Override
    public void repayTrial4Stage(RepayTrialBoV3 repayTrialBo) {
        //构建fc试算的请求报文
        RepaymentTrialReqV3 repaymentTrialReqV3 = buildRepaymentTrialReqV3(repayTrialBo);
        //调用算费系统试算
        RepaymentTrialRespV3 repaymentTrialRespV3 = feecalculatorClient.repayTrial4StageV3(repaymentTrialReqV3);
        //更新试算结果
        refreshRepayTrialResult(repayTrialBo, repaymentTrialRespV3);

    }

    /**
     * feecalculator 账期制还款试算接口
     *
     * @param repayTrialBo
     */
    @Override
    public Map<String, RepaymentTrialRespV3> repayTrial4Bill(RepayTrialBoV3 repayTrialBo) {
        //构建fc试算的请求报文
        BillRepaymentTrialReq billRepaymentTrialReq = buildBillRepaymentTrialReqV3(repayTrialBo);
        //调用算费系统试算
        BillRepaymentTrialResp billRepaymentTrialRespV3 = feecalculatorClient.repayTrial4BillV3(billRepaymentTrialReq);
        //更新还款试算结果
        Map<String, RepaymentTrialRespV3> trialResultMap = refreshFromTrialResult4Bill(repayTrialBo, billRepaymentTrialRespV3);
        //选择更新还款试算结果
        refreshRepaymentTrialRespV3Map(repayTrialBo.getRepayCouponKey(), trialResultMap);

        return trialResultMap;
    }


    /**
     * 构建账期制还款试算接口请求参数
     *
     * @param repayTrialBo 还款试算子领域试算对象
     * @return
     */
    private BillRepaymentTrialReq buildBillRepaymentTrialReqV3(RepayTrialBoV3 repayTrialBo) {
        BillRepaymentTrialReq billRepaymentTrialReqV3 = new BillRepaymentTrialReq();

        //用户uid
        billRepaymentTrialReqV3.setUid(repayTrialBo.getUid());

        //还款申请日期
        billRepaymentTrialReqV3.setRepayDate(DateUtil.toDate(repayTrialBo.getRepayDate()));

        //还款试算金额
        billRepaymentTrialReqV3.setRepayAmount(repayTrialBo.getRepayReqAmount());

        //试算场景
        billRepaymentTrialReqV3.setTrialScene(repayTrialBo.getTrialScene());

        //试算类型
        billRepaymentTrialReqV3.setTrialType(ObjectUtils.isEmpty(repayTrialBo.getRepayReqAmount()) || repayTrialBo.getRepayReqAmount() == 0 ? TrialTypeEnum.BY_BILL : TrialTypeEnum.BY_AMOUNT);

        //订单试算规则-还款试算获得，入账试算透传
        billRepaymentTrialReqV3.setRepayTrialConfigsMap(repayTrialBo.getRepayTrialConfig());

        //优惠券信息
        billRepaymentTrialReqV3.setCoupons(convert2TrialCouponList(repayTrialBo));

        //溢缴款信息
        billRepaymentTrialReqV3.setOverPay(convert2OverPay(repayTrialBo));

        //试算单明细
        billRepaymentTrialReqV3.setTrialDeducts(convert2TrialDeductList(repayTrialBo));

        //试算订单信息
        billRepaymentTrialReqV3.setOrderList(convert2TrialOrderList(repayTrialBo));

        //试算账期号
        billRepaymentTrialReqV3.setStmtNo(repayTrialBo.getBillNo());
        billRepaymentTrialReqV3.setStmtNos(repayTrialBo.getBillNoList());

        billRepaymentTrialReqV3.setBizSerialNo(repayTrialBo.getBizSerial());
        billRepaymentTrialReqV3.setFlowScene(repayTrialBo.getSceneCode());
        billRepaymentTrialReqV3.setExtraInfo(fetchExtraInfo(repayTrialBo));

        return billRepaymentTrialReqV3;
    }


    /**
     * 构建分期制还款试算接口请求参数
     *
     * @param repayTrialBo 还款试算子领域试算对象
     * @return
     */
    private RepaymentTrialReqV3 buildRepaymentTrialReqV3(RepayTrialBoV3 repayTrialBo) {
        RepaymentTrialReqV3 repaymentTrialReqV3 = new RepaymentTrialReqV3();
        repaymentTrialReqV3.setUid(repayTrialBo.getUid());
        //还款申请日期
        repaymentTrialReqV3.setRepayDate(DateUtil.toDate(repayTrialBo.getRepayDate()));

        //还款试算金额
        repaymentTrialReqV3.setRepayAmount(repayTrialBo.getRepayReqAmount());

        //试算类型
        repaymentTrialReqV3.setTrialType(ObjectUtils.isEmpty(repayTrialBo.getRepayReqAmount()) || repayTrialBo.getRepayReqAmount() == 0 ? TrialTypeEnum.BY_ORDER : TrialTypeEnum.BY_AMOUNT);

        //订单试算规则-还款试算获得，入账试算返回
        repaymentTrialReqV3.setRepayTrialConfigsMap(repayTrialBo.getRepayTrialConfig());

        //试算单明细
        repaymentTrialReqV3.setTrialDeducts(convert2TrialDeductList(repayTrialBo));

        //试算订单信息
        repaymentTrialReqV3.setOrderList(convert2TrialOrderList(repayTrialBo));

        //透传扩展域信息
        repaymentTrialReqV3.setExtraInfo(fetchExtraInfo(repayTrialBo));

        repaymentTrialReqV3.setBizSerialNo(repayTrialBo.getBizSerial());
        repaymentTrialReqV3.setFlowScene(repayTrialBo.getSceneCode());
        repaymentTrialReqV3.setTrialSubType(repayTrialBo.getTrialSubType());

        return repaymentTrialReqV3;
    }

    /**
     * 解析分期制还款试算结果
     *
     * @param repayTrialBo
     * @param repaymentTrialRespV3
     * @return
     */
    private void refreshRepayTrialResult(RepayTrialBoV3 repayTrialBo, RepaymentTrialRespV3 repaymentTrialRespV3) {
        List<OrderRepayTrial> orderTrialResultList = listStageOrderTrialResult(repaymentTrialRespV3, null);
        repayTrialBo.setTotalLeftAmount(orderTrialResultList.stream().mapToInt(OrderRepayTrial::getOrderLeftAmount).sum());
        repayTrialBo.setRepayRespAmount(orderTrialResultList.stream().mapToInt(OrderRepayTrial::getOrderRepayAmount).sum());
        repayTrialBo.setRebateRespAmount(orderTrialResultList.stream().mapToInt(OrderRepayTrial::getOrderRebateAmount).sum());
        repayTrialBo.setRefundRespAmount(orderTrialResultList.stream().mapToInt(OrderRepayTrial::getOrderRefundAmount).sum());
        repayTrialBo.setOrderRepayTrialList(orderTrialResultList);
        repayTrialBo.setRepayDetailByDeductList(repaymentTrialRespV3.getRepaymentDetailByDeducts());
        repayTrialBo.setRepayTrialConfig(repaymentTrialRespV3.getRepayTrialConfigsMap());
    }


    /**
     * 解析账期制还款试算结果
     *
     * @param repayTrialBo
     * @param billRepaymentTrialResp
     * @return
     */
    private Map<String, RepaymentTrialRespV3> refreshFromTrialResult4Bill(RepayTrialBoV3 repayTrialBo, BillRepaymentTrialResp billRepaymentTrialResp) {
        //采用不使用优惠券场景下订单的试算结果组装报文(feeCalculator 试算至少要返回一个包含优惠券类型为NONE的列表)
        Map<String, RepaymentTrialRespV3> couponTrialResultMap = classifyTrialResultByCoupon(billRepaymentTrialResp);
        try {
            String defaultCouponKey = ObjectUtils.defaultIfNull(repayTrialBo.getRepayCouponKey(), new StringBuffer(CouponTypeEnum.NONE.name())
                    .append(CommonConst.CHAR_SEPARATOR_DELIMITER)
                    .append(StringUtils.EMPTY)
                    .toString());
            //如试算结果分组后只有一个Key,则取这唯一的一个（入账试算场景)，如果有多个，则取不使用优惠券的那个试算结果（还款试算场景)）
            RepaymentTrialRespV3 defaultRepayTrialRespV3 = couponTrialResultMap.size() == 1 ? couponTrialResultMap.values().iterator().next() : couponTrialResultMap.get(defaultCouponKey);

            List<RepaymentOrderResult> defaultOrderTrialRespV3 = defaultRepayTrialRespV3.getOrderResultMap().values().stream().collect(Collectors.toList());

            repayTrialBo.setStageOrderNoList(getStageOrderNoFromDefaultOrderTrialRespV3(defaultRepayTrialRespV3));
            repayTrialBo.setStagePlanNoList(getStagePlanNoFromDefaultOrderTrialRespV3(defaultOrderTrialRespV3));
            Map<String, StageOrderWrapper> stageOrderWrapperMap = classifyStageOrderWrapperByStageOrderNo(repayTrialBo);
            List<OrderRepayTrial> orderTrialResultList = listStageOrderTrialResult(defaultRepayTrialRespV3, stageOrderWrapperMap);

            repayTrialBo.setTotalLeftAmount(orderTrialResultList.stream().mapToInt(OrderRepayTrial::getOrderLeftAmount).sum());
            repayTrialBo.setRepayRespAmount(orderTrialResultList.stream().mapToInt(OrderRepayTrial::getOrderRepayAmount).sum());
            repayTrialBo.setRebateRespAmount(orderTrialResultList.stream().mapToInt(OrderRepayTrial::getOrderRebateAmount).sum());
            repayTrialBo.setOrderRepayTrialList(orderTrialResultList);
            repayTrialBo.setRepayDetailByDeductList(defaultRepayTrialRespV3.getRepaymentDetailByDeducts());
            repayTrialBo.setRepayTrialConfig(defaultRepayTrialRespV3.getRepayTrialConfigsMap());
        } catch (CjjClientException | CjjServerException e) {
            RE_LOG.infoWithException(e, "feecalculator 账期制试算结果异常，缺少类型为NONE的优惠券信息");
        }
        return couponTrialResultMap;
    }

    private Map<String, StageOrderWrapper> classifyStageOrderWrapperByStageOrderNo(RepayTrialBoV3 repayTrialBo) {
        Map<String, StageOrderWrapper> stageOrderWrapperMap = Maps.newConcurrentMap();
        repayTrialBo.getStageOrderWrapperList().forEach(stageOrderWrapper -> stageOrderWrapperMap.put(stageOrderWrapper.getStageOrderNo(), stageOrderWrapper));
        return stageOrderWrapperMap;
    }

    private List<String> getStageOrderNoFromDefaultOrderTrialRespV3(RepaymentTrialRespV3 defaultRepayTrialRespV3) {
        return defaultRepayTrialRespV3.getOrderResultMap().keySet().stream().map(String::toString).distinct().collect(Collectors.toList());
    }

    private List<String> getStagePlanNoFromDefaultOrderTrialRespV3(List<RepaymentOrderResult> defaultOrderTrialRespV3) {
        List<String> stagePlanNoList = Lists.newArrayList();
        defaultOrderTrialRespV3.stream().forEach(stageOrderItem -> {
            stagePlanNoList.addAll(stageOrderItem.getRepaymentPlanResults().stream().map(RepaymentPlanResult::getStagePlanNo).distinct().collect(Collectors.toList()));
        });
        return stagePlanNoList;
    }

    /**
     * 还款试算结果按照优惠券分组
     */
    private Map<String, RepaymentTrialRespV3> classifyTrialResultByCoupon(BillRepaymentTrialResp billRepaymentTrialResp) {
        if (ObjectUtils.isEmpty(billRepaymentTrialResp) || CollectionUtils.isEmpty(billRepaymentTrialResp.getCouponRepaymentTrialResps())) {
            RE_LOG.info(LogPayLoad.of("feecalculator 账期制试算结果异常，缺少类型为NONE的优惠券信息", billRepaymentTrialResp));
            return null;
        }

        Map<String, RepaymentTrialRespV3> trialResultV3Map = Maps.newHashMap();
        //更新返回报文结构
        billRepaymentTrialResp.getCouponRepaymentTrialResps().forEach(item -> {
            if (ObjectUtils.isEmpty(item.getCoupon())) {
                item.setCoupon(RepayCoupon.builder().couponType(CouponTypeEnum.NONE).build());
            }
            String couponKey = new StringBuffer(item.getCoupon().getCouponType().name())
                    .append(CommonConst.CHAR_SEPARATOR_DELIMITER)
                    .append(ObjectUtils.defaultIfNull(item.getCoupon().getCouponId(), StringUtils.EMPTY))
                    .toString();
            trialResultV3Map.put(couponKey, item.getRepaymentTrialRespV3());
        });
        return trialResultV3Map;
    }


    private List<RepayCoupon> convert2TrialCouponList(RepayTrialBoV3 repayTrialBo) {
        List<RepayCoupon> repayCouponList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(repayTrialBo.getCouponWrapperList())) {
            return null;
        }

        repayTrialBo.getCouponWrapperList().forEach(item -> {
            RepayCoupon repayCoupon = initRepayCoupon(item);
            repayCoupon.setCouponId(item.getCouponId());
            repayCoupon.setCouponType(item.getType());
            repayCouponList.add(repayCoupon);
        });
        if (CollectionUtils.isNotEmpty(repayCouponList) && repayCouponList.size() > 0) {
            repayCouponList.add(RepayCoupon.builder().couponType(CouponTypeEnum.NONE).build());
        }
        return repayCouponList;
    }


    private RepayCoupon initRepayCoupon(CouponWrapper couponWrapper) {
        RepayCoupon repayCoupon = new RepayCoupon();
        if (CouponTypeEnum.REPAY_INTEREST.name().equals(couponWrapper.getType().name())) {
            repayCoupon.setMaxValue(couponWrapper.getValue() * 100); // 转成分
            repayCoupon.setLeftValue(couponWrapper.getValue() * 100); // 转成分
            if (ObjectUtils.isNotEmpty(couponWrapper.getMaxCentAmt()) && couponWrapper.getMaxCentAmt() > 0) {
                repayCoupon.setMaxValue(couponWrapper.getMaxCentAmt());
                repayCoupon.setLeftValue(couponWrapper.getMaxCentAmt());
                return repayCoupon;
            }
        }
        if (CouponTypeEnum.REPAY_INTEREST_DISCOUNT.name().equals(couponWrapper.getType().name())) {
            CouponWrapper.UseCondition useCondition = getUseConditions(couponWrapper);
            repayCoupon.setRate(String.valueOf(useCondition.getDiscountRatioValue()));
            repayCoupon.setMaxValue(useCondition.getRedeemAmtMaxLimit() * 100);
            repayCoupon.setLeftValue(useCondition.getRedeemAmtMaxLimit() * 100);
            if (ObjectUtils.isNotEmpty(couponWrapper.getMaxCentAmt()) && couponWrapper.getMaxCentAmt() > 0) {
                repayCoupon.setMaxValue(couponWrapper.getMaxCentAmt());
                repayCoupon.setLeftValue(couponWrapper.getMaxCentAmt());
                return repayCoupon;
            }

        }
        return repayCoupon;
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

    private OverPay convert2OverPay(RepayTrialBoV3 repayTrialBo) {
        if (ObjectUtils.isNotEmpty(repayTrialBo.getAccountWrapper())) {
            OverPay overPay = new OverPay();
            overPay.setAvailableAmount(repayTrialBo.getAccountWrapper().getAvailableBalance());
            return overPay;
        }
        return null;
    }


    /**
     * 订单维度转换
     */
    private List<OrderRepayTrial> listStageOrderTrialResult(RepaymentTrialRespV3 repayTrialRespV3, Map<String, StageOrderWrapper> stageOrderWrapperMap) {
        if (ObjectUtils.isEmpty(repayTrialRespV3.getOrderResultMap()) || CollectionUtils.isEmpty(repayTrialRespV3.getOrderResultMap().values())) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REPAY_TRIAL_ERROR_ABORT, "算费系统试算报错");
        }
        //解析还款试算结果 BY Order
        List<RepaymentOrderResult> orderTrialResultList = repayTrialRespV3.getOrderResultMap().values().stream().collect(Collectors.toList());
        if (MapUtils.isEmpty(stageOrderWrapperMap)) {
            stageOrderWrapperMap = Maps.newHashMap();
        }
        List<OrderRepayTrial> orderRepayTrialList = Lists.newArrayList();
        Map<String, StageOrderWrapper> finalStageOrderWrapperMap = stageOrderWrapperMap;
        orderTrialResultList.stream().forEach(trialResultStageOrder -> {
            OrderRepayTrial orderRepayTrial = OrderRepayTrial.builder()
                    .stageOrderNo(trialResultStageOrder.getOrderNo())
                    .totalStage(trialResultStageOrder.getTotalStage())
                    .assetBank(finalStageOrderWrapperMap.get(trialResultStageOrder.getOrderNo()) == null ? null : finalStageOrderWrapperMap.get(trialResultStageOrder.getOrderNo()).getBank().name())
                    .assetId(finalStageOrderWrapperMap.get(trialResultStageOrder.getOrderNo()) == null ? null : finalStageOrderWrapperMap.get(trialResultStageOrder.getOrderNo()).getAssetId())
                    .fundTag(finalStageOrderWrapperMap.get(trialResultStageOrder.getOrderNo()) == null ? null : calFundTag(finalStageOrderWrapperMap.get(trialResultStageOrder.getOrderNo())))
                    .loanSubject(finalStageOrderWrapperMap.get(trialResultStageOrder.getOrderNo()) == null ? null : finalStageOrderWrapperMap.get(trialResultStageOrder.getOrderNo()).getLoanSubject())
                    .repayTxnModel(trialResultStageOrder.getRepayTxnModel())
                    .rechargeType(trialResultStageOrder.getRechargeType())
                    .earlySettleTypeEnum(trialResultStageOrder.getEarlySettleType())
                    .orderRepayAmount(IntegerUtil.add(trialResultStageOrder.getRepayAmount(), trialResultStageOrder.getCouponReduceValue()))
                    .orderRebateAmount(IntegerUtil.valueof(trialResultStageOrder.getRebateValue()))
                    .orderRefundAmount(IntegerUtil.valueof(trialResultStageOrder.getRefundAmount()))
                    .realTotPrincipal(trialResultStageOrder.getRealTotPrincipal())
                    .realTotFee(trialResultStageOrder.getRealTotFee())
                    .realTotWarrantyFee(trialResultStageOrder.getRealTotWarrantyFee())
                    .realTotEarlySettleFee(trialResultStageOrder.getRealTotEarlySettleFee())
                    .realTotLateFee(trialResultStageOrder.getRealTotLateFee())
                    .realTotInterest(trialResultStageOrder.getRealTotInterest())
                    .realTotMerchantFee(trialResultStageOrder.getRealTotMerchantFee())
                    .realTotAmcFee(trialResultStageOrder.getRealTotAmcFee())
                    .realTotCompoundInterest(trialResultStageOrder.getRealTotCompoundInterest())
                    .build();
            //订单原始总应还款金额
            AtomicInteger orderLeftAmount = new AtomicInteger();
            trialResultStageOrder.getRepaymentPlanResults().stream().forEach(item -> {
                orderLeftAmount.addAndGet(item.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT).getPreLeftValue());
            });
            orderRepayTrial.setOrderLeftAmount(orderLeftAmount.intValue());
            List<OrderRepayTrial.StageRepayTrial> stageRepayTrialList = fetchStagePlanTrialResultList(trialResultStageOrder);
            orderRepayTrial.setPlanRepayTrialList(stageRepayTrialList);
            orderRepayTrial.setRealTotCouponDownAmt(stageRepayTrialList.stream().filter(item -> item.getRepayCouponDownAmt()!=null).mapToInt(OrderRepayTrial.StageRepayTrial::getRepayCouponDownAmt).sum());
            orderRepayTrialList.add(orderRepayTrial);
        });
        return orderRepayTrialList;
    }

    private String calFundTag(StageOrderWrapper stageOrderWrapper) {
        if(stageOrderWrapper == null || StringUtils.isBlank(stageOrderWrapper.getFundTag())){
            return null;
        }
        String fundTag = stageOrderWrapper.getFundTag();
        if(FundTag.HOLD.name().equals(fundTag) || FundTag.IGNORE.name().equals(fundTag)){
            return FundTag.HOLD.name();
        }
        return null;
    }

    /**
     * 分期维度转换
     */
    private List<OrderRepayTrial.StageRepayTrial> fetchStagePlanTrialResultList(RepaymentOrderResult trialResultOrder) {
        List<OrderRepayTrial.StageRepayTrial> stagePlanTrialResultList = Lists.newArrayList();
        trialResultOrder.getRepaymentPlanResults().stream().forEach(trialResultStagePlan -> {
            OrderRepayTrial.StageRepayTrial stageRepayTrial = OrderRepayTrial.StageRepayTrial.builder()
                    .stageOrderNo(trialResultOrder.getOrderNo())
                    .stagePlanNo(trialResultStagePlan.getStagePlanNo())
                    .stageNo(trialResultStagePlan.getStageNo())
                    .pmtDueDate(trialResultStagePlan.getPmtDueDate())
                    .billNo(trialResultStagePlan.getStmtNo())
                    .planAllPayOff(PlanStatusEnum.ONCE_PAY_OFF.equals(trialResultStagePlan.getPlanStatus()))
                    .planRepayAmount(trialResultStagePlan.getRepayAmount())
                    .repayScene(trialResultStagePlan.getRepayScene())
                    .rechargeType(trialResultStagePlan.getRechargeType())
                    .totalLeftAmount(trialResultStagePlan.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT).getPreLeftValue())
                    .repayComponentInfo(fetchTrialComponentInfoByPlan(trialResultStagePlan.getAdjustAmountInfoBo()))
                    .subRepayComponentInfo(fetchTrialSubComponentInfoByPlan(trialResultStagePlan.getSubAdjustAmountInfoBo()))
                    .principal(fetchTrialComponentAmount(trialResultStagePlan, ComponentsEnum.PRINCIPAL))
                    .interest(fetchTrialComponentAmount(trialResultStagePlan, ComponentsEnum.INTEREST))
                    .warrantyFee(fetchTrialComponentAmount(trialResultStagePlan, ComponentsEnum.WARRANTY_FEE))
                    .fee(fetchTrialComponentAmount(trialResultStagePlan, ComponentsEnum.FEE))
                    .lateFee(fetchTrialComponentAmount(trialResultStagePlan, ComponentsEnum.LATE_FEE))
                    .earlySettleFee(fetchTrialComponentAmount(trialResultStagePlan, ComponentsEnum.EARLY_SETTLE_FEE))
                    .amcFee(fetchTrialComponentAmount(trialResultStagePlan, ComponentsEnum.AMC_FEE))
                    .postTotalAmount(fetchTrialPostComponentAmount(trialResultStagePlan, ComponentsEnum.AMOUNT))
                    .postPrincipal(fetchTrialPostComponentAmount(trialResultStagePlan, ComponentsEnum.PRINCIPAL))
                    .postInterest(fetchTrialPostComponentAmount(trialResultStagePlan, ComponentsEnum.INTEREST))
                    .postWarrantyFee(fetchTrialPostComponentAmount(trialResultStagePlan, ComponentsEnum.WARRANTY_FEE))
                    .postFee(fetchTrialPostComponentAmount(trialResultStagePlan, ComponentsEnum.FEE))
                    .postLateFee(fetchTrialPostComponentAmount(trialResultStagePlan, ComponentsEnum.LATE_FEE))
                    .postEarlySettleFee(fetchTrialPostComponentAmount(trialResultStagePlan, ComponentsEnum.EARLY_SETTLE_FEE))
                    .postAmcFee(fetchTrialPostComponentAmount(trialResultStagePlan, ComponentsEnum.AMC_FEE))
                    .repayCouponDownAmt(fetchTrialCouponComponentAmount(trialResultStagePlan, ComponentsEnum.AMOUNT))
                    .build();
            stagePlanTrialResultList.add(stageRepayTrial);
        });
        return stagePlanTrialResultList;
    }

    private List<RepayComponentInfo> fetchTrialComponentInfoByPlan(Map<ComponentsEnum, AdjustAmountInfoBo> componentsTrialResultMap) {
        List<RepayComponentInfo> trialComponentResultList = Lists.newArrayList();
        componentsTrialResultMap.forEach((k, v) -> {
            RepayComponentInfo repayComponentInfo = RepayComponentInfo.builder().build();
            repayComponentInfo.setComponentsEnum(k);
            repayComponentInfo.setRepayAmount(v.getRepayValue());
            trialComponentResultList.add(repayComponentInfo);
        });
        return trialComponentResultList;
    }

    private List<RepaySubComponentInfo> fetchTrialSubComponentInfoByPlan(Map<SubComponentsEnum, AdjustAmountInfoBo> subAdjustAmountInfoMap) {
        if(MapUtils.isEmpty(subAdjustAmountInfoMap)){
            return Lists.newArrayList();
        }
        List<RepaySubComponentInfo> trialSubComponentResultList = Lists.newArrayList();
        subAdjustAmountInfoMap.forEach((k, v) -> {
            RepaySubComponentInfo repayComponentInfo = RepaySubComponentInfo.builder().build();
            repayComponentInfo.setComponentsEnum(k);
            repayComponentInfo.setRepayAmount(v.getRepayValue());
            trialSubComponentResultList.add(repayComponentInfo);
        });
        return trialSubComponentResultList;
    }

    private Integer fetchTrialComponentAmount(RepaymentPlanResult trialResultStagePlan, ComponentsEnum component) {
        return trialResultStagePlan.getAdjustAmountInfoBo().get(component) == null ? IntegerUtil.nullToZeroInt(null) : trialResultStagePlan.getAdjustAmountInfoBo().get(component).getRepayValue();
    }

    /**
     * 试算后剩余应还金额获取
     * @param trialResultStagePlan
     * @param component
     * @return
     */
    private Integer fetchTrialPostComponentAmount(RepaymentPlanResult trialResultStagePlan, ComponentsEnum component) {
        return trialResultStagePlan.getAdjustAmountInfoBo().get(component) == null ? IntegerUtil.nullToZeroInt(null) : trialResultStagePlan.getAdjustAmountInfoBo().get(component).getPostLeftValue();
    }

    private Integer fetchTrialCouponComponentAmount(RepaymentPlanResult trialResultStagePlan, ComponentsEnum component) {
        return trialResultStagePlan.getAdjustAmountInfoBo().get(component) == null ? IntegerUtil.nullToZeroInt(null) : trialResultStagePlan.getAdjustAmountInfoBo().get(component).getRepayCouponDownValue();
    }


    /**
     * 构造入账试算的扣款单/试算单名称
     *
     * @param repayTrialBo
     * @return
     */
    private List<TrialDeduct> convert2TrialDeductList(RepayTrialBoV3 repayTrialBo) {
        List<TrialDeduct> trialDeductList = Lists.newArrayList();
        List<DeductBill> successDeductBillList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(repayTrialBo.getDeductBillList())) {
            successDeductBillList = repayTrialBo.getDeductBillList().stream().filter(item -> DeductStatus.DEDUCT_SUCCESS.name().equals(item.getDeductStatus().name())).collect(Collectors.toList());
        }
        successDeductBillList.stream().forEach(item -> {
            TrialDeduct trialDeduct = new TrialDeduct();
            trialDeduct.setBizSerial(item.getDeductBillNo());
            trialDeduct.setTrialAmount(item.getRealDeductAmount());
            trialDeduct.setOrder(item.getDeductSeqNo());
            trialDeduct.setTrialComponents(fetchRepayComponents(item));
            trialDeductList.add(trialDeduct);
        });
        return trialDeductList;
    }

    /**
     * 构造还款试算/入账试算的订单/分期明细
     *
     * @param repayTrialBo
     * @return
     */
    private List<RepaymentOrderV3> convert2TrialOrderList(RepayTrialBoV3 repayTrialBo) {
        List<RepaymentOrderV3> repaymentOrderV3List = Lists.newArrayList();
        if (CollectionUtils.isEmpty(repayTrialBo.getStageOrderWrapperList())) {
            return repaymentOrderV3List;
        }

        repayTrialBo.getStageOrderWrapperList().stream().forEach(stageOrderItem -> {
            RepaymentOrderV3 stageOrderV3 = new RepaymentOrderV3();
            List<RepaymentStagePlanV3> stagePlanV3List = Lists.newArrayList();
            stageOrderV3.setOrderNo(stageOrderItem.getStageOrderNo());
            stageOrderV3.setUid(stageOrderItem.getUid());
            stageOrderItem.getPlanInfoList().stream().forEach(stagePlanItem -> {
                        RepaymentStagePlanV3 stagePlanV3 = new RepaymentStagePlanV3();
                        stagePlanV3.setStagePlanNo(stagePlanItem.getStagePlanNo());
                        stagePlanV3.setStageNo(stagePlanItem.getStageNo());
                        stagePlanV3List.add(stagePlanV3);
                    }
            );
            stageOrderV3.setRepayStagePlanList(stagePlanV3List);
            stageOrderV3.setBankRepayPlans(repayTrialV3Tool.assembleBankStagePlansV3(repayTrialBo.getStagePlanRepayComponentList()));
            repaymentOrderV3List.add(stageOrderV3);
        });
        return repaymentOrderV3List;
    }


    /**
     * 获取本次入账的成分列表
     */
    private List<ComponentsEnum> fetchRepayComponents(DeductBill deductBill) {
        List<ComponentsEnum> componentList = Lists.newArrayList();
        if (DeductBillType.PRINCIPAL_INTEREST.equals(deductBill.getDeductBillType())) {
            componentList.addAll(principalComponentList);
        } else {
            componentList.addAll(normalDeductComponentList);
        }
        return componentList;
    }

    /**
     * 更新还款试算结果
     */
    private void refreshRepaymentTrialRespV3Map(String repayCouponKey, Map<String, RepaymentTrialRespV3> repaymentTrialRespV3Map) {
        //如果 repayCouponKey 为空则说明是单独的还款试算过程中的试算
        if (ObjectUtils.isEmpty(repayCouponKey)) {
            return;
        }
        //解析还款试算结果(对于还款主流程中的试算只会存在有一个优惠券和没有优惠券两种情况)
        if (repaymentTrialRespV3Map.isEmpty() || repaymentTrialRespV3Map.size() == 1) {
            //如果用户没有使用优惠券，则 repayTrialBo.getRepayCouponKey() == null
            return;
        }
        //删除Key值不为 repayCouponKey 的试算结果
        List<String> trialCouponKeyList = repaymentTrialRespV3Map.keySet().stream().map(String::toString).collect(Collectors.toList());
        trialCouponKeyList.forEach(trialCouponKey -> {
            if (!trialCouponKey.equals(repayCouponKey)) {
                repaymentTrialRespV3Map.remove(trialCouponKey);
            }
        });
    }


    private JSONObject fetchExtraInfo(RepayTrialBoV3 repayTrialBo) {
        JSONObject extraInfoJsonObject = new JSONObject();
        if (repayTrialBo.getExtraMap() != null && repayTrialBo.getExtraMap().size() > 0) {
            extraInfoJsonObject = JSONObject.parseObject(JSON.toJSONString(repayTrialBo.getExtraMap()));
        }
        return extraInfoJsonObject;
    }
}
