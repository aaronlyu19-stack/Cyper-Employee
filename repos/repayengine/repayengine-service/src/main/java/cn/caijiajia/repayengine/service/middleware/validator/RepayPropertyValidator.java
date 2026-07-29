package cn.caijiajia.repayengine.service.middleware.validator;

import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.util.RELog;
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
 * @author liMingLiang
 * @date 2019-05-19
 */
@Slf4j
@Component
public class RepayPropertyValidator {

    private static final RELog RE_LOG = RELog.of(log);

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
        RE_LOG.warn(exception, obj);
        throw exception;
    }

    /**
     * 降低业务异常的级别
     */
    public void validateWarn(Object obj) {
        try {
            validate(obj);
        } catch (IllegalArgumentException e) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, e.getMessage());
        }
    }

    /**
     * 返回已校验的入参
     */
    public <T> T requireVerified(T obj) {
        validate(obj);
        return obj;
    }
}
