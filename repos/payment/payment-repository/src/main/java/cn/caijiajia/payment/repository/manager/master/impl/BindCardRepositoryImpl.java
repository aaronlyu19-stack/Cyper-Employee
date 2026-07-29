package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.IBindCardRepository;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * @version 1.0.0
 * @date 2021/11/24
 */
@Component
public class BindCardRepositoryImpl implements IBindCardRepository {

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Override
    public Long initSignContract(@Valid CardValidationRequestForm cardValidationItem, String thirdPartyChannel, String channelList) {
        PaymentTransInfo paymentTransInfo = buildInitPaymentTransInfo(cardValidationItem, thirdPartyChannel, channelList);
        // 1.落 payment_trans
        Long id = paymentTransRepository.insert(paymentTransInfo);
        // 2.落 trans_log
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        // 关联transLog
        String transLogTransSerial = IDUtils.genUUID();
        PaymentTransInfo.TransLog log = new PaymentTransInfo.TransLog();
        log.setTransSerial(transLogTransSerial);
        extend.setTransLog(log);
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setTransSerial(transLogTransSerial);
        transLogInfo.paymentTransInfo2TransLogInfo4Init(paymentTransInfo);
        transLogRepository.insertSelective(transLogInfo);
        return id;
    }

    @Override
    public int updateSignContract(PaymentTransInfo paymentTransInfo, TransResultStatus transResultStatus) {
        String bizSerial = paymentTransInfo.getBizSerial();
        ThirdPartyChannel thirdPartyChannel = EnumUtils.getEnum(ThirdPartyChannel.class, paymentTransInfo.getThirdPartyChannel());
        TransType transType = EnumUtils.getEnum(TransType.class, paymentTransInfo.getTransType());
        TransLog dbTransLogInfo = transLogRepository.getByBizSerialChannelTransType(bizSerial,
                paymentTransInfo.getThirdPartyChannel(), paymentTransInfo.getTransType());
        if (dbTransLogInfo == null) {
            // trans_log 不需要更新
            return paymentTransRepository.updateBizSerialTransTypeResultChannelSelective(bizSerial, transType,
                    transResultStatus, thirdPartyChannel, paymentTransInfo);
        }
        // paymentTransInfo --> updateTransLog
        TransLogInfo updateRecord = new TransLogInfo();
        // primary key
        updateRecord.setTransSerial(dbTransLogInfo.getTransSerial());
        updateRecord.paymentTransInfo2This4BindCardUpdate(paymentTransInfo);
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andTransSerialEqualTo(dbTransLogInfo.getTransSerial())
                .andResultEqualTo(transResultStatus.name());
        if (transLogRepository.updateByExampleSelective(updateRecord, transLogExample) > 0) {
            return paymentTransRepository.updateByBizSerialTransTypeSelective(bizSerial, transType,
                    paymentTransInfo);
        }
        return 0;
    }


    /**
     * 构建签约初始化记录
     *
     * @param cardValidationItem 签约四要素
     * @param thirdPartyChannel  支付渠道
     * @param channelList        渠道列表
     * @return 签约记录
     */
    private PaymentTransInfo buildInitPaymentTransInfo(CardValidationRequestForm cardValidationItem, String thirdPartyChannel, String channelList) {
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setOrderNo(cardValidationItem.getTransSerial());
        paymentTransInfo.setTransType(TransType.SIGN_CONTRACT.name());
        paymentTransInfo.setBizSerial(cardValidationItem.getBizSerial());
        paymentTransInfo.setThirdPartyMerchSerial(cardValidationItem.getMerchSerial());
        paymentTransInfo.setUid(cardValidationItem.getUid());
        paymentTransInfo.setName(cardValidationItem.getName());
        paymentTransInfo.setMobile(cardValidationItem.getMobile());
        CertificateType certificateType = cardValidationItem.getCertificateType();
        if (certificateType == null) {
            certificateType = CertificateType.ID_CARD;
        }
        paymentTransInfo.setCertificateType(certificateType.name());
        paymentTransInfo.setCertificateNo(cardValidationItem.getCertificateNo());
        paymentTransInfo.setCardType(cardValidationItem.getCardType().name());
        paymentTransInfo.setCardNo(cardValidationItem.getCardNo());
        paymentTransInfo.setBizCode(cardValidationItem.getBizCode());
        paymentTransInfo.setResult(TransResultStatus.INIT.name());
        paymentTransInfo.setThirdPartyMerchId(cardValidationItem.getMerchId());
        paymentTransInfo.setThirdPartyChannel(thirdPartyChannel);
        paymentTransInfo.setChannelList(channelList);
        // 交易记录扩展参数
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        if (CardTypeEnum.DEBIT.name().equals(paymentTransInfo.getCardType())) {
            extend.setDebitCardNo(paymentTransInfo.getCardNo());
            extend.setDebitCardName(cardValidationItem.getBankName());
        } else {
            extend.setCreditCardNo(paymentTransInfo.getCardNo());
            extend.setCreditCardName(cardValidationItem.getBankName());
        }
        // 协议签约扩展参数
        PaymentTransInfo.SignContractNoLog signContractNoLogExtend = new PaymentTransInfo.SignContractNoLog();
        signContractNoLogExtend.setPreTransSerial(paymentTransInfo.getOrderNo());
        signContractNoLogExtend.setChannelFlag((byte) 1);
        if (EventHandlerTypeEnum.YEEPAY_BATCH_SILENT_SIGN.name().equals(cardValidationItem.getRequestFlag())) {
            signContractNoLogExtend.setSilentSignFlag(true);
        }
        signContractNoLogExtend.setEventNo(cardValidationItem.getEventNo());
        extend.setSignContractNoLog(signContractNoLogExtend);
        // 关联transLog
        String transLogTransSerial = IDUtils.genUUID();
        PaymentTransInfo.TransLog log = new PaymentTransInfo.TransLog();
        log.setTransSerial(transLogTransSerial);
        extend.setTransLog(log);
        BigDecimal channelCost = cardValidationItem.getChannelCost();
        Long amount = Optional.ofNullable(channelCost).map(BigDecimal::longValue).orElse(0L);
        paymentTransInfo.setAmount(amount);
        paymentTransInfo.setAsyncFlag(AsyncFlag.SYNC);
        return paymentTransInfo;
    }
}
