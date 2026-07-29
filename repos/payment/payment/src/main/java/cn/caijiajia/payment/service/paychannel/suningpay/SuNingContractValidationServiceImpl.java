package cn.caijiajia.payment.service.paychannel.suningpay;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.validation.AbstractContractValidationService;
import cn.caijiajia.payment.service.validation.IValidattion;

/**
 * SuNingContractValidationServiceImpl
 * 苏宁协议绑卡校验实现
 *
 * @author Chongming Zhou
 */
@Slf4j
@Component
public class SuNingContractValidationServiceImpl extends AbstractContractValidationService implements IValidattion {

    @Override
    public ValidationResult preContractValidationCardV2(CardValidationRequestForm form,
                                                        PaymentTransInfo paymentTransBo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ValidationResult resumeContractValidationCardV2(CardValidationRequestForm form,
                                                           PaymentTransInfo paymentTransBo) {
        throw new UnsupportedOperationException();
    }

    /**
     * 获取逻辑上的枚举渠道
     *
     * @return 渠道编码
     */
    @Override
    public ValidationChannel getChannel() {
        return ValidationChannel.SUNINGPAY;
    }

    /**
     * 获取真实枚举渠道
     */
    @Override
    public ValidationChannel getRealChannel() {
        return ValidationChannel.SUNINGCONTRACTPAY;
    }

}
