package cn.caijiajia.feecalculator.common.v3.bizflow.bo;

import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialVirtuallyReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialVirtuallyRespV3;
import io.swagger.annotations.ApiModelProperty;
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
public class OrderRepayBizFlowContext {
    private String logId;

    /**
     * 试算场景：试算 入账
     * @see cn.caijiajia.feecalculator.common.constant.TrialSceneEnum
     */
    @ApiModelProperty("试算场景")
    private String trialScene;

    //sparkling开始时间戳
    private long sparklingStartTime;

    //订单制入参
    private RepaymentTrialReqV3 repaymentTrialReqV3;

    //领域对象
    private BizFlowRepaymentTrialBo repaymentTrialBo;

    //还款单入账分期详情
    private Map<String, List<StagePlanInfoBo>> deductRepayPlan;

    //订单制试算响应
    private RepaymentTrialRespV3 repaymentTrialRespV3;

    //sparkling入参
    private RepayInputBo repayInputBo;

    //sparkling出参
    private RepayOutputBo repayOutputBo;

    //订单制虚拟还款试算
    private RepaymentTrialVirtuallyReqV3 virtuallyReqV3;
    private RepaymentTrialVirtuallyRespV3 virtuallyRespV3;
    //逾期分期,key为订单号
    Map<String, List<StagePlanInfoBo>> exceedPlanMap;

}
