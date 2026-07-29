package cn.caijiajia.feecalculator.common.v3.bizflow.bo;

import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.CouponRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2021-01-20 10:20
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillRepayBizFlowContext {
    //日志ID
    private String logId;

    //sparkling开始时间戳
    private long sparklingStartTime;

    // 账期制入参
    private BillRepaymentTrialReq repaymentTrialReqV3;

    //领域对象
    private BizFlowRepaymentTrialBo originalRepaymentTrialBo;

    private BizFlowRepaymentTrialBo repaymentTrialBo;

    //还款单入账分期详情
    private Map<String, List<StagePlanInfoBo>> deductRepayPlan;

    private Integer couponIndex;

    private RepayCoupon repayCoupon;

    //订单制试算响应
    private RepaymentTrialRespV3 repaymentTrialRespV3;

    //优惠券试算响应
    List<CouponRepaymentTrialResp> couponRepaymentTrialResps;

    //账期制试算响应
    private BillRepaymentTrialResp billRepaymentTrialResp;

    //sparkling入参
    private RepayInputBo repayInputBo;

    //sparkling出参
    private RepayOutputBo repayOutputBo;

}
