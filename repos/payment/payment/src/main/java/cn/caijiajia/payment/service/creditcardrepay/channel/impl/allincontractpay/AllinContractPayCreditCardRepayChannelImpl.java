package cn.caijiajia.payment.service.creditcardrepay.channel.impl.allincontractpay;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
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
import cn.caijiajia.payment.service.dao.SignContractNoService;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinContractValidationService;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayTransService;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.IAllInPayCreditRepayClient;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.CreditCardRepayResultReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepaySubmitResp;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildCreditCardRepayOutput;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildCreditCardRepayOutputForFailed;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildCreditCardRepaySubmitReq;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildOutputOfAllinContractPayForFailed;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildPreOutputOfAllinContractPay;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildResumeOutputOfAllinContractPay;
import static cn.caijiajia.payment.service.creditcardrepay.util.CreditCardRepayUtils.checkCreditCardRepayInput;

/**
 * @author liMingLiang
 * @date 2019/11/21
 */
@Slf4j
@Service
public class AllinContractPayCreditCardRepayChannelImpl implements ICreditCardRepay {

    @Autowired
    private IAllInPayCreditRepayClient allInPayCreditRepayClient;

    @Resource(type = AllinContractValidationService.class)
    private IValidattion contractValidationService;

    @Autowired
    private SignContractNoService signContractNoService;

    @Autowired
    private CreditRepaySelector creditRepaySelector;

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Override
    public CreditCardSignCardInfoOutput signCardInfoV2(CreditCardPreSignCardInfoInput input) {

        validator.validateWarn(input);

        Boolean signed = cardSignSuccessV2(input.getUid(), input.getCardNo());
        return CreditCardSignCardInfoOutput.builder().signed(signed).build();
    }

    @Override
    public CreditCardPreSignCardOutput preBindCardV2(CreditCardPreSignCardInput input) {

        // todo-gzz: 订单表
        if (cardSignSuccessV2(input.getUid(), input.getCardNo())) {
            // 协议验卡成功时，需返回失败，表示上游此时不应调用该接口，大概率是网络问题或上游业务逻辑错误
            return buildOutputOfAllinContractPayForFailed(ErrorResponseConstants.VALIDATION_NO_CHANNEL_MESSAGE);
        }

        ValidationResult result = contractValidationService.preValidationCardV2(ReqBuilder.build(ReqBuilder.buildCardVerifyFourElements(input), input.getUid()));
        return buildPreOutputOfAllinContractPay(result);
    }

    @Override
    public CreditCardResumeSignCardOutput resumeBindCardV2(CreditCardResumeSignCardInput input) {

        Optional<PaymentTransInfo> paymentTransOpt = paymentTransRepository.getByTransSerial(input.getSeqNo(), TransType.SIGN_CONTRACT);
        if (!paymentTransOpt.isPresent()) {
            CreditCardResumeSignCardOutput output = new CreditCardResumeSignCardOutput();
            output.setStatus(TransResultStatus.FAILED);
            output.setRespMsg("未找到成功的预签约记录");
            return output;
        }
        if (StringUtils.equals(TransResultStatus.SUCCESS.name(), paymentTransOpt.get().getResult())) {
            CreditCardResumeSignCardOutput output = new CreditCardResumeSignCardOutput();
            output.setStatus(TransResultStatus.SUCCESS);
            output.setRespMsg("该流水号已签约成功，重复确认签约");
            return output;
        }

        if (!StringUtils.equals(TransResultStatus.INIT.toString(), paymentTransOpt.get().getResult())) {
            CreditCardResumeSignCardOutput output = new CreditCardResumeSignCardOutput();
            output.setStatus(TransResultStatus.FAILED);
            output.setRespMsg("未找到成功的预签约记录");
            return output;
        }

        ValidationResult result = contractValidationService.resumeValidationCardV2(ReqBuilder.build(input, paymentTransOpt.get()));
        return buildResumeOutputOfAllinContractPay(result);
    }

    @Override
    public CreditCardRepayOutput creditCardRepaySubmitV2(CreditCardRepayInput input, CreditCardRepayTransLogInfo transLogInfo, String transLogId) {
        Optional<PaymentTransInfo> paymentTransBoOpt = paymentTransRepository.getSignContractNoLog(input.getUid(), input.getDebitCardNo(), ThirdPartyChannel.ALLINPAY, TransResultStatus.SUCCESS);
        if (!paymentTransBoOpt.isPresent()) {
            return buildCreditCardRepayOutputForFailed();
        }

        PaymentTransInfo paymentTransInfo = paymentTransBoOpt.get();
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        if (!StringUtils.isBlank(signContractNoLog.getShareFund())) {
            // 排除协议号共享过来的签约记录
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
        transLogInfo.setRealChannel(CreditCardPayChannel.ALLINCONTRACTPAY);
        transLogInfo.setMerchantId(creditRepaySelector.safetyMerchantId(CreditCardPayChannel.ALLINCONTRACTPAY));
        transLogInfo.setMerchSerial(transLogInfo.getMerchantId() + "-" + allinPayTransService.querySerialNo());
    }

    private boolean cardSignSuccessV2(String uid, String cardNo) {
        Map<String, Set<ValidationChannel>> cardSignSuccessChannels = paymentTransRepository.getCardSignSuccessChannelList(uid, Lists.newArrayList(cardNo));
        Set<ValidationChannel> channelSet = cardSignSuccessChannels.get(cardNo);
        return CollectionUtils.isNotEmpty(channelSet) && channelSet.contains(ValidationChannel.ALLINCONTRACTPAY);
    }
}
