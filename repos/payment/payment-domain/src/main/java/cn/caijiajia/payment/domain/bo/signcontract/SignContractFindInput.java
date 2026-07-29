package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

/**
 * 同步签约状态
 *
 * @date 2021-09-29 15:24
 */
@Setter
@Getter
public class SignContractFindInput {

    /**
     * 商户号
     */
    private String merchId;

    /**
     * 渠道编码
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 证件号
     */
    private String certificateNo;

    /**
     * 证件类型，默认身份证
     */
    private CertificateType certificateType = CertificateType.ID_CARD;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 手机号
     */
    private String mobile;

}
