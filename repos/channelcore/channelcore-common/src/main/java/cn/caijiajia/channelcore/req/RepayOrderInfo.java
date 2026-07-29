package cn.caijiajia.channelcore.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/14.
 */
@ApiModel("还款订单")
@Getter
@Setter
public class RepayOrderInfo {

    /**
     * 小贷订单号
     */
    @ApiModelProperty("小贷订单号")
    @NotBlank(message = "小贷订单号")
    private String orderNo;

    /**
     * 提交分期
     */
    @Valid
    @ApiModelProperty("提交分期-期次")
    @NotEmpty(message = "分期信息")
    private List<RepayStagePlanInfo> repayStagePlanInfoList;

}
