package cn.caijiajia.payment.service.creditcardrepay.channel.impl.common.util;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardPreSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.common.UserRegisterOutput;

/**
 * @author liMingLiang
 * @date 2019/12/4
 */
public class CreditRepayChannelDtoBuilder {

    private CreditRepayChannelDtoBuilder() {
    }


    public static UserRegisterOutput buildUserRegisterOutput(TransResultStatus status, String memberId, String respCode, String respMsg) {
        UserRegisterOutput output = new UserRegisterOutput();
        output.setStatus(status);
        output.setChannelUserId(memberId);
        output.setRespCode(respCode);
        output.setRespMsg(respMsg);
        return output;
    }

    public static CreditCardPreSignCardOutput buildCommonCreditCardPreBindCardOutput(TransResultStatus status, String respCode, String respMsg, String seqNo, Boolean verifyVcode) {
        CreditCardPreSignCardOutput output = new CreditCardPreSignCardOutput();
        output.setStatus(status);
        output.setRespCode(respCode);
        output.setRespMsg(respMsg);
        output.setSeqNo(seqNo);
        output.setVerifyVcode(verifyVcode);
        return output;
    }

}
