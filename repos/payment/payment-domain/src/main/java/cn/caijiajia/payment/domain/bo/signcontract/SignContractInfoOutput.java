package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * 协议签约信息
 *
 * @date 2021-12-23 17:24
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SignContractInfoOutput {

    private String uid;

    private String name;

    private String cardNo;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 证件类型
     */
    private String certificateType;

    private String mobile;

    private ThirdPartyChannel thirdPartyChannelEnum;

    /**
     * 签约记录创建时间
     */
    private Date createdAt;

    /**
     * 签约记录更新时间
     */
    private Date finishAt;

    /**
     * 协议号
     */
    private String contractNo;

    /**
     * 协议号数据来源
     */
    private String shareFund;

    /**
     * 商户号
     */
    private String merchId;

    /**
     * 是否有效
     */
    private String needReSignFlag;

    /**
     * PaymentTransInfo to SignContractInfoBo
     *
     * @param paymentTransInfo
     * @return
     */
    public static SignContractInfoOutput mapToPaymentTransInfo2This(PaymentTransInfo paymentTransInfo) {
        SignContractInfoOutput signContractInfoOutput = new SignContractInfoOutput();

        signContractInfoOutput.setUid(paymentTransInfo.getUid());
        signContractInfoOutput.setCardNo(paymentTransInfo.getCardNo());
        signContractInfoOutput.setMobile(paymentTransInfo.getMobile());
        signContractInfoOutput.setCreatedAt(paymentTransInfo.getCreatedAt());
        signContractInfoOutput.setFinishAt(paymentTransInfo.getFinishAt());
        signContractInfoOutput.setThirdPartyChannelEnum(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()));
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        // 协议号
        signContractInfoOutput.setContractNo(signContractNoLog.getContractNo());
        signContractInfoOutput.setShareFund(signContractNoLog.getShareFund());
        signContractInfoOutput.setName(paymentTransInfo.getName());
        signContractInfoOutput.setCertificateType(paymentTransInfo.getCertificateType());
        signContractInfoOutput.setCertificateNo(paymentTransInfo.getCertificateNo());
        signContractInfoOutput.setMerchId(paymentTransInfo.getThirdPartyMerchId());

        return signContractInfoOutput;
    }

}
