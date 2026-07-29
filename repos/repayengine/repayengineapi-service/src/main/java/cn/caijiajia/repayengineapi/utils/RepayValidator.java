package cn.caijiajia.repayengineapi.utils;

import cn.caijiajia.tradecommon.tradeutil.Args;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.SmartValidator;

/**
 * 还款参数校验器
 * 封装 Spring Validator，提供统一的参数校验和错误信息格式化功能
 * 使用 JSR-303 Bean Validation 规范对对象进行校验
 *
 * @author wuqingwu
 * @date 2024-12-22
 */
@Slf4j
@Component
public class RepayValidator {
    @Autowired
    private SmartValidator validator;

    /**
     * 校验入参对象
     * 使用 Spring Validator 对对象进行 JSR-303 校验
     *
     * @param obj 待校验的对象
     * @throws IllegalArgumentException 当校验失败时抛出，异常信息包含所有字段的错误信息
     */
    public void validate(Object obj) {
        Args.notNull(obj, "字段校验入参不能为空");
        BindingResult bindingResult = new BeanPropertyBindingResult(obj, obj.getClass().getName());
        validator.validate(obj, bindingResult);
        if (CollectionUtils.isEmpty(bindingResult.getFieldErrors())) {
            return;
        }

        StringBuilder builder = new StringBuilder();
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            String errorMsg = fieldError.getDefaultMessage();
            if (StringUtils.isNotBlank(errorMsg)) {
                builder.append(errorMsg);
            } else {
                builder.append(fieldError.getField()).append(" > ").append(fieldError.getCode());
            }
            builder.append(";");
        }
        RuntimeException exception = new IllegalArgumentException(builder.toString());
        log.warn("参数验证异常,{},原对象:{}", exception, obj);
        throw exception;
    }

}
