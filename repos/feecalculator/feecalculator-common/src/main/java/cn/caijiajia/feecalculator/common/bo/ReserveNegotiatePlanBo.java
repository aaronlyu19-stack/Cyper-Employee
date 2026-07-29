package cn.caijiajia.feecalculator.common.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-06-12 14:21
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("协商还款分期还款冲销分期信息")
public class ReserveNegotiatePlanBo {

    @ApiModelProperty("期供号")
    private Integer termNo;

    @ApiModelProperty("还款冲销金额")
    private Integer reverseRepayAmt;

    @ApiModelProperty("分期应还总金额（应还)")
    private Integer amount;

    @ApiModelProperty("分期剩余应还金额")
    private Integer leftAmount;

}
