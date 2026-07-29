package cn.caijiajia.loancore.function.util;

import org.apache.commons.collections.CollectionUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

/**
 * 参数校验工具类
 * @author wangtaotao
 */
public class ValidateUtil {

    static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    public static <T> void validate(T obj) {
        ExceptionUtils.checkArgument(obj != null);
        Validator validator = VALIDATOR_FACTORY.getValidator();
        Set<ConstraintViolation<T>> constraintViolations = validator.validate(obj);
        if(CollectionUtils.isNotEmpty(constraintViolations)){
            throw ExceptionUtils.newArgumentException(constraintViolations.stream().findFirst().get().getMessage());
        }
    }

}