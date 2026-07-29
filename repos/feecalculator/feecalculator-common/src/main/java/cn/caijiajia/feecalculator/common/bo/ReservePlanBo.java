package cn.caijiajia.feecalculator.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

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
@ApiModel("还款冲销分期信息")
public class ReservePlanBo {

    @ApiModelProperty("期供流水号")
    private String termId;

    @ApiModelProperty("账期")
    private String stmtNo;

    /**
     * @see cn.caijiajia.productconfig.common.constant.ComponentsEnum
     */
    @ApiModelProperty("还款冲销分期成分明细")
    Map<String, RepayReserveAmountInfoBo> adjustAmountInfoMap;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.SubComponentsEnum
     */
    @ApiModelProperty("还款冲销分期子成分明细")
    Map<String, RepayReserveAmountInfoBo> subAdjustAmountInfoMap;
}
