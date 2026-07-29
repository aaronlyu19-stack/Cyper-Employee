package cn.caijiajia.payment.service.common.channel;

import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.CardDelegator;
import cn.caijiajia.payment.client.wrapper.card.CardInfo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.util.StringUtil;
import com.aliyun.odps.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * <p>Title:BaseService </p>
 * <p>Description: </p>
 * <p>Company: </p>
 *
 * @author chencheng
 * @date 2016年11月24日下午3:11:22
 */
@Slf4j
public class BaseService {

    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private CardDelegator cardDelegator;


    public PaymentConfigs getPaymentConfigs() {
        return paymentConfigs;
    }

    protected String getName() {
        return getClass().getSimpleName();
    }

    protected CardBinBo queryCardInfo(String cardNo, CardTypeEnum cardType) {
        return bankInfoService.getCardInfo(cardNo, cardType, false, false);
    }

    public String queryBankName(String cardNo, CardTypeEnum cardType) {
        CardBinBo cardInfo = queryCardInfo(cardNo, cardType);
        if (cardInfo != null) {
            return cardInfo.getBankName();
        }
        return null;
    }

    protected String queryMobileV2(String uid, String bankCardNo) {
        String mobile = null;
        CardInfo cardInfo = cardDelegator.getCardInfo(bankCardNo, uid);
        if(null != cardInfo){
            if(StringUtils.isNotBlank(cardInfo.getMobile())){
                mobile = cardInfo.getMobile();
            }
        }
        if (StringUtil.isNullOrEmpty(mobile)) {
            mobile = queryByDBV2(uid, bankCardNo);
        }
        if (!StringUtil.isNullOrEmpty(mobile)) {
            return mobile;
        }
        throw new CjjServerException(ErrorResponseConstants.NO_VALIDATION_MOBILE_ERROR_CODE,
                ErrorResponseConstants.NO_VALIDATION_MOBILE_ERROR_MGS,"卡号："+bankCardNo);
    }

    protected String queryByDBV2(String uid, String bankCardNo) {

        Optional<PaymentTransInfo> validationLog = paymentTransRepository.getValidationLog(uid, bankCardNo, null, TransResultStatus.SUCCESS);

        if (!validationLog.isPresent()) {
            return null;
        }

        return validationLog.get().getMobile();
    }

}
