package cn.caijiajia.payment.service.creditcardrepay.channel.impl.paf;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.creditcardrepay.bo.common.UserRegisterOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.common.UserSignCardSubmitOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInfoInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardResumeSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardPreSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardResumeSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardSignCardInfoOutput;
import cn.caijiajia.payment.service.creditcardrepay.channel.ICreditCardRepay;
import cn.caijiajia.payment.service.creditcardrepay.service.CreditRepayGuardService;
import cn.caijiajia.payment.service.paychannel.yqb.IYqbDelegator;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbRepaySubmitReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignApplyReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignSmsReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignUpReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.*;
import cn.caijiajia.payment.service.paychannel.yqb.impl.YqbDelegatorImpl;
import cn.caijiajia.payment.service.paychannel.yqb.impl.YqbFunctions;
import cn.caijiajia.payment.service.repository.bankabbreviation.IBankAbbreviationService;
import cn.caijiajia.payment.service.repository.channelregister.IChannelRegisterRepository;
import cn.caijiajia.payment.service.repository.channelregister.bo.ChannelRegisterInfo;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

import static cn.caijiajia.payment.service.creditcardrepay.channel.impl.common.util.CreditRepayChannelDtoBuilder.buildCommonCreditCardPreBindCardOutput;
import static cn.caijiajia.payment.service.creditcardrepay.channel.impl.common.util.CreditRepayChannelDtoBuilder.buildUserRegisterOutput;
import static cn.caijiajia.payment.service.creditcardrepay.channel.impl.paf.util.PafInnerBuilder.*;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildCreditCardRepayOutputForFailed;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
@Slf4j
@Service
public class PafCreditCardRepayChannelImpl implements ICreditCardRepay {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Resource(type = YqbDelegatorImpl.class)
    private IYqbDelegator yqbDelegator;

    @Autowired
    private IChannelRegisterRepository channelRegisterRepository;

    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private IBankAbbreviationService bankAbbreviationService;

    @Autowired
    private CreditRepayGuardService guardService;

    @Autowired
    private YqbFunctions yqbFunctions;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Override
    public CreditCardSignCardInfoOutput signCardInfoV2(CreditCardPreSignCardInfoInput input) {
        Boolean signed = guardService.signLogSuccessful(input.getUid(), input.getCardNo(), CreditCardPayChannel.PAF_PAY);
        return CreditCardSignCardInfoOutput.builder().signed(signed).build();
    }

    @Override
    @SuppressWarnings("Duplicates")
    public CreditCardPreSignCardOutput preBindCardV2(CreditCardPreSignCardInput input) {

        if (paymentTransRepository.getByBizSerial(input.getBizSerial(), TransType.SIGN).isPresent()) {
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.TRADE_SUBMIT_DUPLICATE, input.getBizSerial());
        }

