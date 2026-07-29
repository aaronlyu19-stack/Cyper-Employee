package cn.caijiajia.feecalculator.common.v3.bo;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-11-26 16:23
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("订单信息")
public class OrderBo {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("对客年化率")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("订单起息日")
    private Date firstInterestDate;

    @ApiModelProperty("总期数")
    private Integer totalStage;

    @ApiModelProperty("订单本金")
    private Integer principal;

    @ApiModelProperty("还款分期")
    private List<StagePlanBo> repayStagePlanList;

    @ApiModelProperty("还款相关计算规则,外部不传时内部查询")
    private OrderConfigsBo repayTrialOrderConfigs;

    @ApiModelProperty("订单原始分期计划")
    private List<StagePlanBo> originalStagePlanList;

    @ApiModelProperty("是否是提前结清")
    private EarlySettleTypeEnum earlySettleType;

    @ApiModelProperty("资方明细，入账试算时需传入")
    private List<BankStagePlan> bankRepayPlans;

    @ApiModelProperty("资方名称")
    private String bank;

    private String uid;

    @ApiModelProperty("实际应还金额")
    private Integer needRepayAmount;

}
