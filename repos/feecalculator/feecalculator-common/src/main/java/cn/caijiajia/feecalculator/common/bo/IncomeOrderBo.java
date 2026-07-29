package cn.caijiajia.feecalculator.common.bo;

import cn.sunline.feignclient.model.tfc.IncomeNegotiatePlanTrialFeign;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-06-08 14:38
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("还款冲销订单信息")
public class IncomeOrderBo {

    @ApiModelProperty("借据号")
    @NotNull(message = "借据号不能为空")
    private String billNo;

    @ApiModelProperty("账期")
    private String stmtNo;

    @ApiModelProperty("订单总还款金额")
    @NotNull(message = "订单总还款金额不能为空")
    private Integer repayAmount;

    @ApiModelProperty("还款分期明细")
    @NotEmpty(message = "订单总还款金额不能为空")
    @Valid
    private List<IncomePlanBo> incomePlanTrialList;

    /**
     * 协商还款入账分期明细
     */
    @ApiModelProperty("协商还款入账分期明细")
    @Valid
    private List<IncomeNegotiatePlanTrialFeign> incomeNegotiatePlanTrialList;



}
