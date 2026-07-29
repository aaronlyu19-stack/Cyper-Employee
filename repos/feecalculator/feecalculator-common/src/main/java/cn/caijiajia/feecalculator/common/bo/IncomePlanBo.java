package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.feecalculator.common.resp.repay.RepayAmountInfoBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-06-08 14:53
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("还款分期信息")
public class IncomePlanBo {

    @ApiModelProperty("期供流水号")
    @NotNull(message = "期供流水号不能为空")
    private String termId;

    @ApiModelProperty("账期")
    private String stmtNo;

    @ApiModelProperty("分期还款金额")
    @NotNull(message = "分期还款金额不能为空")
    private Integer repayAmount;

    /**
     * @see cn.caijiajia.productconfig.common.constant.ComponentsEnum
     */
    @ApiModelProperty("还款分期明细,key为ComponentsEnum枚举")
    @NotEmpty(message = "还款分期明细不能为空")
    @Valid
    Map<String, RepayAmountInfoBo> repayAmountInfoMap;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.SubComponentsEnum
     */
    @ApiModelProperty("还款分期子成分明细,key为SubComponentsEnum枚举")
    @Valid
    Map<String, RepayAmountInfoBo> subRepayAmountInfoMap;


}
