package cn.caijiajia.channelcoreapi.util;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.ValidationGroups;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

/**
 * 参数校验工具类
 */
public class ValidateUtil {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    /**
     * 参数校验
     *
     * @param obj 待校验对象
     * @param <T> 待校验对象类型
     */
    public static <T> void validate(T obj) {
        if (null == obj) {
            throw new ApiBizException(ResponseEnum.PARAM_ERROR.getCode(), "验证参数不能为空");
        }
        Validator validator = VALIDATOR_FACTORY.getValidator();
        Set<ConstraintViolation<T>> constraintViolations = validator.validate(obj, ValidationGroups.getAllGroupClasses());
        if (CollectionUtils.isEmpty(constraintViolations)) {
            return;
        }
        String errorMsg = constraintViolations.stream().findFirst().map(ConstraintViolation::getMessage).orElse(null);
        throw new ApiBizException(ResponseEnum.PARAM_ERROR.getCode(), errorMsg);
    }

    /**
     * 根据指定校验组进行参数校验
     *
     * @param obj     待校验对象
     * @param groups 带校验校验组
     */
    public static <T> void validate(T obj, Class<?>[] groups) {
        if (null == obj) {
            throw new ApiBizException(ResponseEnum.PARAM_ERROR.getCode(), "验证参数不能为空");
        }
        Validator validator = VALIDATOR_FACTORY.getValidator();
        Set<ConstraintViolation<T>> constraintViolations = validator.validate(obj, groups);
        if (CollectionUtils.isEmpty(constraintViolations)) {
            return;
        }
        String errorMsg = constraintViolations.stream().findFirst().map(ConstraintViolation::getMessage).orElse(null);
        throw new ApiBizException(ResponseEnum.PARAM_ERROR.getCode(), errorMsg);
    }

    /**
     * 参数校验
     *
     * @param expression 表达式
     * @param errorMsg   错误信息
     */
    public static void checkArgument(boolean expression, String errorMsg) {
        if (!expression) {
            throw new ApiBizException(ResponseEnum.PARAM_ERROR.getCode(), errorMsg);
        }
    }

    public static void checkArgument(boolean expression, ResponseEnum responseEnum, String errorMsg) {
        if (!expression) {
            throw new ApiBizException(responseEnum.getCode(), errorMsg);
        }
    }

    public static void checkArgument(boolean expression, ResponseEnum responseEnum) {
        checkArgument(expression, responseEnum, responseEnum.getMsg());
    }

    public static Integer exception2Code(Exception exception) {
        if (exception instanceof ApiBizException) {
            return ((ApiBizException) exception).getCode();
        }
        return ResponseEnum.SYS_ERROR.getCode();
    }

    public static String exception2Message(Exception exception) {
        if (exception == null) {
            return "";
        }
        return StringUtils.left(exception.getMessage(), 128);
    }
}