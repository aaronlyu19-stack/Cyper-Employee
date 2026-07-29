package cn.caijiajia.payment.service.repository.creditcardrepaypaymenttrans.impl;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.repository.creditcardrepaypaymenttrans.ICreditCardRepayPaymentTransRepository;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-01-18
 */
@Service
public class CreditCardRepayPaymentTransRepositoryImpl implements ICreditCardRepayPaymentTransRepository {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Override
    public long countByBizSerial(String bizSerial) {
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        return paymentTransMapper.countByExample(example);
    }

    @Override
    public String insert(CreditCardRepayTransLogInfo record) {
        validator.validate(record);

        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        paymentTransBo.setAmount(record.getAmount().longValue());
        paymentTransBo.setBizSerial(record.getBizSerial());
        paymentTransBo.setUid(record.getUid());
        paymentTransBo.setCardNo(record.getDebitCardNo());
        paymentTransBo.setCardType(CardTypeEnum.DEBIT.toString());
        paymentTransBo.setResult(TransResultStatus.UNKNOWN.toString());
        paymentTransBo.setThirdPartyChannel(record.getThirdPartyChannel().toString());
        paymentTransBo.setThirdPartyMerchId(record.getMerchantId());
        paymentTransBo.setThirdPartyMerchSerial(record.getMerchSerial());
        String paymentTransSerialNo = paymentSequenceService.getPaymentTransSerialNo();
        paymentTransBo.setOrderNo(paymentTransSerialNo);
        // 扩展信息
        PaymentTransInfo.CreditCardRepay creditCardRepay = new PaymentTransInfo.CreditCardRepay();
        CreditCardRepayTransLogInfo.ExtInfo extInfo = record.fetchExtInfo();
        creditCardRepay.setFeeAmount(extInfo.getFeeAmount());
        creditCardRepay.setDiscountAmount(extInfo.getDiscountAmount());
        creditCardRepay.setDeductAmount(record.getDeductAmount());
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        extend.setCreditCardRepay(creditCardRepay);
        extend.setCreditCardNo(record.getCreditCardNo());
        extend.setCreditCardName(record.getCreditCardBankName());
        extend.setDebitCardNo(record.getDebitCardNo());
        extend.setDebitCardName(record.getDebitCardBankName());

        paymentTransBo.setThirdPartyMessage(refreshCreditCardRepayTransLog(paymentTransBo.getThirdPartyMessage()));

        paymentTransRepository.insert(paymentTransBo, TransType.CREDIT_REPAY, AsyncFlag.SYNC);
        return paymentTransBo.getOrderNo();
    }

    @Override
    public void updateStatusByTransSerial(String transSerial, TransResultStatus status, String transCode, String transMessage) {
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setOrderNo(transSerial);
        if (status != null
                && !TransResultStatus.NOT_FOUND.equals(status)) {
            paymentTrans.setResult(status.toString());
        }
        if (!StringUtils.isBlank(transCode)) {
            paymentTrans.setThirdPartyCode(transCode);
        }
        paymentTrans.setThirdPartyMessage(transMessage);
        paymentTrans.setThirdPartyMessage(refreshCreditCardRepayTransLog(paymentTrans.getThirdPartyMessage()));

        int count = paymentTransMapper.updateByPrimaryKeySelective(paymentTrans);
        if (count <= 0) {
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.CREDIT_CARD_REPAY_TRANS_LOG_UPDATE_FAILURE, JSON.toJSONString(paymentTrans));
        }
    }

    @Override
    public void updateStatusByBizSerial(String bizSerial, TransResultStatus status, String transCode, String transMessage) {

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(TransType.CREDIT_REPAY.toString());

        PaymentTrans record = new PaymentTrans();
        if (status != null
                && !TransResultStatus.NOT_FOUND.equals(status)) {
            record.setResult(status.toString());
        }

        if (!StringUtils.isBlank(transCode)) {
            record.setThirdPartyCode(transCode);
        }
        record.setThirdPartyMessage(transMessage);
        record.setThirdPartyMessage(refreshCreditCardRepayTransLog(record.getThirdPartyMessage()));

        int count = paymentTransMapper.updateByExampleSelective(record, example);
        if (count <= 0) {
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.CREDIT_CARD_REPAY_TRANS_LOG_UPDATE_FAILURE, JSON.toJSONString(record));
        }
    }

    private String refreshCreditCardRepayTransLog(String thirdPartyMessage) {
        return StringUtils.left(thirdPartyMessage, 99);
    }

}
