package cn.caijiajia.payment.service.creditcardrepay.impl;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.creditcardrepay.ICreditCardRepayService;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInfoInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardResumeSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardPreSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardResumeSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardSignCardInfoOutput;
import cn.caijiajia.payment.service.creditcardrepay.channel.ICreditCardRepay;
import cn.caijiajia.payment.service.creditcardrepay.service.CreditRepayAssembleService;
import cn.caijiajia.payment.service.creditcardrepay.service.CreditRepaySelector;
import cn.caijiajia.payment.service.middleware.distributedlock.idempotenttool.CreditRepayIdempotentService;
import cn.caijiajia.payment.service.repository.creditcardrepaypaymenttrans.ICreditCardRepayPaymentTransRepository;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

/**
 * 信用卡还款服务类
 *
 * @author chencheng
 * @date 2017/10/20
 */
@Service
@Slf4j
public class CreditCardRepayServiceImpl implements ICreditCardRepayService {

    @Autowired
    private CreditRepayIdempotentService idempotentService;

    @Autowired
    private CreditRepaySelector creditRepaySelector;

    @Autowired
    private ICreditCardRepayPaymentTransRepository creditCardRepayPaymentTransRepository;

    @Autowired
    private CreditRepayAssembleService assembleService;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Override
    public CreditCardSignCardInfoOutput signCardInfoV2(CreditCardPreSignCardInfoInput input) {
        ICreditCardRepay creditCardRepay = creditRepaySelector.selectChannel(input.getChannel());
        return creditCardRepay.signCardInfoV2(input);
    }

    /**
     * 校验、幂等
     */
    @Override
    public CreditCardPreSignCardOutput preSignCardV2(CreditCardPreSignCardInput input) {
        validator.validate(input);
        return idempotentService.supplier(input.getBizSerial(), () -> {
            ICreditCardRepay creditCardRepay = creditRepaySelector.selectChannel(input.getChannel());
            return creditCardRepay.preBindCardV2(input);
        });
    }

    @Override
    public CreditCardResumeSignCardOutput resumeSignCardV2(CreditCardResumeSignCardInput input) {
        validator.validate(input);
        ICreditCardRepay creditCardRepay = creditRepaySelector.selectChannel(input.getChannel());
        return creditCardRepay.resumeBindCardV2(input);
    }

    /**
     * 校验、幂等
     */
    @Override
    @SuppressWarnings("Duplicates")
    public CreditCardRepayOutput creditCardRepaySubmitV2(CreditCardRepayInput input) {
        validator.validate(input);
        ICreditCardRepay creditCardRepay = creditRepaySelector.selectChannel(input.getChannel());
        CreditCardRepayTransLogInfo transLogInfo = assembleService.assembleCreditCardRepayTransLog(input);
        creditCardRepay.assembleTransLogAdditional(input, transLogInfo);

        String transSerial = idempotentService.supplier(input.getBizSerial(), () -> {
            if (creditCardRepayPaymentTransRepository.countByBizSerial(input.getBizSerial()) > 0) {
                throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.TRADE_SUBMIT_DUPLICATE, input.getBizSerial());
            }
            return creditCardRepayPaymentTransRepository.insert(transLogInfo);
        });

        CreditCardRepayOutput output = creditCardRepay.creditCardRepaySubmitV2(input, transLogInfo, transSerial);

        creditCardRepayPaymentTransRepository.updateStatusByTransSerial(transSerial, output.getStatus(), output.getRespCode(), output.getRespMsg());
        return output;
    }

    @Override
    public CreditCardRepayOutput creditCardRepayResultV2(String bizSerial) {

        String merchantId;
        String merchSerial;
        Date createdAt;
        String uid;
        CreditCardPayChannel thirdPartyChannel;
        // todo-gzz: 读订单表
        Optional<PaymentTransInfo> creditCardRepayOpt = paymentTransRepository.getCreditCardRepayByBizSerial(bizSerial, null, null);
        if (!creditCardRepayOpt.isPresent()) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.CREDIT_CARD_REPAY_TRANS_LOG_NOT_FOUND);
        }

        PaymentTransInfo paymentTransBo = creditCardRepayOpt.get();
        // 终态直接返回
        if (PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransBo.getResult()))) {
            return CreditRepayAssembleService.buildCreditCardRepayOutput(TransResultStatus.valueOf(paymentTransBo.getResult()), paymentTransBo.getThirdPartyCode(), paymentTransBo.getThirdPartyMessage());
        }

        merchantId = paymentTransBo.getThirdPartyMerchId();
        merchSerial = paymentTransBo.getThirdPartyMerchSerial();
        createdAt = paymentTransBo.getCreatedAt();
        uid = paymentTransBo.getUid();
        thirdPartyChannel = CreditCardPayChannel.valueOf(paymentTransBo.getThirdPartyChannel());


        ICreditCardRepay creditCardRepay = creditRepaySelector.selectChannel(thirdPartyChannel);
        CreditCardRepayTransLogInfo repayTransLogInfo = CreditCardRepayTransLogInfo.builder()
                .merchantId(merchantId)
                .merchSerial(merchSerial)
                .createdAt(createdAt)
                .uid(uid)
                .build();
        CreditCardRepayOutput output = creditCardRepay.creditCardRepayResult(repayTransLogInfo);

        creditCardRepayPaymentTransRepository.updateStatusByBizSerial(bizSerial, output.getStatus(), output.getRespCode(), output.getRespMsg());

        return output;
    }
}
