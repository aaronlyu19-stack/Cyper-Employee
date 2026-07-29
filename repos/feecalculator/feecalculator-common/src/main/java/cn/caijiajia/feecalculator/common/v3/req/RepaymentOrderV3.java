package cn.caijiajia.feecalculator.common.v3.req;

import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-11-26 16:23
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel("订单信息")
public class RepaymentOrderV3 {

    @ApiModelProperty("订单号")
    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @ApiModelProperty("uid")
    @NotNull(message = "uid不能为空")
    private String uid;

    /**
     * 还款场景下订单扩展信息，入账时需要
     */
    @ApiModelProperty("订单扩展信息")
    private Map<String, OrderExtInfoByScene> repaySceneExtInfoMap;

    /**
     * 后续废弃，改用字段：repaySceneExtInfoMap
     * HOLD：资方hold账标识，只要订单曾经hold过账，标记就会一直记成存在
     */
    @Deprecated
    @ApiModelProperty("hold账标识")
    private String fundTag;

    /**
     * 如有已结清的分期，报错
     */
    @ApiModelProperty("还款分期")
    @NotEmpty(message = "还款分期不能为空")
    @Valid
    private List<RepaymentStagePlanV3> repayStagePlanList;

    /**
     * 后续废弃，改用字段：repaySceneExtInfoMap
     */
    @ApiModelProperty("资方明细，入账试算时需传入")
    @Valid
    @Deprecated
    private List<BankStagePlan> bankRepayPlans;

    @ApiModelProperty("优惠不追回：默认追回")
    private Boolean coupNoRecovery;

}
