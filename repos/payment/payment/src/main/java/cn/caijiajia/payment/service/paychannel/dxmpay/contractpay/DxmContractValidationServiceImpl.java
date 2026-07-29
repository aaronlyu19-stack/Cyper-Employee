package cn.caijiajia.payment.service.paychannel.dxmpay.contractpay;

import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.validation.AbstractContractValidationService;
import cn.caijiajia.payment.service.validation.IValidattion;
import org.springframework.stereotype.Service;

/**
 * DxmContractValidationServiceImpl
 */
@Service
public class DxmContractValidationServiceImpl extends AbstractContractValidationService implements IValidattion {

    @Override
    public ValidationResult preContractValidationCardV2(CardValidationRequestForm form, PaymentTransInfo paymentTransBo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ValidationResult resumeContractValidationCardV2(CardValidationRequestForm form, PaymentTransInfo paymentTransBo) {
        throw new UnsupportedOperationException();
    }

    /**
     * 获取逻辑上的枚举渠道
     *
     * @return
     */
    @Override
    public ValidationChannel getChannel() {
        return ValidationChannel.DXMPAY;
    }

    /**
     * 获取真实枚举渠道
     */
    @Override
    public ValidationChannel getRealChannel() {
        return ValidationChannel.DXMCONTRACTPAY;
    }

}
