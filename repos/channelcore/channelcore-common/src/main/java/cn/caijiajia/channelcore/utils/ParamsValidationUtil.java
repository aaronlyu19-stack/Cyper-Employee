package cn.caijiajia.channelcore.utils;

import cn.caijiajia.channelcore.entity.webvo.BeanValidMsg;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 功能描述：请求参数校验工具类；使用javax.validation校验
 *
 * @author xiayu
 * @date 2024/8/14 10:52
 */
public class ParamsValidationUtil {
    /**
     * 验证给定对象是否符合Java Bean验证约束
     *
     * @param obj 要验证的对象
     * @return 返回一个包含验证错误信息的列表，如果对象有效，则列表为空
     */
    public static <T> void validate(T obj) {
        // 创建一个默认的验证器工厂
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        // 使用验证器验证对象，返回违反约束的集合
        Set<ConstraintViolation<T>> constraintViolations = validator.validate(obj);

        // 将约束违反转换为BeanValidMsg对象的列表，并返回
        List<BeanValidMsg> beanValidMsgList = constraintViolations.stream().map((input -> BeanValidMsg.builder()
                .field(input.getPropertyPath().toString())
                .desc(input.getMessage())
                .build())).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(beanValidMsgList)) {
            return;
        }
        dealCheckMsg(beanValidMsgList);
    }



    /**
     * 处理校验消息
     *
     * 本函数的目的是根据传入的校验消息列表和白名单，筛选出不在白名单内的校验消息，
     * 并将它们的字段名和描述拼接成字符串，如果字符串不为空，则抛出异常。
     *
     * @param beanValidMsgs 校验消息列表，包含需要处理的校验消息。
     */
    public static void dealCheckMsg(List<BeanValidMsg> beanValidMsgs) {
        int size = beanValidMsgs.size();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++) {
            BeanValidMsg validMsg = beanValidMsgs.get(i);
            // 将字段名和描述拼接到StringBuilder中
            sb.append(validMsg.getField()).append(":")
                    .append(validMsg.getDesc());
            if (i != size - 1) {
                sb.append("__");
            }
        }
        if (StringUtils.isNotEmpty(sb.toString())) {
            Checker.throwClientException(ChannelBusinessErrorEnum.PARAM_ERROR, sb.toString());
        }
    }

}
