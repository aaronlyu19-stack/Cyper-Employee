package cn.caijiajia.payment.service.creditcardrepay.channel;

import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInfoInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardResumeSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardPreSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardResumeSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardSignCardInfoOutput;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;

/**
 * @author chencheng
 * @date 2017/10/20
 */
public interface ICreditCardRepay {

    CreditCardSignCardInfoOutput signCardInfoV2(CreditCardPreSignCardInfoInput input);

    CreditCardPreSignCardOutput preBindCardV2(CreditCardPreSignCardInput input);

    CreditCardResumeSignCardOutput resumeBindCardV2(CreditCardResumeSignCardInput input);

    CreditCardRepayOutput creditCardRepaySubmitV2(CreditCardRepayInput input, CreditCardRepayTransLogInfo transLogInfo, String transLogId);

    CreditCardRepayOutput creditCardRepayResult(CreditCardRepayTransLogInfo info);

    void assembleTransLogAdditional(CreditCardRepayInput input, CreditCardRepayTransLogInfo transLogInfo);
}
