package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 利率配置
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateConfigBo {

    @ApiModelProperty("还款方式下利率对客话术")
    private String repayWayRate;

    @ApiModelProperty("还款方式下利率默认对客话术")
    private String repayWayRateDefault;

    @ApiModelProperty("金额位置利率对客话术")
    private String amountRate;

    @ApiModelProperty("金额位置利率默认对客话术")
    private String amountRateDefault;

    @ApiModelProperty("利率位置对客话术")
    private String rate;

    @ApiModelProperty("利率位置默认对客话术")
    private String rateDefault;

    @ApiModelProperty("介绍详情")
    private TryLendResp.ConfirmInfo dialog;

    @ApiModelProperty("利率位置扩展字段-竞品优化需求改造点")
    private LendRateExtendConfigBo lendRateExtendConfigBo;

    @ApiModelProperty("放款主体key")
    private String bankKey;

    @ApiModelProperty("放款主体name")
    private String bankName;
}
