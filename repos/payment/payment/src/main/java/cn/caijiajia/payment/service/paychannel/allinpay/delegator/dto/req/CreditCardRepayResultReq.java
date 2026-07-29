package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-11-22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditCardRepayResultReq {

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotNull(message = "launchTime 不能为空")
    private Date launchTime;
}
