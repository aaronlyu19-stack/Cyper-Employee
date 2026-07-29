package cn.caijiajia.payment.service.creditcardrepay;

import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInfoInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardResumeSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardPreSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardResumeSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardSignCardInfoOutput;

/**
 * @author liMingLiang
 * @date 2019-01-17
 */
public interface ICreditCardRepayService {

    CreditCardSignCardInfoOutput signCardInfoV2(CreditCardPreSignCardInfoInput input);

    CreditCardPreSignCardOutput preSignCardV2(CreditCardPreSignCardInput input);

    CreditCardResumeSignCardOutput resumeSignCardV2(CreditCardResumeSignCardInput input);

    CreditCardRepayOutput creditCardRepaySubmitV2(CreditCardRepayInput form);

    CreditCardRepayOutput creditCardRepayResultV2(String bizSerial);
}
