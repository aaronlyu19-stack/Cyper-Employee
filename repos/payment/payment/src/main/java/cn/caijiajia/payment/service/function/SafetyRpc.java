package cn.caijiajia.payment.service.function;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019-04-26
 */
@Slf4j
@Service
public class SafetyRpc {

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Deprecated
    public String queryMobileV2(String uid, String cardNo) {
        String mobile = null;
        CardWrapper cardWrapper = cardFeignClient.getCardByCardNo(cardNo, null, null);
        if (cardWrapper != null && cardWrapper.getCard() != null) {
            mobile = cardWrapper.getCard().getMobile();
        }
        if (StringUtil.isNullOrEmpty(mobile)) {
            mobile = queryByDBV2(uid, cardNo);
        }
        if (StringUtils.isNotBlank(mobile)) {
            return mobile;
        }
        throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.RPC_CARD_MOBILE_NOT_FOUND, "uid: " + uid + " , cardNo: " + cardNo);
    }

    private String queryByDBV2(String uid, String bankCardNo) {

        Optional<PaymentTransInfo> validationLog = paymentTransRepository.getValidationLog(uid, bankCardNo, null, TransResultStatus.SUCCESS);

        if (!validationLog.isPresent()) {
            return null;
        }

        return validationLog.get().getMobile();
    }

}
