package cn.caijiajia.payment.service.paychannel.allinpay;

import java.util.List;
import java.util.Map;

import cn.caijiajia.allinpay.bo.AllinpayInfo;
import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.allinpay.constant.AllinpayConstant;
import cn.caijiajia.allinpay.constant.TrxCodeEnum;
import cn.caijiajia.allinpay.service.AllinpayService;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.bo.allinpay.AllinPayValidationBo;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.service.validation.AbstractValidationService;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.payment.util.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by LiLinZhi
 * Date: 17/9/8
 * Time: 上午10:22
 * Version: 1.0
 */
@Slf4j
@Service
public class AllinPayValidationService extends AbstractValidationService implements IValidattion {
    private static final String DEBIT_ACCOUNT_TYPE = "00";
    private static final String CREDIT_ACCOUNT_TYPE = "02";
    private static final String VALIDRET = "VALIDRET";
    private static final String DEFAULT_VALIDATION_BIZ_CODE = "CCREPAY";

    @Autowired
    private AllinpayService allinpayService;

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Override
    public ValidationResult validateCardV2(CardValidationRequestForm form) {
        return super.validateCardV2(form);
    }

    @Override
    public ValidationResult doValidation(CardValidationRequestForm form) {
        ValidationResult validationResult = new ValidationResult();
        ValidationResultEnum status = ValidationResultEnum.FAILED;
        String message = null;

        AllinpayRequestBo requestBaseBo = allinPayTransService.allInPayConfigBound(
                DEFAULT_VALIDATION_BIZ_CODE, BizTypeEnum.CERTIFICATION);
        buildRequestBaseBo(requestBaseBo, form);
        validationResult.setTransSerialNo(requestBaseBo.getAllinpayInfo().getReqSn());
        Map<String, Object> response = null;
        try {
            response = allinpayService.callAllinpay(requestBaseBo);
        } catch (CjjException e) {
            throw e;
        } catch (Exception e) {
            throw new CjjServerException(ErrorResponseConstants.ALLIN_CERTIFICATION_ERROR_CODE,
                ErrorResponseConstants.ALLIN_CERTIFICATION_ERROR_MSG, e);
        }

        JSONObject jsonValid = (JSONObject) JSONObject.toJSON(response.get(VALIDRET));
        if (response != null && jsonValid != null
            && AllinpayConstant.SUCCESS_CODE.equals(jsonValid.getString(AllinpayConstant.RET_CODE))) {
            message = jsonValid.getString(AllinpayConstant.ERR_MSG);
            status = ValidationResultEnum.SUCCESS;
            validationResult.setThirdPartyResult(jsonValid.toString());
            validationResult.setStatusOriginal(AllinpayConstant.SUCCESS_CODE);
        } else {
            if (jsonValid != null) {
                message = jsonValid.getString(AllinpayConstant.ERR_MSG);
                validationResult.setStatusOriginal(jsonValid.getString(AllinpayConstant.RET_CODE));
            }
            validationResult.setThirdPartyResult(JSON.toJSONString(jsonValid));
        }

        validationResult.setStatus(status);
        validationResult.setMessage(message);
        return validationResult;
    }

    @Override
    public ValidationChannel getChannel() {
        return ValidationChannel.ALLINPAY;
    }

    private void buildRequestBaseBo(AllinpayRequestBo requestBaseBo, CardValidationRequestForm form) {
        String merchantId = requestBaseBo.getMerchantId();
        AllinpayInfo info = requestBaseBo.getAllinpayInfo();
        TrxCodeEnum trxType = CardTypeEnum.CREDIT.equals(form.getCardType())
            ? TrxCodeEnum.CERTIFICATION_CREDIT : TrxCodeEnum.CERTIFICATION_DEBIT;
        info.setTrxCode(trxType.getCode());
        info.setVersion(trxType.getVersion());
        info.setReqSn(merchantId + "-" + allinPayTransService.querySerialNo());

        List<Object> datas = Lists.newArrayList();
        datas.add(buildValidationBo(form, merchantId));
        requestBaseBo.setDatas(datas);
    }

    private AllinPayValidationBo buildValidationBo(CardValidationRequestForm form, String merchantId) {
        String bankName = queryBankName(form.getCardNo(), form.getCardType());
        AllinPayValidationBo validationBo = new AllinPayValidationBo();
        validationBo.setMerchantId(merchantId);
        validationBo.setBankCode(allinPayTransService.queryBankCode(bankName));
        validationBo.setSubmitTime(DateUtil.getNow(DateUtil.PATTERN));
        validationBo.setAccountType(convertAccountType(form.getCardType()));
        validationBo.setAccountNo(form.getCardNo());
        validationBo.setAccountName(form.getName());
        validationBo.setAccountProp(AllinpayConstant.DEFAULT_CERT_ACCOUNT_PROP);
        validationBo.setIdType(AllinpayConstant.DEFAULT_CERT_ID_TYPE);
        validationBo.setId(form.getCertificateNo());
        if (CardTypeEnum.DEBIT.equals(form.getCardType())) {
            validationBo.setTel(form.getMobile());
        }

        return validationBo;
    }

    private String convertAccountType(CardTypeEnum cardType) {
        String accountType = DEBIT_ACCOUNT_TYPE;
        if (CardTypeEnum.CREDIT.equals(cardType)) {
            accountType = CREDIT_ACCOUNT_TYPE;
        }

        return accountType;
    }

}
