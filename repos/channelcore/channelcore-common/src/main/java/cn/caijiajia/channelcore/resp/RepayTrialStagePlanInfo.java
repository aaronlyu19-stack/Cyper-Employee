package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/14.
 */
@ApiModel("还款分期")
@Getter
@Setter
public class RepayTrialStagePlanInfo {

    @ApiModelProperty("期数")
    private Integer stageNo;

    /**
     * 分期号
     */
    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("本次还款总金额")
    private Integer repayAmount;

    @ApiModelProperty("本次还款本金")
    private Integer repayPrinciple;

    @ApiModelProperty("本次还款利息")
    private Integer repayInterest;

    @ApiModelProperty("应还本金")
    private Integer principle;

    @ApiModelProperty("应还利息")
    private Integer interest;
}
