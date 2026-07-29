package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.Validator;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wuyichao
 */
@Component
public class BeanValidationUtil {

    @Autowired
    private Validator validator;

    public void validate(Object target) {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "target");
        validator.validate(target, bindingResult);

        if (bindingResult.hasErrors()) {
            StringBuilder sb = new StringBuilder();
            for (FieldError objectError : bindingResult.getFieldErrors()) {
                sb.append(objectError.getField())
                        .append(objectError.getDefaultMessage())
                        .append("。");
            }
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE,
                    sb.toString());
        }
    }

    public List<String> validateToList(Object target){
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "target");
        validator.validate(target,bindingResult);
        return bindingResult.getFieldErrors().stream().map(it->it.getDefaultMessage())
                .collect(Collectors.toList());
    }
}
