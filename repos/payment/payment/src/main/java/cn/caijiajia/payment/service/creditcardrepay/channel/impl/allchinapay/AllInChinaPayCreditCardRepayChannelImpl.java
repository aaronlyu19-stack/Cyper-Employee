package cn.caijiajia.payment.service.creditcardrepay.channel.impl.allchinapay;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.creditcardrepay.bo.common.UserRegisterOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.common.UserSignCardResultOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInfoInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardResumeSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardPreSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardResumeSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardSignCardInfoOutput;
import cn.caijiajia.payment.service.creditcardrepay.channel.ICreditCardRepay;
import cn.caijiajia.payment.service.creditcardrepay.channel.impl.allchinapay.util.AllInChinaPayInnerBuilder;
import cn.caijiajia.payment.service.creditcardrepay.service.CreditRepayGuardService;
import cn.caijiajia.payment.service.creditcardrepay.service.CreditRepaySelector;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.IAllInChinaPayCreditRepayClient;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.bo.AllInChinaPayBaseConfig;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.function.AllInChinaPayCreditRepayRequestAssembler;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayBindDebitCardResultReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayBindDebitCardSubmitReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayMemberRegisterReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayResultReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay.AllInChinaPayCreditCardRepaySubmitReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayBindDebitCardResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayBindDebitCardSubmitResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayMemberRegisterResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepaySubmitResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.impl.AllInChinaPayCreditCardRepayClientImpl;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.util.AllInPayBaseBuilderUtils;
import cn.caijiajia.payment.service.repository.channelregister.IChannelRegisterRepository;
import cn.caijiajia.payment.service.repository.channelregister.bo.ChannelRegisterInfo;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.repository.signlog.ISignLogRepository;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayStringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

import static cn.caijiajia.payment.service.creditcardrepay.channel.impl.common.util.CreditRepayChannelDtoBuilder.buildCommonCreditCardPreBindCardOutput;
import static cn.caijiajia.payment.service.creditcardrepay.channel.impl.common.util.CreditRepayChannelDtoBuilder.buildUserRegisterOutput;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildCreditCardRepayOutput;
import static cn.caijiajia.payment.service.creditcardrepay.channel.util.CreditRepayChannelBuilder.buildCreditCardRepayOutputForFailed;


/**
 * @author liMingLiang
 * @date 2019-12-04
 */
@Slf4j
@Service
public class AllInChinaPayCreditCardRepayChannelImpl implements ICreditCardRepay {

    @Resource(type = AllInChinaPayCreditCardRepayClientImpl.class)
    private IAllInChinaPayCreditRepayClient creditRepayClient;

    @Autowired
    private IChannelRegisterRepository channelRegisterRepository;

    @Autowired
    private ISignLogRepository signLogRepository;

    @Autowired
    private AllInChinaPayCreditRepayRequestAssembler requestAssembler;
    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private CreditRepayGuardService guardService;

    @Autowired
    private CreditRepaySelector creditRepaySelector;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Override
    public CreditCardSignCardInfoOutput signCardInfoV2(CreditCardPreSignCardInfoInput input) {
        boolean signed = guardService.signLogSuccessful(input.getUid(), input.getCardNo(), CreditCardPayChannel.ALLIN_CHINAPAY);
        if (signed) {
            return CreditCardSignCardInfoOutput.builder().signed(true).build();
        }

        Optional<PaymentTransInfo> paymentTransBoOpt = paymentTransRepository.getSignLogCardInfo(input.getUid(), input.getCardNo(), CreditCardPayChannel.ALLIN_CHINAPAY, TransResultStatus.UNKNOWN);
        if (!paymentTransBoOpt.isPresent()) {
            return CreditCardSignCardInfoOutput.builder().signed(false).respMsg("储蓄卡尚未签约，请进行签约").build();
        }

        UserSignCardResultOutput signCardResultOutput = signLogResultV2(paymentTransBoOpt.get());
        return CreditCardSignCardInfoOutput.builder()
                .signed(signCardResultOutput.getStatus() == TransResultStatus.SUCCESS)
                .respMsg(signCardResultOutput.getRespMsg())
                .build();
    }

    /**
     * 协议支付预绑卡
     */
    @Override
    public CreditCardPreSignCardOutput preBindCardV2(CreditCardPreSignCardInput input) {
        if (paymentTransRepository.getByBizSerial(input.getBizSerial(), TransType.SIGN).isPresent()) {
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.TRADE_SUBMIT_DUPLICATE, input.getBizSerial());
        }

