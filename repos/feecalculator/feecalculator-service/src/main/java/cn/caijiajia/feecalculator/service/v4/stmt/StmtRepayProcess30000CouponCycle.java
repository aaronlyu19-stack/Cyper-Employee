package cn.caijiajia.feecalculator.service.v4.stmt;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v4.bo.StmtRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:循环处理
 *
 * @author 1+7
 * @date 2024/4/8 5:50 PM
 */
@Component("stmt30000CouponCycle")
@Slf4j
public class StmtRepayProcess30000CouponCycle extends BaseRepayTrialBizFlowProcess<StmtRepayBizFlowContextV4> {
    @Autowired
    private OrderInfoService orderInfoService;
    @Override
    protected ProcessResult process(ProcessContext<StmtRepayBizFlowContextV4> processContext, StmtRepayBizFlowContextV4 billRepayBizFlowContextV4) {
        BillRepaymentTrialReq repaymentTrialReqV3  = billRepayBizFlowContextV4.getRepaymentTrialReqV3();

        List<RepayCoupon> coupons = repaymentTrialReqV3.getCoupons();
        Integer index = ObjectUtils.defaultIfNull(billRepayBizFlowContextV4.getCouponIndex(), 0);

        int couponSize = CollectionUtils.isNotEmpty(coupons) ? coupons.size() : 1;

        if (index < couponSize) {
            processContext.getFacts().put("haveNotTrialCoupon", Boolean.TRUE);
            if(CollectionUtils.isNotEmpty(coupons)) {
                billRepayBizFlowContextV4.setRepayCoupon(coupons.get(index));
            }
            billRepayBizFlowContextV4.setCouponIndex(index + 1);
            // 重置场景试算下标
            billRepayBizFlowContextV4.setRepaySceneIndex(0);
            // 重置分期原始值，以最原始数据换券重新试算

            List<OrderInfoBo> allOrderInfoBos = orderInfoService.transferOrderInfoList(billRepayBizFlowContextV4.getOrderInfoMapByScene());
            Map<String, List<StagePlanInfoBo>> initOrigStagePlansByBillNo = allOrderInfoBos.stream().collect(
                    Collectors.toMap(
                            OrderInfoBo::getOrderNo,
                            orderInfoBo -> BeanCopyUtil.listDepthCopy(orderInfoBo.getInitOriginalStagePlanList(),
                                    StagePlanInfoBo.class), (k1, k2) -> k1));
            // 不同还款模式新建订单对象，但使用同一套原始值
            billRepayBizFlowContextV4.getOrderInfoMapByScene().values().forEach(orderInfoBos -> orderInfoBos.forEach(
                    orderInfoBo -> {
                        orderInfoBo.setOriginalStagePlanList(initOrigStagePlansByBillNo.get(orderInfoBo.getOrderNo()));
                        orderInfoBo.setLastSettleDate(orderInfoBo.getInitLastSettleDate());
                    })
            );
            billRepayBizFlowContextV4.setRepaymentTrialRespV3(null);
            billRepayBizFlowContextV4.setRepayAmount(billRepayBizFlowContextV4.getInitRepayAmount());
            billRepayBizFlowContextV4.setTrialDeducts(BeanCopyUtil.listDepthCopy(billRepayBizFlowContextV4.getInitTrialDeducts(), TrialDeductBo.class));
        } else {
            processContext.getFacts().put("haveNotTrialCoupon", Boolean.FALSE);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.STMT_30000_COUPON_CYCLE.getDesc();
    }
}
