package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

/**
 * Date:2018/12/13
 * Time:下午3:31
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

@ApiModel("支付中心之confirm或cancel接口请求参数")
public class ConfirmAndCancelPayReq {
    @ApiModelProperty(value = "业务流水号", required = true)
    @NotBlank(message = "业务流水号bizSerial不能为空")
    private String bizSerial;
}
