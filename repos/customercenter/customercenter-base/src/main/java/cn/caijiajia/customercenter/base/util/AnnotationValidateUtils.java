package cn.caijiajia.customercenter.base.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.lang.annotation.Annotation;
import java.util.Set;

/**
 * 验证注解信息工具类
 *
 * @author 黄士民
 * @date 2024/5/8 20:52
 */
@Slf4j
public class AnnotationValidateUtils {

    /**
     * 将 ValidatorFactory 静态缓存起来以提高性能
     */
    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    /**
     * @param obj 需要校验的class
     */
    public static <T> void validate(T obj) {
        if (obj == null) {
            throw new CjjClientException(400, "参数为空");
        }

        Validator validator = VALIDATOR_FACTORY.getValidator();
        Set<ConstraintViolation<T>> resultSet = validator.validate(obj);
        if (!resultSet.isEmpty()) {
            for (ConstraintViolation<T> cv : resultSet) {
                Annotation an = cv.getConstraintDescriptor().getAnnotation();
                if (an instanceof NotNull || an instanceof NotEmpty || an instanceof NotBlank || an instanceof Size) {
                    throw new CjjClientException(400, cv.getMessage());
                }
            }
        }
    }

}
