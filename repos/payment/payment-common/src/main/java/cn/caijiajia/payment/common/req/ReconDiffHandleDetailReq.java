package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "对账差异处理请求")
public class ReconDiffHandleDetailReq {

    @ApiModelProperty(value = "渠道方交易金额")
    @NotNull(message = "渠道方交易金额")
    private Long channelAmount;

    @ApiModelProperty(value = "渠道方交易状态")
    @NotNull(message = "渠道方交易状态")
    private TransResultStatus channelStatus;

    @ApiModelProperty(value = "交易流水号")
    @NotBlank(message = "交易流水号")
    private String merchSerial;

    @ApiModelProperty(value = "交易渠道")
    @NotNull(message = "交易渠道")
    private ThirdPartyChannel thirdPartyChannel;

    @ApiModelProperty(value = "差异原因")
    @NotBlank(message = "差异原因")
    private String diffReason;
}
