package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-08-06 11:12
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrailOrderInfo {

    @NotBlank
    @ApiModelProperty("订单号")
    private String orderNo;

    @NotBlank
    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("期数")
    private Integer stageNo;
}
