package cn.caijiajia.hbloandeal.service.card.signcard.util;

import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.req.SendVCodeReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;
import org.springframework.validation.Validator;

public class VCodeSendReqValidor implements Validator {
    @Override
    public boolean supports(Class<?> clazz) {
        return SendVCodeReq.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "scene", null, "动码验证场景不能为空");
        if (errors.getErrorCount() > 0) {
            return;
        }
        SendVCodeReq sendVCodeReq = (SendVCodeReq) target;
        VCodeSceneCode vCodeSceneCode;
        try {
            vCodeSceneCode = VCodeSceneCode.valueOf(sendVCodeReq.getScene());
        } catch (IllegalArgumentException e) {
            errors.rejectValue("scene", null, "动码验证场景解析错误");
            return;
        }
        switch (vCodeSceneCode) {
            case BIND_DEBIT_CARD:
                ValidationUtils.rejectIfEmptyOrWhitespace(errors, "cardNo", null, "cardNo 不能为空");
                ValidationUtils.rejectIfEmptyOrWhitespace(errors, "mobile", null, "mobile 不能为空");
                return;
            case SIGN_DEBIT_CARD:
                ValidationUtils.rejectIfEmptyOrWhitespace(errors, "cardId", null, "cardId 不能为空");
                ValidationUtils.rejectIfEmptyOrWhitespace(errors, "mobile", null, "mobile 不能为空");
                return;
            case SWITCH_DEBIT_CARD:
            case REPAY:
                if (StringUtils.isEmpty(sendVCodeReq.getCardId())) {
                    throw new CjjClientException(ErrorResponseConstants.SELECT_REPAY_CARD_CODE, ErrorResponseConstants.SELECT_REPAY_CARD_MSG);
                }
                return;
            case LEND:
                ValidationUtils.rejectIfEmptyOrWhitespace(errors, "cardId", null, "cardId 不能为空");
                ValidationUtils.rejectIfEmptyOrWhitespace(errors, "bizType", null, "bizType 不能为空");
                return;
            case SEND_VCODE:
                return;
            case LEND_SUBMIT:
            case MY_BILL:
                ValidationUtils.rejectIfEmptyOrWhitespace(errors, "cardId", null, "cardId 不能为空");
                return;
            default:
                errors.reject(null, "无匹配的动码验证场景");
        }
    }
}
