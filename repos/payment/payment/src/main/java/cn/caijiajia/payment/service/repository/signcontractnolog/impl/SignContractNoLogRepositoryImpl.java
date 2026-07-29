package cn.caijiajia.payment.service.repository.signcontractnolog.impl;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.repository.signcontractnolog.ISignContractNoLogRepository;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019-05-30
 */
@Service
public class SignContractNoLogRepositoryImpl implements ISignContractNoLogRepository {

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Override
    public boolean paymentTransSignContractSuccessful(String uid, String cardNo, ThirdPartyChannel channel) {
        if (StringUtils.isBlank(uid) || StringUtils.isBlank(cardNo) || channel == null) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.METHOD_INPUT_PARAM_NOT_EMPTY, "uid: " + uid + ", cardNo: " + cardNo + ", channel: " + channel);
        }

        Optional<PaymentTransInfo> signContractNoLog = paymentTransRepository.getSignContractNoLog(uid, cardNo, channel, TransResultStatus.SUCCESS);
        if (!signContractNoLog.isPresent()) {
            return false;
        }

        PaymentTransInfo paymentTransInfo = signContractNoLog.get();
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        PaymentTransInfo.SignContractNoLog payTransSignContractNoLog = extend.getSignContractNoLog();
        if (payTransSignContractNoLog == null
                || StringUtils.isBlank(payTransSignContractNoLog.getContractNo())) {
            return false;
        }

        return true;
    }
}
