package cn.caijiajia.feecalculator.common.v3.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * 资方明细成分金额
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BankComponentAmount {

    @ApiModelProperty("应还金额")
    private Integer amount;

    @ApiModelProperty("剩余金额")
    private Integer leftAmount;

    @ApiModelProperty("还款金额")
    @NotNull(message = "repayAmount不能为空")
    private Integer repayAmount;

}
