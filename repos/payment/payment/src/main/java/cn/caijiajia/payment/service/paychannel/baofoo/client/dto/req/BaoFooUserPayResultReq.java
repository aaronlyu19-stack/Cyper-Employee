package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/9/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaoFooUserPayResultReq {

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotBlank(message = "originBizSerial 不能为空")
    private String originBizSerial;

    @NotNull(message = "launchTime 不能为空")
    private Date launchTime;
}
