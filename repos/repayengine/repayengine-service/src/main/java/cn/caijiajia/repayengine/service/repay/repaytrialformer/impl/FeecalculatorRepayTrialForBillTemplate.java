package cn.caijiajia.repayengine.service.repay.repaytrialformer.impl;


import cn.caijiajia.feecalculator.common.bo.DiscountCoupon;
import cn.caijiajia.feecalculator.common.bo.RepaySplitDetail;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.resp.RepayTrialPlanListComponentVo;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bill.trial.RepayTrialResult;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 账期制试算调用类
 */
@Slf4j
@Service
@Deprecated
public class FeecalculatorRepayTrialForBillTemplate extends RepayTrialTemplate {

    @Override
    public RepayTrialResp doRepayTrial(RepayTrialContext repayTrialContext) {
        RepayTrialBo repayTrialBo = repayTrialContext.getBo();
        RepaymentTrialReq repaymentTrialReq = buildRepaymentTrialReq(repayTrialBo);
        RepaymentTrialResp repaymentTrialResp = repayAllocateTrial(repayTrialBo, repaymentTrialReq);
        return buildRepayTrialResp(repayTrialBo, repaymentTrialResp);
    }

    @Override
    RepayTrialResp buildRepayTrialResp(RepayTrialBo repayTrialBo, RepaymentTrialResp repaymentTrialResp) {
        List<RepayTrialResp.StageRepayTrial> stageRepayTrialList = Lists.newArrayList();
        List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList = Lists.newArrayList();
        RepaySplitDetail repaySplitDetail = repaymentTrialResp.getRepaySplitDetails().get(0);

        repaySplitDetail.getRepayTrialOrderResps().stream().forEach(stageOrderItem -> {
            orderRepayTrialList.add(RepayTrialResp.OrderRepayTrial.builder().stageOrderNo(stageOrderItem.getStageOrderNo()).build());
            stageOrderItem.getRepayTrialPlanRespList().stream().forEach(stagePlanItem -> {
                        RepayTrialResp.StageRepayTrial stageRepayTrial = RepayTrialResp.StageRepayTrial
                                .builder()
                                .stageOrderNo(stageOrderItem.getStageOrderNo())
                                .stageNo(stagePlanItem.getStageNo())
                                .stagePlanNo(stagePlanItem.getStagePlanNo())
                                .build();
                        stageRepayTrialList.add(stageRepayTrial);
                    }
            );
        });

        Map<String, Map<String, RepayTrialPlanListComponentVo>> repayTrialPlanListComponentMap = null;
        if (repaymentTrialResp instanceof RepayTrialResult) {
            repayTrialPlanListComponentMap = ((RepayTrialResult) repaymentTrialResp).getRepayTrialPlanListComponentMap();
            Map<String, RepayTrialConfigsV2> repayTrialConfig = ((RepayTrialResult) repaymentTrialResp).getRepayTrialConfig();
            orderRepayTrialList.forEach(item -> {
                item.setRepayTrialConfig(repayTrialConfig.get(item.getStageOrderNo()));
            });
        }
        Map<String, RepayTrialPlanListComponentVo> repayTrialPlanListComponentVoMap = buildRepayTrialPlanListComponentMap(repayTrialBo.getSelectedCouponId(), repayTrialPlanListComponentMap);
        refreshOverPayAccount(repayTrialPlanListComponentVoMap, repayTrialBo.getOverPayAccount());

        return RepayTrialResp.builder()
                .repayTrialPlanListComponentMap(repayTrialPlanListComponentVoMap)
                .paymentTypeList(getPaymentTypeList(repayTrialBo, repaymentTrialResp.getRepaySplitDetails()))
                //.repayAmount(repaymentTrialResp.getRepayAmount())
                //调整为提前结清后的试算金额
                .totalAmount(repaymentTrialResp.getTotalAmount())
                .repayAmount(repaymentTrialResp.getRealTotalAmount())
                .planRepayTrialList(stageRepayTrialList)
                .orderRepayTrialList(orderRepayTrialList)
                .build();
    }

