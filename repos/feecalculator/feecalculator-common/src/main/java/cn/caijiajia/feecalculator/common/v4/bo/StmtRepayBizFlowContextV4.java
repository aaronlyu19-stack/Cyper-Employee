package cn.caijiajia.feecalculator.common.v4.bo;

import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StmtRepayBizFlowContextV4 extends BaseRepayBizFlowContextV4{

    // 账期制入参
    private BillRepaymentTrialReq repaymentTrialReqV3;

    @ApiModelProperty("还款优惠券循环因子")
    private Integer couponIndex;

    @ApiModelProperty("本次试算使用优惠券")
    private RepayCoupon repayCoupon;

    //账期制试算响应（多券多还款场景）
    private BillRepaymentTrialResp billRepaymentTrialResp;

}