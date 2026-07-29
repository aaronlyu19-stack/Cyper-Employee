package cn.caijiajia.paymentengine.util;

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
 * 参数校验
 * @description: 参数校验
 * @author: wuqingwu
 * @create: 2024/08/12 11:23
 */
@Slf4j
@Component
public class ParamPropertyValidator {

    @Autowired
    private SmartValidator validator;

    /**
     * 校验入参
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
        log.warn(exception.getMessage());
        throw exception;
    }
}
