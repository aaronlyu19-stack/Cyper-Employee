package cn.caijiajia.payment.service.paychannel.fuiou;

import cn.caijiajia.fuioupay.bo.FuiouCheckCardBo;
import cn.caijiajia.fuioupay.bo.FuiouCheckCardRequestBo;
import cn.caijiajia.fuioupay.bo.FuiouRequestBo;
import cn.caijiajia.fuioupay.constant.FuioupayConstant;
import cn.caijiajia.fuioupay.service.FuioupayService;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.util.httpclientadapter.path.PayChannelPathUtils;
import cn.caijiajia.payment.service.validation.AbstractValidationService;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * @Author: YantaoSha
 * @Description:
 * @Date: Created in 上午10:16 2018/3/13
 */
@Slf4j
@Service
public class FuiouValidationService extends AbstractValidationService implements IValidattion{

    private static final String CERTIFICATION = "CERTIFICATION";
    private static final String DEFAULT_VALIDATION_BIZ_CODE = "CCREPAY";

    @Autowired
    private FuiouTransService fuiouTransService;

    @Autowired
    private FuioupayService fuioupayService;

    @Override
    public ValidationResult validateCardV2(CardValidationRequestForm form) {
        return super.validateCardV2(form);
    }

    @Override
    public ValidationResult doValidation(CardValidationRequestForm form) {
        ValidationResult validationResult = new ValidationResult();
        ValidationResultEnum status = ValidationResultEnum.FAILED;
        String message = null;

        FuiouRequestBo requestBaseBo = fuiouTransService.initRequestBo(DEFAULT_VALIDATION_BIZ_CODE, CERTIFICATION);
        FuiouCheckCardRequestBo requestBo = buildCheckCardRequestBo(requestBaseBo, form);
        validationResult.setTransSerialNo(fuiouTransService.querySerialNo());
        Map<String, Object> response = null;
        try {
            response = fuioupayService.checkCard(requestBo);
        } catch (Exception e) {
            log.warn(ErrorResponseConstants.FUIOU_CERTIFICATION_ERROR_MSG, e);
        }

        JSONObject jsonValid = (JSONObject) JSON.toJSON(response);
        if (response != null && jsonValid != null
            && FuioupayConstant.CHECK_SUCCESS_CODE.equals(jsonValid.getString(FuioupayConstant.RCD))) {
            message = jsonValid.getString(FuioupayConstant.RDESC);
            status = ValidationResultEnum.SUCCESS;
            validationResult.setThirdPartyResult(jsonValid.toString());
            validationResult.setStatusOriginal(jsonValid.getString(FuioupayConstant.RCD));
        } else {
            if (jsonValid != null) {
                message = jsonValid.getString(FuioupayConstant.RDESC);
                validationResult.setStatusOriginal(jsonValid.getString(FuioupayConstant.RCD));
            }
            validationResult.setThirdPartyResult(JSON.toJSONString(jsonValid));
        }

        validationResult.setStatus(status);
        validationResult.setMessage(message);
        return validationResult;
    }

    @Override
    public ValidationChannel getChannel() {
        return ValidationChannel.FUIOUPAY;
    }

    private FuiouCheckCardRequestBo buildCheckCardRequestBo(FuiouRequestBo requestBaseBo, CardValidationRequestForm form) {
        FuiouCheckCardRequestBo requestBo = new FuiouCheckCardRequestBo();
        requestBo.setPrivateKey(requestBaseBo.getKey());
        requestBo.setTimeout(requestBaseBo.getTimeout());
        FuiouCheckCardBo bo = new FuiouCheckCardBo();
        bo.setMchntCd(requestBaseBo.getMerchantId());
        bo.setOno(form.getCardNo());
        bo.setOssn(UUID.randomUUID().toString().substring(0,30));
        bo.setOnm(form.getName());
        bo.setOcerNo(form.getCertificateNo());

        if(CardTypeEnum.CREDIT.equals(form.getCardType())){
            requestBo.setRequestUrl(PayChannelPathUtils.fuiouCreditCardValidate());

        }else{
            requestBo.setRequestUrl(PayChannelPathUtils.fuiouDebitCardValidate());
            bo.setMno(form.getMobile());
        }

        requestBo.setParam(bo);
        return requestBo;
    }
}
