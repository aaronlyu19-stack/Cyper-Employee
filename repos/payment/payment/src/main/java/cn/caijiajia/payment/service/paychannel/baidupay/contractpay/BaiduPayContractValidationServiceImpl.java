package cn.caijiajia.payment.service.paychannel.baidupay.contractpay;

import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.validation.AbstractContractValidationService;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import org.springframework.stereotype.Service;

/**
 * DxmPayContractValidationServiceImpl
 *
 * @author kancy
 * @date 2020/12/3 15:15
 */
@Service
public class BaiduPayContractValidationServiceImpl extends AbstractContractValidationService implements IValidattion {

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
        return ValidationChannel.BAIDUFULLCARDPAY;
    }

    /**
     * 获取真实枚举渠道
     */
    @Override
    public ValidationChannel getRealChannel() {
        return ValidationChannel.BAIDUFULLCARDCONTRACTPAY;
    }

}