        UserRegisterOutput registerOutput = channelRegister(input);
        if (registerOutput.getStatus() != TransResultStatus.SUCCESS) {
            return buildCommonCreditCardPreBindCardOutput(registerOutput.getStatus(), registerOutput.getRespCode(), registerOutput.getRespMsg(), null, null);
        }
        UserSignCardSubmitOutput signCardOutput = channelSignCardV2(input, registerOutput.getChannelUserId());
        return buildCommonCreditCardPreBindCardOutput(signCardOutput.getStatus(), signCardOutput.getRespCode(), signCardOutput.getRespMsg(), signCardOutput.getSeqNo(), signCardOutput.getVerifyVcode());
    }

    @SuppressWarnings("Duplicates")
    @Override
    public CreditCardResumeSignCardOutput resumeBindCardV2(CreditCardResumeSignCardInput input) {

        Optional<PaymentTransInfo> paymentTransOpt = paymentTransRepository.getByThirdPartyMerchSerial(input.getSeqNo(), TransType.SIGN);
        PaymentTransInfo paymentTransBo = paymentTransOpt.get();
        if (TransResultStatus.SUCCESS.toString().equals(paymentTransBo.getResult())) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.PAF_DELEGATOR_SIGN_CARD_COMPLETE);
        }
        String channelUserId = channelRegisterRepository.safetyChannelUserIdByRegisterSuccessful(input.getUid(), CreditCardPayChannel.PAF_PAY);

        // 调用平安壹钱包进行动码校验
        YqbSignSmsReq req = new YqbSignSmsReq();
        req.setName(paymentTransBo.getName());
        req.setIdNo(paymentTransBo.getCertificateNo());
        req.setBizSerial(paymentTransBo.getBizSerial());
        req.setCardNo(paymentTransBo.getCardNo());
        req.setMobile(paymentTransBo.getMobile());
        req.setTraceNo(input.getSeqNo());
        req.setVerifyCode(input.getVcode());
        req.setCustomerPAFId(channelUserId);
        YqbSignSmsResp resp = yqbDelegator.resumeSignCard(req);
        if (resp == null) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.DELEGATOR_RESPONSE_EMPTY);
        }

        String code = resp.getRespCode();
        String msg = resp.getRespMsg();
        TransResultStatus status;
        if ("0000".equals(resp.getRespCode()) || "0160".equals(resp.getRespCode())) {
            status = TransResultStatus.SUCCESS;
            if (StringUtils.isBlank(resp.getBankId())) {
                throw ExceptionUtils.newClientException(ErrorRspCodeEnum.PAF_DELEGATOR_BANK_ID_NOT_FOUND);
            }
        } else {
            status = TransResultStatus.FAILED;
        }

        // todo-gzz: 更新订单表数据
        PaymentTransInfo record = new PaymentTransInfo();
        record.setOrderNo(paymentTransBo.getOrderNo());
        record.setThirdPartyMessage(msg);
        record.setThirdPartyCode(code);
        record.setResult(status.toString());
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        PaymentTransInfo.SignLog signLog = extend.getSignLog();
        signLog.setBankCardId(resp.getBankId());
        record.setExtend(extend);

        paymentTransRepository.updateByPrimaryKeySelective(record);

        return buildCreditCardResumeBindCardOutput(status, resp.getRespCode(), resp.getRespMsg());
    }

    @Override
    public CreditCardRepayOutput creditCardRepaySubmitV2(CreditCardRepayInput input, CreditCardRepayTransLogInfo transLogInfo, String transLogId) {
        // 检索平安付会员号
        String pafCustomerId = channelRegisterRepository.safetyChannelUserIdByRegisterSuccessful(input.getUid(), CreditCardPayChannel.PAF_PAY);

        YqbRepaySubmitReq req = new YqbRepaySubmitReq();
        Optional<PaymentTransInfo> paymentTransBoOpt = paymentTransRepository.getSignLogCardInfo(input.getUid(), input.getDebitCardNo(), CreditCardPayChannel.PAF_PAY, TransResultStatus.SUCCESS);
        if (!paymentTransBoOpt.isPresent()) {
            return buildCreditCardRepayOutputForFailed();
        }
        PaymentTransInfo paymentTransBo = paymentTransBoOpt.get();
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        String bankCardId = extend.getSignLog().getBankCardId();
        if (StringUtils.isBlank(bankCardId)) {
            return buildCreditCardRepayOutputForFailed();
        }
        req.setYqbBindCardId(bankCardId);
        req.setUserName(paymentTransBo.getName());

        req.setYqbCustomerId(pafCustomerId);
        req.setCreditCardNo(input.getCreditCardNo());
        req.setBizSerial(transLogInfo.getMerchSerial());
        req.setRepayAmount(input.getRepayAmount());
        req.setDiscountAmount(input.getDiscountAmount());
        req.setFeeAmount(input.getFeeAmount());
        YqbRepaySubmitResp resp;
        try {
            resp = yqbDelegator.repaySubmit(req);
        } catch (Exception e) {
            PAY_LOG.warn(e, "平安壹钱包信用卡还款异常", input.getUid());
            resp = new YqbRepaySubmitResp();
            resp.setRespCode("000000");
            resp.setRespMsg("平安壹钱包信用卡还款网络异常: " + e.getMessage());
        }

        CreditCardRepayOutput output = new CreditCardRepayOutput();
        output.setRespCode(resp.getRespCode());
        output.setRespMsg(resp.getRespMsg());
        if ("000000".equals(resp.getRespCode())) {
            output.setStatus(TransResultStatus.UNKNOWN);
        } else {
            output.setStatus(TransResultStatus.FAILED);
        }

        return output;
    }

    @Override
    public CreditCardRepayOutput creditCardRepayResult(CreditCardRepayTransLogInfo info) {
        YqbRepayResultResp resp = yqbDelegator.repayResult(info.getMerchSerial());
        return buildCreditCardRepayV2Resp(resp, info.getCreatedAt());
    }

    @Override
    public void assembleTransLogAdditional(CreditCardRepayInput input, CreditCardRepayTransLogInfo transLogInfo) {
        checkCreditCardRepayInput(input);

        transLogInfo.setThirdPartyChannel(CreditCardPayChannel.PAF_PAY);
        transLogInfo.setRealChannel(CreditCardPayChannel.PAF_PAY);
        transLogInfo.setMerchantId(yqbFunctions.getYqbConfig().getRepayMerchantId());
        transLogInfo.setMerchSerial(input.getBizSerial());

        transLogInfo.fetchExtInfo().setDiscountAmount(input.getDiscountAmount());
        transLogInfo.fetchExtInfo().setFeeAmount(input.getFeeAmount());
    }

    private void checkCreditCardRepayInput(CreditCardRepayInput input) {
        if (input.getDiscountAmount() == null || input.getFeeAmount() == null) {
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.API_INPUT_PARAMS_NOT_FOUND, "discountAmount, feeAmount");
        }
    }

    /**
     * 渠道注册，并获取用户的渠道会员号
     */
    private UserRegisterOutput channelRegister(CreditCardPreSignCardInput input) {
        Optional<ChannelRegisterInfo> registerInfoOptional = channelRegisterRepository.getRegisterSuccessfulInfo(input.getUid(), CreditCardPayChannel.PAF_PAY);
        if (registerInfoOptional.isPresent()) {
            return buildUserRegisterOutput(TransResultStatus.SUCCESS, registerInfoOptional.get().getChannelUserId(), null, null);
        }

        ChannelRegisterInfo registerInfo = ChannelRegisterInfo.builder()
            .uid(input.getUid())
            .thirdPartyChannel(CreditCardPayChannel.PAF_PAY)
            .status(TransResultStatus.UNKNOWN)
            .build();
        YqbSignUpResp resp = yqbDelegator.accountSignUp(YqbSignUpReq.builder()
            .uid(input.getUid())
            .idNo(input.getIdNo())
            .mobile(input.getMobile())
            .userName(input.getUserName())
            .build());
        registerInfo.setExtraInfo(ChannelRegisterInfo.ExtraInfo.builder().signUpResp(resp).build());
        if (resp == null) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.DELEGATOR_RESPONSE_EMPTY);
        }

        registerInfo.setTransCode(resp.getRespCode());
        registerInfo.setTransMessage(resp.getRespMsg());

        if ("000000".equals(resp.getRespCode())) {
            if (StringUtils.isBlank(resp.getYqbCustomerId())) {
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.PAF_DELEGATOR_RESPONSE_ERROR, JSON.toJSONString(resp));
            }
            registerInfo.setStatus(TransResultStatus.SUCCESS);
            registerInfo.setChannelUserId(resp.getYqbCustomerId());
            channelRegisterRepository.updateRegisterInfo(registerInfo);
            return buildUserRegisterOutput(TransResultStatus.SUCCESS, registerInfo.getChannelUserId(), null, null);
        } else {
            registerInfo.setStatus(TransResultStatus.FAILED);
            channelRegisterRepository.updateRegisterInfo(registerInfo);
            return buildUserRegisterOutput(TransResultStatus.FAILED, null, resp.getRespCode(), resp.getRespMsg());
        }
    }

    @SuppressWarnings("Duplicates")
    private UserSignCardSubmitOutput channelSignCardV2(CreditCardPreSignCardInput input, String customerPafId) {

        Optional<PaymentTransInfo> signLogCardInfo = paymentTransRepository.getSignLogCardInfo(input.getUid(), input.getCardNo(), CreditCardPayChannel.PAF_PAY, TransResultStatus.SUCCESS);

        if (signLogCardInfo.isPresent()) {
            return buildUserSignCardApplyOutputV2(signLogCardInfo.get());
        }

        YqbSignApplyReq req = new YqbSignApplyReq();
        req.setBizSerial(input.getBizSerial());
        req.setIdNo(input.getIdNo());
        req.setCardNo(input.getCardNo());
        req.setMobile(input.getMobile());
        req.setName(input.getUserName());
        req.setCustomerPAFId(customerPafId);

        CardBinBo cardBin = bankInfoService.getCardBinFromChinaPay(input.getCardNo(), CardTypeEnum.DEBIT, null);
        if (cardBin == null) {
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.BANK_ABBREVIATION_NOT_FOUND, "cardNo:" + input.getCardNo());
        }
        String bankCode = bankAbbreviationService.queryBankCode(cardBin.getBankName(), CreditCardPayChannel.PAF_PAY);
        req.setBankShort(bankCode);

        YqbSignApplyResp resp = yqbDelegator.preSignCard(req);
        if (resp == null) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.DELEGATOR_RESPONSE_EMPTY);
        } else {
            PaymentTransInfo paymentTransBo = assemblePaymentTransBo(input, resp, cardBin.getBankName(), paymentSequenceService.getPaymentTransSerialNo());
            paymentTransRepository.insert(paymentTransBo, TransType.SIGN, AsyncFlag.SYNC);

            if (BooleanUtils.isFalse(resp.getSendVcode()) && StringUtils.isBlank(resp.getBankId())) {
                throw ExceptionUtils.newServerException(ErrorRspCodeEnum.PAF_DELEGATOR_BANK_ID_NOT_FOUND);
            } else if (resp.getSendVcode() == null) {
                throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.PAF_DELEGATOR_RESPONSE_ERROR, JSON.toJSONString(resp));
            }
            return buildUserSignCardApplyOutputV2(paymentTransBo);
        }
    }
}
