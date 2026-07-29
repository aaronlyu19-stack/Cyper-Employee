package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 利率模版信息
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateTemplateInfo {

    @ApiModelProperty("还款方式下利率对客话术")
    private String repayWayRateMessage;

    @ApiModelProperty("金额位置利率对客话术")
    private String amountRateMessage;

    @ApiModelProperty("利率位置对客话术")
    private String rateMessage;

}
