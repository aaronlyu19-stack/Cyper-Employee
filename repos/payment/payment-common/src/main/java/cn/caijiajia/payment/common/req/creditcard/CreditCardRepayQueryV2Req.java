package cn.caijiajia.payment.common.req.creditcard;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@JsonAutoDetect
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreditCardRepayQueryV2Req {

    @NotBlank(message = "bizSerial 不能为空")
    @ApiModelProperty("业务流水号")
    private String bizSerial;
}
