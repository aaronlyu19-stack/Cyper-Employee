package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-05-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractUserPayResultReq {

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    /**
     * 业务编码
     */
    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    /**
     * 业务流水号，必须与交易流水号相同
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 订单创建时间
     */
    @NotNull(message = "launchTime 不能为空")
    private Date launchTime;
}
