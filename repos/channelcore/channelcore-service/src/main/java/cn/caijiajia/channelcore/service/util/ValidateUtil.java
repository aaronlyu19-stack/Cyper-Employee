package cn.caijiajia.channelcore.service.util;

import cn.caijiajia.channelcore.entity.webvo.BeanValidMsg;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import org.apache.commons.collections.CollectionUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class ValidateUtil {

    static final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();

    public static <T> void validate(T obj) {
        if(null==obj){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "验证参数不能为空");
        }
        Validator validator = validatorFactory.getValidator();

        Set<ConstraintViolation<T>> constraintViolations = validator.validate(obj);

        if(CollectionUtils.isEmpty(constraintViolations)){
            return;
        }
        String errorMsg=constraintViolations.stream().findFirst().get().getMessage();
        throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), errorMsg);
    } ;

    public static <T> void validate (Validator validator , T req) {
    	if (null == validator || null == req) 
    		throw new BizException (ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"验证参数不能为空") ;
    	Set<ConstraintViolation<T>> constraintViolations = validator.validate(req);
    	if (constraintViolations != null && constraintViolations.size() > 0) {
			StringBuilder message = new StringBuilder();
            Iterator<ConstraintViolation<T>> it=constraintViolations.iterator();
            ConstraintViolation<T> constrainViolation=it.next();
            message
                    .append(",")
                    .append(constrainViolation.getPropertyPath().toString())
                    .append(":")
                    .append(constrainViolation.getMessage());
			String msgStr = message.substring(1) ;
			throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), 
					msgStr , new RuntimeException(msgStr) );
		}
    } ;
    
    public static boolean isWhiteListHit(BeanValidMsg validMsg, List<String> whiteList) {
        if (CollectionUtils.isNotEmpty(whiteList)) {
            return CollectionUtils.isNotEmpty(whiteList) && whiteList.contains(validMsg.getField());
        } else {
            return false;
        }
    }

//    public static void dealCheckMsg(List<BeanValidMsg> beanValidMsgs, List<String> whiteList) {
//        StringBuilder sb = new StringBuilder();
//        for (BeanValidMsg validMsg : beanValidMsgs) {
//            if (!ValidateUtil.isWhiteListHit(validMsg, whiteList)) {
//                sb.append(validMsg.getField()).append(":")
//                        .append(validMsg.getDesc()).append("__");
//            }
//        }
//        if (StringUtils.isNotEmpty(sb.toString())) {
//            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), ErrorResponseConstants.APPLY_VALIDATE_BASE_ERROR_MSG + sb.toString());
//        }
//    }

}