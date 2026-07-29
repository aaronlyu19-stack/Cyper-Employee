package cn.caijiajia.payment.common.req.corporatemerchpay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-05-08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CorporateMerchPaySubmitReq {

    @NotBlank(message = "bizSerial 不能为空")
    @ApiModelProperty("业务流水号，外部传人")
    private String bizSerial;

    @NotBlank(message = "bizCode 不能为空")
    @ApiModelProperty("交易业务码")
    private String bizCode;

    @NotNull(message = "金额不能为空")
    @Positive(message = "金额必须大于0")
    @ApiModelProperty("交易金额，单位分")
    private Long amount;

    @NotBlank(message = "requestSource 不能为空")
    @ApiModelProperty("请求来源")
    private String requestSource;

    @ApiModelProperty("交易扩展信息，内容需与payment约定")
    private Map<String, String> extend;

    /**
     * 交易渠道来源
     */
    private String transactionChannelSource;

}
