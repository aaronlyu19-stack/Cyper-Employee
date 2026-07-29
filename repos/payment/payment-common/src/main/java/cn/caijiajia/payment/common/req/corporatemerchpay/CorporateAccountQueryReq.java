package cn.caijiajia.payment.common.req.corporatemerchpay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019-05-08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CorporateAccountQueryReq {

    @NotBlank(message = "bizSerial 不能为空")
    @ApiModelProperty("业务流水号，外部传人")
    private String bizSerial;

    @NotBlank(message = "bizCode 不能为空")
    @ApiModelProperty("交易业务码")
    private String bizCode;

    @NotBlank(message = "requestSource 不能为空")
    @ApiModelProperty("请求来源")
    private String requestSource;
}
