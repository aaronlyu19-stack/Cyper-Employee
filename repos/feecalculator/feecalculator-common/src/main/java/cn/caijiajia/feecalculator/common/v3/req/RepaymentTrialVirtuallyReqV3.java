package cn.caijiajia.feecalculator.common.v3.req;

import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 电销还款试算
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel("还款试算请求参数")
public class RepaymentTrialVirtuallyReqV3 {

    @ApiModelProperty("还款日期")
    @NotNull(message = "还款日期不能为空")
    private Date repayDate;

    @ApiModelProperty("试算类型，byAmount：根据传入的还款金额计算，byOrder:根据分期计划试算，上游不用关心还款金额")
    @NotNull(message = "试算类型不能为空")
    private TrialTypeEnum trialType;

    @ApiModelProperty("还款金额,byAmount必传")
    private Integer repayAmount;

    @ApiModelProperty("订单信息")
    @NotEmpty(message = "订单信息不能为空")
    @Valid
    private List<RepaymentOrderVirtuallyV3> orderList;

    /**
     * 对象为OrderConfigsBo
     * @see cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo
     */
    @ApiModelProperty("订单还款相关配置，入账试算时需传入，未传入时内部查询")
    private JSONObject repayTrialConfigsMap;

}
