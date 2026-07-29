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
public class InstantPayResultInnerReq {

    @NotBlank(message = "merchantId 不能为空")
    @JSONField(name = "oid_partner")
    private String merchantId;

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

    @Builder.Default
    @NotBlank(message = "apiVersion 不能为空")
    @JSONField(name = "api_version")
    private String apiVersion = "1.0";
}
