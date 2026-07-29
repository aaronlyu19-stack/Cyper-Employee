package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.enums.CertificateType;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 代付交易信息
 */
@Setter
@Getter
public class MerchPayUserInfo {

    @NotBlank(message = "uid不能为空")
    private String uid;

    @NotBlank(message = "name不能为空")
    private String name;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 证件类型
     */
    private CertificateType certificateType = CertificateType.ID_CARD;
}
