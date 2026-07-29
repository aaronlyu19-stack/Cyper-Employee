package cn.caijiajia.payment.service.creditcardrepay.channel.impl.allinpay;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInfoInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardResumeSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardPreSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardResumeSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardSignCardInfoOutput;
import cn.caijiajia.payment.service.creditcardrepay.channel.ICreditCardRepay;
import cn.caijiajia.payment.service.creditcardrepay.service.CreditRepaySelector;
import cn.caijiajia.payment.service.creditcardrepay.util.ReqBuilder;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayImpl;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayTransService;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.IAllInPayCreditRepayClient;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.CreditCardRepayResultReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepaySubmitResp;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.repository.signlog.ISignLogRepository;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayPropertyValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildCreditCardRepayOutput;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildCreditCardRepayOutputForFailed;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildCreditCardRepaySubmitReq;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildOutputOfAllinPay;
import static cn.caijiajia.payment.service.creditcardrepay.util.CreditCardRepayUtils.checkCreditCardRepayInput;

/**
 * @author liMingLiang
 * @date 2019/11/21
 */
@Slf4j
@Service
public class AllinPayCreditCardRepayChannelImpl implements ICreditCardRepay {

    @Autowired
    private AllinPayImpl allinPay;

    @Autowired
    private CreditRepaySelector creditRepaySelector;

    @Autowired
    private IAllInPayCreditRepayClient allInPayCreditRepayClient;

    @Autowired
    private ISignLogRepository signLogRepository;

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Override
    public CreditCardSignCardInfoOutput signCardInfoV2(CreditCardPreSignCardInfoInput input) {
        validator.validateWarn(input);
        String merchantId = creditRepaySelector.safetyMerchantId(CreditCardPayChannel.ALLINPAY);
        Boolean signed = allinPay.isSignV2(ReqBuilder.buildCardVerifyFourElements(input), input.getUid(), merchantId);

        return CreditCardSignCardInfoOutput.builder().signed(signed).build();
    }

    @Override
    public CreditCardPreSignCardOutput preBindCardV2(CreditCardPreSignCardInput input) {
        String merchantId = creditRepaySelector.safetyMerchantId(CreditCardPayChannel.ALLINPAY);
        Pair<Boolean, Object> pair = allinPay.doUserPaySignV2(merchantId, ReqBuilder.buildCardVerifyFourElements(input), input.getUid(), BizCodeEnum.CREDIT_CARD_REPAY.name());
        return buildOutputOfAllinPay(pair);
    }

    @Override
    public CreditCardResumeSignCardOutput resumeBindCardV2(CreditCardResumeSignCardInput input) {
        throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.CREDIT_CARD_REPAY_BIZ_API_REQUEST_ILLEGAL, input.getChannel().getCaption() + "_信用卡还款确认签约");
    }

    @Override
    public CreditCardRepayOutput creditCardRepaySubmitV2(CreditCardRepayInput input, CreditCardRepayTransLogInfo transLogInfo, String transLogId) {
        Optional<PaymentTransInfo> paymentTransBoOpt = paymentTransRepository.getSignLogCardInfo(input.getUid(), input.getDebitCardNo(), CreditCardPayChannel.ALLINPAY, TransResultStatus.SUCCESS);
        if (!paymentTransBoOpt.isPresent()) {
            return buildCreditCardRepayOutputForFailed();
        }
        
        CreditCardRepaySubmitResp resp = allInPayCreditRepayClient.creditCardRepaySubmit(buildCreditCardRepaySubmitReq(input, transLogInfo.getMerchantId(), transLogInfo, paymentTransBoOpt.get()));
        return buildCreditCardRepayOutput(resp);
    }

    @Override
    public CreditCardRepayOutput creditCardRepayResult(CreditCardRepayTransLogInfo transLogInfo) {
        CreditCardRepayResultReq req = new CreditCardRepayResultReq();
        req.setBizSerial(transLogInfo.getMerchSerial());
        req.setMerchantId(transLogInfo.getMerchantId());
        req.setLaunchTime(transLogInfo.getCreatedAt());
        CreditCardRepayResultResp resp = allInPayCreditRepayClient.creditCardRepayResult(req);
        return buildCreditCardRepayOutput(resp);
    }

    @Override
    public void assembleTransLogAdditional(CreditCardRepayInput input, CreditCardRepayTransLogInfo transLogInfo) {
        checkCreditCardRepayInput(input);

        transLogInfo.setThirdPartyChannel(CreditCardPayChannel.ALLINPAY);
        transLogInfo.setRealChannel(CreditCardPayChannel.ALLINPAY);
        transLogInfo.setMerchantId(creditRepaySelector.safetyMerchantId(CreditCardPayChannel.ALLINPAY));
        transLogInfo.setMerchSerial(transLogInfo.getMerchantId() + "-" + allinPayTransService.querySerialNo());
    }
}
