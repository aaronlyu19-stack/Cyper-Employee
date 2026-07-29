package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections.CollectionUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

public class ValidateUtil {

    static final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();

    public static <T> void validate(T obj) {
        Checker.checkAndThrowException(Objects.isNull(obj), "验证参数不能为空");
        Validator validator = validatorFactory.getValidator();

        Set<ConstraintViolation<T>> constraintViolations = validator.validate(obj);

        if (CollectionUtils.isEmpty(constraintViolations)) {
            return;
        }
        String errorMsg = constraintViolations.stream().findFirst().get().getMessage();
        throw new CjjClientException(9999, errorMsg);
    }

    ;

    public static <T> void validate(Validator validator, T req) {
        if (null == validator || null == req) {
            throw new CjjClientException(9999, "验证参数不能为空");
        }
        Set<ConstraintViolation<T>> constraintViolations = validator.validate(req);
        if (constraintViolations != null && constraintViolations.size() > 0) {
            StringBuilder message = new StringBuilder();
            Iterator<ConstraintViolation<T>> it = constraintViolations.iterator();
            ConstraintViolation<T> constrainViolation = it.next();
            message
                    .append(",")
                    .append(constrainViolation.getPropertyPath().toString())
                    .append(":")
                    .append(constrainViolation.getMessage());
            String msgStr = message.substring(1);
            throw new CjjClientException(9999,
                    msgStr, new RuntimeException(msgStr));
        }
    }


}