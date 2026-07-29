package cn.caijiajia.payment.common.validator;

import cn.caijiajia.payment.common.constant.TransType;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class EnumConstraintValidator implements ConstraintValidator<TransTypeValidator,String> {

    private TransType[] transTypes;

    @Override
    public void initialize(TransTypeValidator transTypeValidator) {
        this.transTypes = transTypeValidator.transTypes();
    }

    @Override
    public boolean isValid(String o, ConstraintValidatorContext constraintValidatorContext) {
        if (transTypes == null || transTypes.length == 0 || StringUtils.isBlank(o)){
            return true;
        }
        for (int i = 0; i < transTypes.length; i++) {
            TransType transType = transTypes[i];
            if (transType.name().equals(o)){
                return true;
            }
        }
        return false;
    }
}
