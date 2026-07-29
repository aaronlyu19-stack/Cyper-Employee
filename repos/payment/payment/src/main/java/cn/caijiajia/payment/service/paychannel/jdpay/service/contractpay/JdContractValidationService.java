package cn.caijiajia.payment.service.paychannel.jdpay.service.contractpay;

import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.validation.AbstractContractValidationService;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import org.springframework.stereotype.Service;

/**
 *  中金协议签约
 */
@Service
public class JdContractValidationService extends AbstractContractValidationService implements IValidattion {

    @Override
    public ValidationResult preContractValidationCardV2(CardValidationRequestForm form, PaymentTransInfo paymentTransBo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ValidationResult resumeContractValidationCardV2(CardValidationRequestForm form, PaymentTransInfo paymentTransBo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ValidationChannel getChannel() {
        return ValidationChannel.JDPAY;
    }

    @Override
    public ValidationChannel getRealChannel() {
        return ValidationChannel.JDCONTRACTPAY;
    }

}
