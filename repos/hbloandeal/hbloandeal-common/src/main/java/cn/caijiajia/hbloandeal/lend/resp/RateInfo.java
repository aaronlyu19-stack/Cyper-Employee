package cn.caijiajia.hbloandeal.lend.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * @author gyk
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RateInfo {

    @ApiModelProperty("年化综合期费率")
    private String rate;

    @ApiModelProperty("年化费率下限")
    private String rateMin;

    @ApiModelProperty("年化费率上限")
    private String rateMax;

    @ApiModelProperty("费率规则话术")
    private String rule;

    @ApiModelProperty("介绍详情")
    private TryLendResp.ConfirmInfo dialog;

    @ApiModelProperty("年化综合期费率(删除线展示)")
    private String deletedRate;

    @ApiModelProperty("年化综合期费率(高亮展示)")
    private String realRate;

    @ApiModelProperty("服务端内部使用，前端无需关心")
    private String rateNumberStr;

    @ApiModelProperty("可使用权益场景下，当前次试算的利率")
    private String equityRate;


}
