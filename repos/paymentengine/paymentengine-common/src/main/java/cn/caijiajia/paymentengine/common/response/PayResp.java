package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.enums.TransResultStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/12/13
 * Time:下午3:35
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

@ApiModel("支付中心接口响应参数")
public class PayResp {
    @ApiModelProperty("处理结果消息")
    private String message;

    @ApiModelProperty("支付结果")
    private TransResultStatus result;

    @ApiModelProperty("支付流水号")
    private String payId;

    @ApiModelProperty("支付渠道")
    private String payChannel;

}