    private void refreshOverPayAccount(Map<String, RepayTrialPlanListComponentVo> repayTrialPlanListComponentVoMap, String overPayAccount) {
        if (MapUtils.isEmpty(repayTrialPlanListComponentVoMap) || StringUtils.isBlank(overPayAccount)) {
            return;
        }
        repayTrialPlanListComponentVoMap.values().stream()
                .map(RepayTrialPlanListComponentVo::getPaymentTypeList)
                .flatMap(Collection::stream)
                .filter(paymentType -> paymentType.getPayType() == PayType.OVER_PAY)
                .forEach(paymentType -> paymentType.setPaymentId(overPayAccount));
    }

    private Map<String, RepayTrialPlanListComponentVo> buildRepayTrialPlanListComponentMap(String selectedCouponId, Map<String, Map<String, RepayTrialPlanListComponentVo>> repayTrialPlanListComponentMap) {
        if (MapUtils.isEmpty(repayTrialPlanListComponentMap)) {
            return null;
        }
        if (selectedCouponId == null) {
            selectedCouponId = "";
        }
        return repayTrialPlanListComponentMap.get(selectedCouponId);
    }

    /**
     * 构建还款试算入参
     *
     * @param repayTrialBo repayTrialBo
     * @return RepaymentTrialReq
     */
    @Override
    RepaymentTrialReq buildRepaymentTrialReq(RepayTrialBo repayTrialBo) {
        RepaymentTrialReq repaymentTrialReq = new RepaymentTrialReq();
        repaymentTrialReq.setCoupon(convertCoupon(repayTrialBo.getCouponList()));
        repaymentTrialReq.setOverPayAmount(ObjectUtils.defaultIfNull(repayTrialBo.getOverPayAmount(), 0));
        repaymentTrialReq.setRepayDate(configs.getRepayDateMockConfig().get(repayTrialBo.getUid()) == null ? DateUtil.toDate(LocalDateTime.now()) : DateUtil.localDate2Date(DateUtil.toLocalDate(configs.getRepayDateMockConfig().get(repayTrialBo.getUid()))));
        repaymentTrialReq.setRepayAmount(repayTrialBo.getRepayAmount());
        repaymentTrialReq.setIsBill(RepayCategory.BILL == repayTrialBo.getRepayCategory());

        List<RepayTrialOrder> orders = buildRepayTrialOrders(repayTrialBo);
        repaymentTrialReq.setRepayTrialOrders(orders);

        return repaymentTrialReq;
    }


    /**
     * coupon 对象封装
     */
    private List<DiscountCoupon> convertCoupon(List<CouponWrapper> couponWrapperList) {
        List<DiscountCoupon> discountCouponList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(couponWrapperList)) {
            return discountCouponList;
        }
        couponWrapperList.forEach(item -> {
            DiscountCoupon discountCoupon = getCouponValue(item);
            discountCoupon.setCouponTypeEnum(item.getType());
            discountCoupon.setCouponId(item.getCouponId());
            discountCouponList.add(discountCoupon);
        });
        return discountCouponList;
    }

    private DiscountCoupon getCouponValue(CouponWrapper couponWrapper) {
        DiscountCoupon discountCoupon = new DiscountCoupon();
        if (CouponTypeEnum.REPAY_INTEREST_DISCOUNT == couponWrapper.getType()) {
            CouponWrapper.UseCondition useCondition = getUseConditions(couponWrapper);
            discountCoupon.setValue(useCondition.getDiscountRatioValue());
            discountCoupon.setLeftValue(useCondition.getRedeemAmtMaxLimit() * 100); // 转成分
        }
        if (CouponTypeEnum.REPAY_INTEREST == couponWrapper.getType()) {
            discountCoupon.setValue(couponWrapper.getValue() * 100); // 转成分
            discountCoupon.setLeftValue(couponWrapper.getValue() * 100); // 转成分
        }
        return discountCoupon;
    }

    private CouponWrapper.UseCondition getUseConditions(CouponWrapper couponWrapper) {
        String useConditions = couponWrapper.getUseConditions();
        if (StringUtils.isBlank(useConditions)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_COUPON_INFO_ERROR);
        }
        List<CouponWrapper.UseCondition> useConditionList = JSON.parseArray(useConditions, CouponWrapper.UseCondition.class);
        if (CollectionUtils.isEmpty(useConditionList)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_COUPON_INFO_ERROR);
        }
        return useConditionList.get(0);
    }

}
