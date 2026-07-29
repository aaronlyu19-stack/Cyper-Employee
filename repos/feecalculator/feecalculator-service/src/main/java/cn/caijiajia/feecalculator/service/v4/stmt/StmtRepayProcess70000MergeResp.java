package cn.caijiajia.feecalculator.service.v4.stmt;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.common.v4.bo.StmtRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.RepayRespDealService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.DeductService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepayTrialBizFlowP10005Service;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/4/10 5:37 PM
 */
@Component("stmt70000MergeResp")
public class StmtRepayProcess70000MergeResp extends BaseRepayTrialBizFlowProcess<StmtRepayBizFlowContextV4> {

    @Autowired
    private DeductService deductService;
    @Autowired
    private RepayRespDealService repayRespDealService;

    @Override
    protected ProcessResult process(ProcessContext<StmtRepayBizFlowContextV4> contextV4ProcessContext, StmtRepayBizFlowContextV4 stmtContextV4) {
        //原始订单
        Map<String, OrderInfoBo> originalOrderMap = stmtContextV4.getThisRepayOrders()
                .stream().collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity()));

        // 还款入账明细处理
        List<RepaymentDetailByDeduct> thisRepaymentDetails = deductService.buildRepaymentDetail(stmtContextV4.getTrialDeducts(), stmtContextV4.getDeductRepayPlan(), originalOrderMap);
        // 入账结果处理
        Map<String, RepaymentOrderResult> thisOrderResultMap = repayRespDealService.getOrderResult(thisRepaymentDetails
                , stmtContextV4.getThisRepayOrders(), stmtContextV4.getRepayCoupon(), stmtContextV4.getRepayDate(),stmtContextV4.getThisRepaySceneEnum());

        //新息费券 - 返现兜底逻辑
        repayRespDealService.planRebateCoupDeal(thisOrderResultMap, thisRepaymentDetails, originalOrderMap, stmtContextV4.getRepayDate());
        // 入账明细赋值结息时间、还款模式字段
        RepayTrialBizFlowP10005Service.setRepayModelAndSettleFeeDate(thisRepaymentDetails, thisOrderResultMap);
        // 本次试算结果和历史结果合并
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayRespDealService.mergeResp(stmtContextV4.getRepaymentTrialRespV3(),
                stmtContextV4.getThisRepayOrders(), thisRepaymentDetails, thisOrderResultMap, stmtContextV4.getTrialDeducts());
        // 优惠券结果处理
        mergeCouponResult(stmtContextV4.getRepaymentTrialReqV3().getCoupons(), stmtContextV4.getRepayCoupon(), thisRepaymentDetails);
        stmtContextV4.setRepaymentTrialRespV3(repaymentTrialRespV3);
        return createSuccessProcessResult();
    }

    private void mergeCouponResult(List<RepayCoupon> coupons, RepayCoupon repayCoupon, List<RepaymentDetailByDeduct> thisRepaymentDetails) {
        if (CollectionUtils.isEmpty(coupons) || repayCoupon == null || CouponTypeEnum.NONE == repayCoupon.getCouponType()) {
            return;
        }
        coupons.stream().filter(coupon -> CouponTypeEnum.NONE != coupon.getCouponType() && coupon.getCouponId().equals(repayCoupon.getCouponId())).forEach(coupon -> {
            int usedCouponAmt = thisRepaymentDetails.stream().mapToInt(RepaymentDetailByDeduct::getCouponUseAmount).sum();
            coupon.setLeftValue(coupon.getLeftValue() - usedCouponAmt);
        });
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.STMT_70000_MERGE_RESP.getDesc();
    }
}
