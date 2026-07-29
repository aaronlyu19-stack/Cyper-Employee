package cn.caijiajia.feecalculator.common.v3.bizflow.bo;

import cn.caijiajia.feecalculator.common.constant.TrialSubTypeEnum;
import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.bo.OverPay;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-11-20 15:02
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("还款试算请求参数")
public class BizFlowRepaymentTrialBo {

    @ApiModelProperty("还款日期")
    private Date repayDate;

    @ApiModelProperty("试算类型，byAmount：根据传入的还款金额计算，byOrder:根据分期计划试算，上游不用关心还款金额")
    private TrialTypeEnum trialType;

    @ApiModelProperty("uid")
    private String uid;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.TrialSceneEnum
     */
    @ApiModelProperty("试算场景")
    private String trialScene;

    @ApiModelProperty("试算单明细,仅入账试算时传入")
    private List<TrialDeductBo> trialDeducts;

    @ApiModelProperty("还款金额,byAmount必传")
    private Integer repayAmount;

    @ApiModelProperty("溢缴款金额")
    private OverPay overPay;

    @ApiModelProperty("优惠券信息")
    private List<RepayCoupon> coupons;

    @ApiModelProperty("订单信息")
    private List<OrderInfoBo> orderList;

    @ApiModelProperty("订单还款相关配置，入账试算时需传入，未传入时内部查询")
    private Map<String, OrderConfigsBo> repayTrialConfigsMap;

    @ApiModelProperty("交易维度扩展字段")
    private Map<String, String> extraInfo;

    /**
     * 还款试算子类型
     * ORDER:添加所有分期
     * PLAN: 不另外添加分期
     */
    @ApiModelProperty("还款试算子类型")
    private String trialSubType;

}
