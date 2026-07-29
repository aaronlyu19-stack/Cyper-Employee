package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SignContractResultBo {

    /**
     * 协议签约号，根据场景选填
     * 场景：协议号由hb生成，必填
     */
    private String contractNo;

    /**
     * 结果
     */
    private TransResultStatus transResultStatusEnum;

    private String message;

    private String code;

    private Integer hbCode;

    /**
     * 三方流水号
     */
    private String thirdPartySerial;

    /**
     * paymentTransInfo to SignContractResultBo
     * @param paymentTransInfo
     * @return
     */
    public static SignContractResultBo buildPaymentTransInfoMapToThis(PaymentTransInfo paymentTransInfo) {
        SignContractResultBo signContractResultBo = new SignContractResultBo();
        signContractResultBo.setTransResultStatusEnum(TransResultStatus.valueOf(paymentTransInfo.getResult()));
        signContractResultBo.setMessage(paymentTransInfo.getThirdPartyMessage());
        signContractResultBo.setCode(paymentTransInfo.getThirdPartyCode());
        signContractResultBo.setHbCode(paymentTransInfo.getHbCode());
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        if (!Objects.isNull(extend.getSignContractNoLog())) {
            PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
            signContractResultBo.setContractNo(signContractNoLog.getContractNo());
        }
        return signContractResultBo;
    }

}
