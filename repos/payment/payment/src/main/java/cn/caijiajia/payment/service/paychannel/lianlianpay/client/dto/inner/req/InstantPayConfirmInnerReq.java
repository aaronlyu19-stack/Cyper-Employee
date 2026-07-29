package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstantPayConfirmInnerReq {

    @NotBlank(message = "merchantId 不能为空")
    @JSONField(name = "oid_partner")
    private String merchantId;

    @Builder.Default
    @NotBlank(message = "apiVersion 不能为空")
    @JSONField(name = "api_version")
    private String apiVersion = "1.0";

    /**
     * 签名
     */
    @JSONField(name = "sign")
    private String sign;

    @Builder.Default
    @NotBlank(message = "signType 不能为空")
    @JSONField(name = "sign_type")
    private String signType = "RSA";

    @NotBlank(message = "bizSerial 不能为空")
    @JSONField(name = "no_order")
    private String bizSerial;

    /**
     * 付款申请API返回的确认码
     */
    @NotBlank(message = "confirmCode 不能为空")
    @JSONField(name = "confirm_code")
    private String confirmCode;

    /**
     * 接收异步通知的线上地址。连连支付支付平台在商户打款成功后通知商户服务端的地址。
     */
    @Builder.Default
    @NotBlank(message = "notifyUrl 不能为空")
    @JSONField(name = "notify_url")
    private String notifyUrl = "abcd";
}
