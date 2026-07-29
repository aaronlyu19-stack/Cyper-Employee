package cn.caijiajia.feecalculator.service.v4.stmt;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.CouponRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.common.v4.bo.StmtRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/4/10 7:51 PM
 */
@Component("stmt80000BuildCouponResp")
public class StmtRepayProcess80000BuildCouponResp extends BaseRepayTrialBizFlowProcess<StmtRepayBizFlowContextV4> {

    @Override
    protected ProcessResult process(ProcessContext<StmtRepayBizFlowContextV4> processContext, StmtRepayBizFlowContextV4 stmtContextV4) {
        BillRepaymentTrialResp billRepaymentTrialResp = ObjectUtils.defaultIfNull(stmtContextV4.getBillRepaymentTrialResp(), new BillRepaymentTrialResp());
        List<CouponRepaymentTrialResp> couponRepaymentTrialResps = ObjectUtils.defaultIfNull(billRepaymentTrialResp.getCouponRepaymentTrialResps(), Lists.newArrayList());

        // 试算阶段只返回本次还款提交分期的明细
        if (!TrialSceneEnum.INCOME.name().equals(stmtContextV4.getRepaymentTrialReqV3().getTrialScene())) {
            Map<String, List<String>> allRepayNoMap = stmtContextV4.getAllRepayNoMap();
            filterByInputPlan(allRepayNoMap, stmtContextV4.getRepaymentTrialRespV3());
        }
        CouponRepaymentTrialResp couponRepaymentTrialResp = CouponRepaymentTrialResp.builder()
                .coupon(stmtContextV4.getRepayCoupon())
                .repaymentTrialRespV3(stmtContextV4.getRepaymentTrialRespV3())
                .build();
        couponRepaymentTrialResps.add(couponRepaymentTrialResp);

        billRepaymentTrialResp.setCouponRepaymentTrialResps(couponRepaymentTrialResps);
        stmtContextV4.setBillRepaymentTrialResp(billRepaymentTrialResp);

        return createSuccessProcessResult();
    }
    private void filterByInputPlan(Map<String, List<String>> allRepayNoMap, RepaymentTrialRespV3 repaymentTrialRespV3) {
        // 试算阶段只返回本次还款提交分期的明细
        repaymentTrialRespV3.getRepaymentDetailByDeducts().forEach(repaymentDetail -> repaymentDetail.getRepaymentOrderInfos().forEach(incomeOrderTrialFeign -> {
            List<String> termIdLists = allRepayNoMap.get(incomeOrderTrialFeign.getBillNo());
            List<IncomePlanTrialFeign> incomePlanTrialFeigns = incomeOrderTrialFeign.getIncomePlanTrialList().stream().filter(incomePlanTrialFeign -> termIdLists.contains(incomePlanTrialFeign.getTermId())).collect(Collectors.toList());
            incomeOrderTrialFeign.setIncomePlanTrialList(incomePlanTrialFeigns);
        }));
        repaymentTrialRespV3.getOrderResultMap().values().forEach(orderResult -> {
            List<String> termIdLists = allRepayNoMap.get(orderResult.getOrderNo());
            List<RepaymentPlanResult> planResults = orderResult.getRepaymentPlanResults().stream()
                    .filter(repaymentPlanResult -> termIdLists.contains(repaymentPlanResult.getStagePlanNo())).collect(Collectors.toList());
            orderResult.setRepaymentPlanResults(planResults);
        });
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.STMT_80000_BUILD_COUPON_RESP.getDesc();
    }
}
