package cn.caijiajia.feecalculator.common.v4.bo;

import cn.caijiajia.feecalculator.common.constant.RepaySceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.RepayOutputBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.NegotiateRepaymentStagePlan;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class BaseRepayBizFlowContextV4 {

    @ApiModelProperty("bizflow执行流水号")
    protected String bizSerial;

    @ApiModelProperty("sparkling开始时间戳")
    protected long sparklingStartTime;

    @ApiModelProperty("还款日期")
    protected Date repayDate;

    @ApiModelProperty("还款金额")
    protected int repayAmount;

    @ApiModelProperty("初始还款金额")
    protected int initRepayAmount;

    @ApiModelProperty("还款数据（按还款场景分组）")
    protected Map<RepaySceneEnum, List<OrderInfoBo>> orderInfoMapByScene;

    @ApiModelProperty("试算单明细")
    protected List<TrialDeductBo> trialDeducts;
    @ApiModelProperty("初始化试算单明细")
    protected List<TrialDeductBo> initTrialDeducts;

    @ApiModelProperty("还款场景循环因子")
    protected int repaySceneIndex;

    /**
     * key:billNo，val:List<termId>
     */
    @ApiModelProperty("总还款订单分期信息")
    protected Map<String, List<String>> allRepayNoMap;

    @ApiModelProperty("原始协商还款信息")
    protected Map<String,List<NegotiateRepaymentStagePlan>> negatePlanMap;

    @ApiModelProperty("本次还款数据")
    protected List<OrderInfoBo> thisRepayOrders;

    @ApiModelProperty("本次还款场景")
    protected RepaySceneEnum thisRepaySceneEnum;

    //还款单入账分期详情
    protected Map<String, List<StagePlanInfoBo>> deductRepayPlan;

    // 账期制试算累计响应(单券多还款场景)
    protected RepaymentTrialRespV3 repaymentTrialRespV3;

    //sparkling出参
    protected RepayOutputBo repayOutputBo;

    /**
     * key:trialMode
     * val:
     * - SHUHE_TRIAL：强制走非回灌逻辑
     * - 众安分润订单常规情况为全回灌，但是线下还款且结清时允许数禾
     * - RECHARGE_TRIAL：强制走资方全回灌逻辑
     * - NORMAL：常规（默认值）
     */
    @ApiModelProperty("交易维度扩展字段")
    private JSONObject extraInfo;

}