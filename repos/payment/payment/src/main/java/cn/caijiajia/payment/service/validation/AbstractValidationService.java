package cn.caijiajia.payment.service.validation;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.middleware.paygw.util.PayGwFunctions;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import org.apache.http.util.Args;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Map;

public abstract class AbstractValidationService extends BaseService implements IValidattion {

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private TransLogMapper transLogMapper;

	@Autowired
	private Configs configs;

	@Autowired
    private PayGwFunctions payGwFunctions;

	@Autowired
	private HbCodeConvertService hbCodeConvertService;

	public abstract ValidationResult doValidation(CardValidationRequestForm form);

	public abstract ValidationChannel getChannel();

	@Override
	public ValidationResult validateCardV2(CardValidationRequestForm form) {
		Args.notBlank(form.getPaymentTransSerial(), "paymentTransSerial");

		String message = null;

		String bizCode = form.getBizCode();
		String name = form.getName();
		String mobile = form.getMobile();
		CertificateType certificateType = form.getCertificateType();
		String certificateNo = form.getCertificateNo();
		String cardNo = form.getCardNo();
		CardTypeEnum cardType = form.getCardType();
		ValidationChannel channel = getChannel();
		String channelName = channel.toString();

		ValidationResultEnum status  = ValidationResultEnum.FAILED;
		ValidationResult validationResult = new ValidationResult();
		validationResult.setStatus(status);
		try {
			validationResult = doValidation(form);
		} catch (CjjClientException e) {
			payGwFunctions.printLog(e, channelName + "验卡普通异常");
			message = "验卡普通异常，请稍后重试";
		} catch (Exception e) {
			logger.error(channelName + "验卡系统异常", e);
			message = "验卡系统异常，请稍后重试";
		}

		//保存日志
		if(ValidationResultEnum.FAILED.equals(validationResult.getStatus())){
			message = throwMsg(form.getCardType(), validationResult.getStatusOriginal());
		}

		TransLog transLog = new TransLog();
		transLog.setTransSerial(IDUtils.genUUID());
		transLog.setOrderNo(form.getPaymentTransSerial());
		transLog.setTransType(TransType.VALIDATION_CARD.toString());
		transLog.setUid(form.getUid());
		transLog.setName(name);
		transLog.setCertificateType(certificateType.toString());
		transLog.setCertificateNo(certificateNo);
		transLog.setCardType(cardType.toString());
		transLog.setCardNo(cardNo);
		transLog.setBizCode(bizCode);
		transLog.setThirdPartyChannel(channel.toString());
		transLog.setRealChannel(channel.toString());
		transLog.setMerchDate(new Date());
		transLog.setMerchSerial(validationResult.getTransSerialNo());
		transLog.setThirdPartyResult(validationResult.getThirdPartyResult());
		transLog.setRealChannel(transLog.getThirdPartyChannel());
		transLog.setRealChannelCost(form.getChannelCost());
		transLog.setResult(ValidationResultEnum.statusToTransResult(validationResult.getStatus()).toString());
		validationResult.setMessage(message);
		transLog.setCode(validationResult.getCode());
		Integer hbCode = hbCodeConvertService.getHBCodeByRespMessage(validationResult.getStatus(), validationResult.getMessage(), getChannel().toString());
		validationResult.setHbCode(hbCode);
		validationResult.setThirdPartyMessage(validationResult.getMessage());
		transLog.setHbCode(hbCode);
		transLogMapper.insertSelective(transLog);

		return validationResult;
	}

	@SuppressWarnings("unused")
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
