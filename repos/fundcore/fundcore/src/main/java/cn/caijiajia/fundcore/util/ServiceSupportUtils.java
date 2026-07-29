package cn.caijiajia.fundcore.util;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.MonitorType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.MonitorEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.log.Log;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 服务类查找工具
 *
 * @Author wangjingyuan
 * @Date 2019-08-14 17:03
 * @Version 1.0
 **/
@Slf4j
public abstract class ServiceSupportUtils {

    /**
     * 根据资方查找相关实现类
     *
     * @param services
     * @param bank
     * @param <T>
     * @return
     */
    public static <T> T getAnalysisService(List<T> services, BankEnum bank) {
        List<T> matchedService = services.stream()
                .filter(service -> {
                    Class<?> clazz = service.getClass();
                    return clazz.isAnnotationPresent(SupportBank.class)
                            && (clazz.getAnnotation(SupportBank.class).value() == bank
                            || Lists.newArrayList(clazz.getAnnotation(SupportBank.class).supportBanks()).contains(bank));
                }).collect(toList());
        if (matchedService.size() > 1) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "存在多个相关资方类，请确认是否有效");
        } else if (matchedService.size() == 0) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未实现相关的资方类");
        } else {
            return matchedService.get(0);
        }
    }


    /**
     * 根据资方和断直连模式查找相关实现类
     *
     * @param services
     * @param bank
     * @param cutLineMode
     * @param <T>
     * @return
     */
    public static <T> T getCutLineAnalysisService(List<T> services, BankEnum bank, String cutLineMode) {
        List<T> matchedService = services.stream()
                .filter(service -> {
                    Class<?> clazz = service.getClass();
                    return clazz.isAnnotationPresent(SupportBank.class)
                            && (clazz.getAnnotation(SupportBank.class).value() == bank);
                }).filter(service -> {
                    Class<?> clazz = service.getClass();
                    return clazz.isAnnotationPresent(SupportBank.class)
                            && (StringUtils.isNotBlank(clazz.getAnnotation(SupportBank.class).cutLineMode()) && clazz.getAnnotation(SupportBank.class).cutLineMode().equals(cutLineMode));
                })
                .collect(toList());
        if (matchedService.size() > 1) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "存在多个相关资方类，请确认是否有效");
        } else if (matchedService.size() == 0) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未实现相关的资方类");
        } else {
            return matchedService.get(0);
        }
    }

    /**
     * 根据资方查找相关实现类，存在默认实现
     *
     * @param services
     * @param bank
     * @param defaultService
     * @param <T>
     * @return
     */
    public static <T> T getAnalysisService(List<T> services, BankEnum bank, T defaultService) {
        List<T> matchedService = services.stream()
                .filter(service -> {
                    Class<?> clazz = service.getClass();
                    return clazz.isAnnotationPresent(SupportBank.class)
                            && (clazz.getAnnotation(SupportBank.class).value() == bank
                            || Lists.newArrayList(clazz.getAnnotation(SupportBank.class).supportBanks()).contains(bank));
                }).collect(toList());
        if (matchedService.size() > 1) {
            log.warn("存在多个相关资方类,{}", JSONObject.toJSONString(matchedService));
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "存在多个相关资方类，请确认是否有效");
        } else if (matchedService.size() == 0) {
            return defaultService;
        } else {
            return matchedService.get(0);

        }
    }

    /**
     * 根据业务监控类型选择实现类
     *
     * @param services
     * @param monitor
     * @param <T>
     * @return
     */
    public static <T> T getMonitorService(List<T> services, MonitorEnum monitor) {
        List<T> matchedService = services.stream()
                .filter(service -> {
                    Class<?> clazz = service.getClass();
                    return clazz.isAnnotationPresent(MonitorType.class)
                            && clazz.getAnnotation(MonitorType.class).value() == monitor;
                }).collect(toList());
        if (matchedService.size() > 1) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "存在多个相关监控类，请确认是否有效");
        } else if (matchedService.size() == 0) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未实现相关的监控类");
        } else {
            return matchedService.get(0);
        }
    }

    public static <T> List<T> getServices(List<T> services, BankEnum bank) {
        return services.stream()
                .filter(service -> {
                    Class<?> clazz = service.getClass();
                    return clazz.isAnnotationPresent(SupportBank.class)
                            && (clazz.getAnnotation(SupportBank.class).value() == bank
                            || Lists.newArrayList(clazz.getAnnotation(SupportBank.class).supportBanks()).contains(bank));
                }).collect(toList());
    }
}
