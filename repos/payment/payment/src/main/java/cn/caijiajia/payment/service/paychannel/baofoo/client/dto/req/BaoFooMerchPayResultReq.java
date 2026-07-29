package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
@Data
public class BaoFooMerchPayResultReq {

    @NotBlank(message = "商户号 不能为空")
    private String merchantId;

    @NotBlank(message = "原始交易提交流水号「订单号」不能为空")
    private String originBizSerial;

    @NotNull(message = "交易发起时间 不能为空")
    private Date launchTime;
}
