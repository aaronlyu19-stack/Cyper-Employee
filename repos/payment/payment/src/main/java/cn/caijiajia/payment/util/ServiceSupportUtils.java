package cn.caijiajia.payment.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.annotaion.SupportChannel;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import com.google.common.collect.Lists;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 服务类查找工具
 */
public abstract class ServiceSupportUtils {

    /**
     * 根据渠道方查找相关实现类
     *
     * @param services
     * @param payChannel
     * @param <T>
     * @return
     */
    public static <T> T getAnalysisService(List<T> services, PayChannelEnum payChannel) {

        List<T> matchedService = services.stream()
                .filter(service -> {
                    Class<?> clazz = service.getClass();
                    return clazz.isAnnotationPresent(SupportChannel.class)
                            && clazz.getAnnotation(SupportChannel.class).value() == payChannel;
                }).collect(toList());

        if (matchedService.size() > 1) {
            throw new CjjServerException(ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_CODE, ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_MSG);
        } else if (matchedService.size() == 0) {
            throw new CjjServerException(ErrorResponseConstants.SYSTEM_ERROR_SERVICE_NOT_IMPL_CODE, ErrorResponseConstants.SYSTEM_ERROR_SERVICE_NOT_IMPL_MSG);
        } else {
            return matchedService.get(0);
        }
    }

    /**
     * 根据资方查找相关实现类，存在默认实现
     *
     * @param services
     * @param payChannel
     * @param defaultService
     * @param <T>
     * @return
     */
    public static <T> T getAnalysisService(List<T> services, PayChannelEnum payChannel, T defaultService) {
        List<T> matchedService = services.stream()
                .filter(service -> {
                    Class<?> clazz = service.getClass();
                    return clazz.isAnnotationPresent(SupportChannel.class)
                            && (clazz.getAnnotation(SupportChannel.class).value() == payChannel
                            || Lists.newArrayList(clazz.getAnnotation(SupportChannel.class).supportChannels()).contains(payChannel));
                }).collect(toList());
        if (matchedService.size() > 1) {
            throw new CjjServerException(ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_CODE, ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_MSG);
        } else if (matchedService.size() == 0) {
            return defaultService;
        } else {
            return matchedService.get(0);

        }
    }

}
