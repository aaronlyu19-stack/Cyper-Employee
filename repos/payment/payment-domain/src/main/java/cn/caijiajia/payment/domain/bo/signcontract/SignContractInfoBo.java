package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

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
public class SignContractInfoBo {

    private String orderNo;

    private String uid;

    private String cardNo;

    private String mobile;

    private ValidationChannel signContractChannelEnum;

    /**
     * 签约记录创建时间
     */
    private Date createdAt;

    /**
     * 协议号
     */
    private String contractNo;

    /**
     * 交易渠道,渠道编码
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 外部交互流水号
     */
    private String thirdPartyMerchSerial;

    /**
     * 外部交互商户号
     */
    private String thirdPartyMerchId;

    /**
     * 扩展参数
     */
    private PaymentTransInfo.SignContractNoLog signContractNoLog;

    // 连连渠道用户user_id,由连连返回
    private String thirdPartySerial;

    /**
     * 协议签约扩张信息
     */
    private String extend;

    /**
     * 是否需要重新签约
     */
    private Boolean needReSignFlag = false;

    /**
     * PaymentTransInfo to SignContractInfoBo
     *
     * @param paymentTransInfo
     * @return
     */
    public static SignContractInfoBo mapToPaymentTransInfo2This(PaymentTransInfo paymentTransInfo) {
        SignContractInfoBo signContractInfoBo = new SignContractInfoBo();

        signContractInfoBo.setOrderNo(paymentTransInfo.getOrderNo());
        signContractInfoBo.setUid(paymentTransInfo.getUid());
        signContractInfoBo.setCardNo(paymentTransInfo.getCardNo());
        signContractInfoBo.setMobile(paymentTransInfo.getMobile());
        signContractInfoBo.setCreatedAt(paymentTransInfo.getCreatedAt());

        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        // 协议号
        signContractInfoBo.setContractNo(signContractNoLog.getContractNo());
        // 重新签约
        signContractInfoBo.setNeedReSignFlag(signContractNoLog.getNeedReSignFlag());
        signContractInfoBo.setExtend(signContractNoLog.getExtend());

        if (!StringUtils.isBlank(paymentTransInfo.getThirdPartyChannel())) {
            signContractInfoBo.setThirdPartyChannel(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()));
        }
        signContractInfoBo.setThirdPartyMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        signContractInfoBo.setThirdPartyMerchId(paymentTransInfo.getThirdPartyMerchId());
        signContractInfoBo.setSignContractNoLog(signContractNoLog);
        signContractInfoBo.setThirdPartySerial(paymentTransInfo.getThirdPartySerial());
        return signContractInfoBo;
    }

}
