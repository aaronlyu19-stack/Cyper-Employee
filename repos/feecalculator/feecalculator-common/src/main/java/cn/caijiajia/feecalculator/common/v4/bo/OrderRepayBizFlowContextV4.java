package cn.caijiajia.feecalculator.common.v4.bo;

import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import lombok.*;

/**
 * @author zhangxin
 * @date 2021-01-20 10:20
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRepayBizFlowContextV4 extends BaseRepayBizFlowContextV4 {

    //订单制入参
    RepaymentTrialReqV3 repaymentTrialReqV3;

}
