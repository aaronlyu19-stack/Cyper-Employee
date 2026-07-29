package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.feecalculator.common.bo.IncomeOrderBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-06-08 14:09
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("还款冲销试算入参")
public class RepayReserveReq {

    @ApiModelProperty("冲销流水号")
    @NotNull(message = "冲销流水号不能为空")
    private String revokeBizOrderId;

    @ApiModelProperty("还款流水号")
    @NotNull(message = "还款流水号不能为空")
    private String extBizOrderId;

    @ApiModelProperty("还款金额")
    @NotNull(message = "还款金额不能为空")
    private Integer amount;

    @ApiModelProperty("还款明细")
    @NotEmpty(message = "还款明细不能为空")
    @Valid
    private List<IncomeOrderBo> incomeOrderTrialList;




}
