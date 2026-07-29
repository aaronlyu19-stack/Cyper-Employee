package cn.caijiajia.payment.service.creditcardrepay.service;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.repository.signlog.ISignLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019/11/21
 */
@Service
public class CreditRepayGuardService {

    @Autowired
    private ISignLogRepository signLogRepository;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    public Boolean signLogSuccessful(String uid, String cardNo, CreditCardPayChannel channel) {
        Optional<PaymentTransInfo> paymentTransBoOpt = paymentTransRepository.getSignLogCardInfo(uid, cardNo, channel, TransResultStatus.SUCCESS);

        return paymentTransBoOpt.isPresent();
    }
}
