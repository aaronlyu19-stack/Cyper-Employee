package cn.caijiajia.channelcore.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 还款试算请求
 *
 * @author admin
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("还款试算")
public class RepayTrialRequest {

    /**
     * 业务流水号
     */
    @ApiModelProperty("业务流水号")
    @NotBlank(message = "业务流水号")
    private String bizSerial;

    @ApiModelProperty("小贷uid")
    @NotBlank(message = "uid")
    private String uid;

    /**
     * 还款申请时间
     * 使用场景：算费计算利息会使用，拿该字段和分期还款日比较
     */
    @ApiModelProperty("还款申请时间")
    private Date repayApplyTime;

    @ApiModelProperty("订单信息")
    @NotEmpty(message = "订单信息")
    private List<RepayOrderInfo> repayOrderInfoList;

}