        UserRegisterOutput registerOutput = channelRegister(input);
        if (registerOutput.getStatus() != TransResultStatus.SUCCESS) {
            return buildCommonCreditCardPreBindCardOutput(registerOutput.getStatus(), registerOutput.getRespCode(), registerOutput.getRespMsg(), null, null);
        }
        return channelSignCardV2(input, registerOutput.getChannelUserId());
    }

    @Override
    public CreditCardResumeSignCardOutput resumeBindCardV2(CreditCardResumeSignCardInput input) {
        throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.CREDIT_CARD_REPAY_BIZ_API_REQUEST_ILLEGAL, input.getChannel().getCaption() + "_信用卡还款确认签约");
    }

    @Override
    public CreditCardRepayOutput creditCardRepaySubmitV2(CreditCardRepayInput input, CreditCardRepayTransLogInfo transLogInfo, String transLogId) {
        String channelUserId = channelRegisterRepository.safetyChannelUserIdByRegisterSuccessful(input.getUid(), CreditCardPayChannel.ALLIN_CHINAPAY);

        Optional<PaymentTransInfo> paymentTransBoOpt = paymentTransRepository.getSignLogCardInfo(input.getUid(), input.getDebitCardNo(), CreditCardPayChannel.ALLIN_CHINAPAY, null);
        if (!paymentTransBoOpt.isPresent()
                || TransResultStatus.FAILED.toString().equals(paymentTransBoOpt.get().getResult())) {
            // 签约失败
            return buildCreditCardRepayOutputForFailed();
        }
        PaymentTransInfo paymentTransBo = paymentTransBoOpt.get();
        if (TransResultStatus.UNKNOWN.name().equals(paymentTransBo.getResult())) {
            UserSignCardResultOutput signCardResultOutput = signLogResultV2(paymentTransBo);
            if (signCardResultOutput.getStatus() != TransResultStatus.SUCCESS) {
                return buildCreditCardRepayOutputForFailed(signCardResultOutput);
            }
        }

        AllInChinaPayCreditCardRepaySubmitReq req = new AllInChinaPayCreditCardRepaySubmitReq();
        req.setTradeNo(transLogInfo.getMerchSerial());
        req.setMerchantId(transLogInfo.getMerchantId());
        req.setAmount(input.getRepayAmount().longValue());
        req.setDebitCardNo(input.getDebitCardNo());
        req.setCreditCardNo(input.getCreditCardNo());
        req.setMemberId(channelUserId);
        AllInChinaPayCreditCardRepaySubmitResp resp = creditRepayClient.creditCardRepaySubmit(req);
        return buildCreditCardRepayOutput(resp);
    }

    @Override
    public CreditCardRepayOutput creditCardRepayResult(CreditCardRepayTransLogInfo info) {
        AllInChinaPayCreditCardRepayResultReq req = new AllInChinaPayCreditCardRepayResultReq();
        req.setMerchantId(info.getMerchantId());
        req.setSrcTradeNo(info.getMerchSerial());
        req.setLaunchTime(info.getCreatedAt());
        req.setMemberId(channelRegisterRepository.safetyChannelUserIdByRegisterSuccessful(info.getUid(), CreditCardPayChannel.ALLIN_CHINAPAY));
        AllInChinaPayCreditCardRepayResultResp resp = creditRepayClient.creditCardRepayResult(req);
        return buildCreditCardRepayOutput(resp);
    }

    @Override
    public void assembleTransLogAdditional(CreditCardRepayInput input, CreditCardRepayTransLogInfo transLogInfo) {
        checkCreditCardRepayInput(input);
        transLogInfo.setDeductAmount(input.getRepayAmount());
        transLogInfo.setThirdPartyChannel(CreditCardPayChannel.ALLIN_CHINAPAY);
        transLogInfo.setRealChannel(CreditCardPayChannel.ALLIN_CHINAPAY);
        transLogInfo.setMerchantId(creditRepaySelector.safetyAllInChinaPayBaseConfig().getMerchantId());
        transLogInfo.setMerchSerial(requestAssembler.serialNo());
    }

    private UserSignCardResultOutput signLogResultV2(PaymentTransInfo paymentTransBo) {
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        PaymentTransInfo.SignLog signLog = extend.getSignLog();
        AllInChinaPayCreditCardRepayBindDebitCardResultReq bindDebitCardResultReq = new AllInChinaPayCreditCardRepayBindDebitCardResultReq();
        bindDebitCardResultReq.setMerchantId(paymentTransBo.getThirdPartyMerchId());
        bindDebitCardResultReq.setSrcTradeNo(signLog.getTransId());
        AllInChinaPayCreditCardRepayBindDebitCardResultResp bindDebitCardResultResp = creditRepayClient.bindDebitCardResult(bindDebitCardResultReq);

        PaymentTransInfo record = new PaymentTransInfo();
        record.setOrderNo(paymentTransBo.getOrderNo());
        record.setResult(AllInPayBaseBuilderUtils.calcStatus(bindDebitCardResultResp.getRespStatus()).toString());

        String code = PayStringUtils.selectMsgOrNull(bindDebitCardResultResp.getBindResult(), bindDebitCardResultResp.getRespCode());
        record.setThirdPartyCode(code);
        String msg = PayStringUtils.selectMsgOrNull(bindDebitCardResultResp.getBindResultDesc(), bindDebitCardResultResp.getRespMsg());
        record.setThirdPartyMessage(msg);
        if (StringUtils.isNotBlank(code) && StringUtils.isNotBlank(msg)) {
            signLog.setStatusOriginal(code + "_" + msg);
        }
        record.setExtend(extend);
        paymentTransRepository.updateByPrimaryKeySelective(record);

        UserSignCardResultOutput output = new UserSignCardResultOutput();
        output.setStatus(TransResultStatus.valueOf(record.getResult()));
        output.setRespCode(code);
        output.setRespMsg(msg);
        return output;
    }

    private void checkCreditCardRepayInput(CreditCardRepayInput input) {
        if (input.getDeductAmount() != null && input.getDeductAmount().intValue() != input.getRepayAmount().intValue()) {
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.API_INPUT_PARAMS_NOT_FOUND, "储蓄卡实际扣款金额与信用卡实际还款金额不相等");
        }
    }

    /**
     * 渠道注册，并获取用户的渠道会员号
     */
    private UserRegisterOutput channelRegister(CreditCardPreSignCardInput input) {
        Optional<ChannelRegisterInfo> registerInfoOptional = channelRegisterRepository.getRegisterSuccessfulInfo(input.getUid(), CreditCardPayChannel.ALLIN_CHINAPAY);
        if (registerInfoOptional.isPresent()) {
            return buildUserRegisterOutput(TransResultStatus.SUCCESS, registerInfoOptional.get().getChannelUserId(), null, null);
        }

        ChannelRegisterInfo registerInfo = ChannelRegisterInfo.builder()
            .uid(input.getUid())
            .thirdPartyChannel(CreditCardPayChannel.ALLIN_CHINAPAY)
            .status(TransResultStatus.UNKNOWN)
            .build();

        AllInChinaPayCreditCardRepayMemberRegisterReq memberRegisterReq = new AllInChinaPayCreditCardRepayMemberRegisterReq();
        memberRegisterReq.setMerchantId(creditRepaySelector.safetyAllInChinaPayBaseConfig().getMerchantId());
        memberRegisterReq.setName(input.getUserName());
        memberRegisterReq.setIdNo(input.getIdNo());
        memberRegisterReq.setMobile(input.getMobile());
        AllInChinaPayCreditCardRepayMemberRegisterResp resp = creditRepayClient.memberRegister(memberRegisterReq);

        registerInfo.setTransCode(resp.getRespCode());
        registerInfo.setTransMessage(resp.getRespMsg());

        if (resp.getRespStatus() == AllInPayBaseResp.Status.SUCCESS) {
            registerInfo.setStatus(TransResultStatus.SUCCESS);
            registerInfo.setChannelUserId(resp.getMemberId());
            channelRegisterRepository.updateRegisterInfo(registerInfo);
            return buildUserRegisterOutput(TransResultStatus.SUCCESS, registerInfo.getChannelUserId(), resp.getRespCode(), resp.getRespMsg());
        } else {
            registerInfo.setStatus(TransResultStatus.FAILED);
            channelRegisterRepository.updateRegisterInfo(registerInfo);
            return buildUserRegisterOutput(TransResultStatus.FAILED, null, resp.getRespCode(), resp.getRespMsg());
        }
    }

    private CreditCardPreSignCardOutput channelSignCardV2(CreditCardPreSignCardInput input, String memberId) {
        String serialNo = requestAssembler.serialNo();
        CardBinBo cardBinBo = bankInfoService.getCardBinFromChinaPay(input.getCardNo(), CardTypeEnum.DEBIT, null);
        AllInChinaPayBaseConfig baseConfig = creditRepaySelector.safetyAllInChinaPayBaseConfig();
        AllInChinaPayCreditCardRepayBindDebitCardSubmitReq req = new AllInChinaPayCreditCardRepayBindDebitCardSubmitReq();
        req.setMemberId(memberId);
        req.setDebitCardNo(input.getCardNo());
        req.setMobile(input.getMobile());
        req.setTradeNo(serialNo);
        req.setFrontUrl(baseConfig.getFrontUrl());
        req.setMerchantId(baseConfig.getMerchantId());
        AllInChinaPayCreditCardRepayBindDebitCardSubmitResp resp = creditRepayClient.bindDebitCardSubmit(req);

        PaymentTransInfo paymentTransBo = AllInChinaPayInnerBuilder.assemblePaymentTransBo(input, resp, req, cardBinBo.getBankName(), paymentSequenceService.getPaymentTransSerialNo());
        paymentTransRepository.insert(paymentTransBo, TransType.SIGN, AsyncFlag.SYNC);
        return buildCreditCardPreSignCardOutput(resp);
    }

    private CreditCardPreSignCardOutput buildCreditCardPreSignCardOutput(AllInChinaPayCreditCardRepayBindDebitCardSubmitResp resp) {
        CreditCardPreSignCardOutput output = new CreditCardPreSignCardOutput();
        output.setStatus(AllInPayBaseBuilderUtils.calcStatus(resp.getRespStatus()));
        output.setRespCode(resp.getRespCode());
        output.setRespMsg(resp.getRespMsg());
        output.setVerifyVcode(false);
        output.setExtend(resp.getData());
        return output;
    }
}
