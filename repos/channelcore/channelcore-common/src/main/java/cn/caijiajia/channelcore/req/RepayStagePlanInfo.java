package cn.caijiajia.channelcore.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 还款订单分期信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@ApiModel("还款订单分期信息")
@Getter
@Setter
public class RepayStagePlanInfo {

    /**
     * 期次
     */
    @ApiModelProperty("提交分期-期次")
    @NotNull(message = "期次不能为空")
    private Integer stageNo;

    /**
     * 分期号
     */
    @ApiModelProperty("分期号")
    private String stagePlanNo;

    /**
     * 还款金额
     */
    @ApiModelProperty("还款金额")
    private Integer amount;
}
