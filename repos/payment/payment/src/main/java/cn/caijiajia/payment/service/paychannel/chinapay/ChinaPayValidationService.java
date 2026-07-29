package cn.caijiajia.payment.service.paychannel.chinapay;

import cn.caijiajia.chinapay.client.service.ChinaPayService;
import cn.caijiajia.chinapay.client.vo.ChinaPayCardValidationResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.domain.dto.validation.ValidationLog;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.middleware.paygw.util.PayGwFunctions;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

@Service
public class ChinaPayValidationService extends BaseService implements IValidattion {

    private static ImmutableMap<CertificateType, String> certificateTypeMap;
    private static ImmutableMap<CardTypeEnum, String> cardTypeMap;
    private static Logger logger = LoggerFactory.getLogger(ChinaPayValidationService.class);

    static {
        ImmutableMap.Builder<CertificateType, String> builder = ImmutableMap.builder();
        builder.put(CertificateType.ID_CARD, "01");
        builder.put(CertificateType.OFFICER, "02");
        builder.put(CertificateType.PASSPORT, "03");
        builder.put(CertificateType.HOME_RETURN, "04");
        builder.put(CertificateType.TAIWAN_MTP, "05");
        builder.put(CertificateType.POLICE, "06");
        builder.put(CertificateType.SOLDIER, "07");
        builder.put(CertificateType.OTHERS, "99");
        certificateTypeMap = builder.build();
    }

    static {
        ImmutableMap.Builder<CardTypeEnum, String> builder = ImmutableMap.builder();
        builder.put(CardTypeEnum.CREDIT, "1");
        builder.put(CardTypeEnum.DEBIT, "0");
        cardTypeMap = builder.build();
    }

    @Autowired
    private ChinaPayService chinaPayService;

    @Autowired
    private Configs configs;

    @Autowired
    private PayGwFunctions payGwFunctions;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @Override
    public ValidationResult validateCardV2(CardValidationRequestForm form) {

        String message = null;

        String bizCode = form.getBizCode();
        String name = form.getName();
        String mobile = form.getMobile();
        CertificateType certificateType = form.getCertificateType();
        String certificateNo = form.getCertificateNo();
        String cardNo = form.getCardNo();
        CardTypeEnum cardType = form.getCardType();

        ChinaPayCardValidationResponse cardValidationResponse = new ChinaPayCardValidationResponse();

        ValidationResultEnum status = ValidationResultEnum.FAILED;
        ValidationLog validationLog = new ValidationLog();
        try {
            cardValidationResponse = chinaPayService.cardValidation(name, cardNo,
                    cardTypeMap.get(cardType), certificateTypeMap.get(certificateType), certificateNo, mobile);
            validationLog.setThirdPartyResult(JSON.toJSONString(cardValidationResponse));
        } catch (CjjClientException e) {
            payGwFunctions.printLog(e, "银联绑卡普通异常");
            message = "银联绑卡普通异常";
        } catch (Exception e) {
            logger.error("银联绑卡系统异常", e);
            message = "银联绑卡系统异常";
        }

        //保存日志
        if (!"0000".equals(cardValidationResponse.getCode())) {
            message = throwMsg(form.getCardType(), cardValidationResponse.getCode());
        } else {
            status = ValidationResultEnum.SUCCESS;
        }

        // todo-gzz: 验卡有轮询落trans_log流水记录
        TransLog transLog = new TransLog();
        transLog.setTransSerial(IDUtils.genUUID());
        transLog.setOrderNo(form.getPaymentTransSerial());
        transLog.setTransType(TransType.VALIDATION_CARD.toString());
        transLog.setUid(form.getUid());
        transLog.setName(form.getName());
        transLog.setCertificateType(form.getCertificateType().toString());
        transLog.setCertificateNo(form.getCertificateNo());
        transLog.setCardType(form.getCardType().toString());
        transLog.setCardNo(form.getCardNo());
        transLog.setBizCode(form.getBizCode());
        transLog.setThirdPartyChannel(ThirdPartyChannel.CHINAPAY.toString());
        transLog.setRealChannel(transLog.getThirdPartyChannel());
        transLog.setRealChannelCost(form.getChannelCost());
        transLog.setMerchDate(new Date());
        transLog.setThirdPartyResult(JSON.toJSONString(cardValidationResponse));
        if (PayStatus.FAILED.toString().equals(status.toString())) {
            transLog.setResult(TransResultStatus.FAILED.toString());
        } else {
            transLog.setResult(TransResultStatus.SUCCESS.toString());
        }
        transLog.setMessage(message);
        Integer hbCode = hbCodeConvertService.getHBCodeByRespMessage(ValidationResultEnum.valueOf(transLog.getResult()), cardValidationResponse.getMessage(), ValidationChannel.CHINAPAY.name());
        transLog.setHbCode(hbCode);
        transLogMapper.insertSelective(transLog);

        ValidationResult validationResult = ValidationResult.builder()
                .status(status)
                .message(message)
                .hbCode(hbCode)
                .thirdPartyMessage(cardValidationResponse.getMessage())
                .build();
        if (cardValidationResponse != null) {
            validationResult.setRetCode(cardValidationResponse.getCode());
        }

        return validationResult;
    }

    @SuppressWarnings("Duplicates")
    private String throwMsg(CardTypeEnum cardType, String code) {
        Map validationMsg = configs.getValidationMsg();
        Map cardMsg = (Map) validationMsg.get(cardType.toString());
        String msg = (String) cardMsg.get("default");
        if (cardMsg.containsKey(code)) {
            msg = (String) cardMsg.get(code);
        }

        return msg;
    }

    @Override
    public ValidationResult preValidationCardV2(CardValidationRequestForm form) {
        throw new RuntimeException();
    }

    @Override
    public ValidationResult resumeValidationCardV2(CardValidationRequestForm form) {
        throw new RuntimeException();
    }

}
