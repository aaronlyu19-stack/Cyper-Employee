package cn.caijiajia.fundcore.util;

import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 远程调用结果转换工具类（统一异常捕获、空值处理、DTO→BO转换）
 *
 * @author 黄士民
 * @date 2025/11/3 20:13
 */
@Slf4j
public class RemoteCallConvertUtil {

    // ========================== 通用版：支持自定义转换逻辑 ==========================

    /**
     * 通用远程调用+转换（支持任意入参）
     * @param args 入参列表（可传单个/多个参数、对象）
     * @param argsLogTemplate 入参日志模板（如 "uid={}, cardId={}"，占位符{}与args顺序对应）
     * @param remoteCallSupplier Feign远程调用逻辑（Supplier：无参返回DTO，入参通过闭包传递）
     * @param convertFunction DTO→BO转换逻辑
     * @param errorMsg 异常提示信息
     * @param <DTO> 远程返回DTO类型
     * @param <BO> 内部BO类型
     * @return 转换后的BO，异常/空值返回null
     */
    public static <DTO, BO> BO callAndConvert(Object[] args,
                                              String argsLogTemplate,
                                              Supplier<DTO> remoteCallSupplier,
                                              Function<DTO, BO> convertFunction,
                                              String errorMsg) {
        try {
            // 1. 执行远程调用
            DTO dto = remoteCallSupplier.get();
            // 2. 空值判断（日志打印格式化入参）
            if (dto == null) {
                log.warn("{}，入参：{}", errorMsg, formatLog(argsLogTemplate, args));
                return null;
            }
            // 3. 转换并返回
            return convertFunction.apply(dto);
        } catch (Exception e) {
            log.warn("{}，入参：{}", errorMsg, formatLog(argsLogTemplate, args), e);
            return null;
        }
    }

    // ========================== 简化版：仅处理异常和空值 ==========================

    /**
     * 简化版：远程调用+异常处理（不做任何转换）
     * 适用场景：远程接口返回的对象可以直接使用，无需DTO→BO转换
     *
     * @param args 入参列表
     * @param argsLogTemplate 入参日志模板
     * @param remoteCallSupplier Feign调用逻辑
     * @param errorMsg 异常提示
     * @param <T> 返回类型
     * @return 远程调用结果，异常/空值返回null
     */
    public static <T> T call(Object[] args,
                            String argsLogTemplate,
                            Supplier<T> remoteCallSupplier,
                            String errorMsg) {
        try {
            // 1. 执行远程调用
            T result = remoteCallSupplier.get();
            // 2. 空值判断
            if (result == null) {
                log.warn("{}，入参：{}", errorMsg, formatLog(argsLogTemplate, args));
                return null;
            }
            // 3. 直接返回
            return result;
        } catch (Exception e) {
            log.warn("{}，入参：{}", errorMsg, formatLog(argsLogTemplate, args), e);
            return null;
        }
    }

    /**
     * 单个入参版：远程调用+异常处理
     */
    public static <T> T call(Object arg,
                            String argsLogTemplate,
                            Supplier<T> remoteCallSupplier,
                            String errorMsg) {
        return call(new Object[]{arg}, argsLogTemplate, remoteCallSupplier, errorMsg);
    }

    // ========================== 简化版：默认BeanUtils拷贝 ==========================

    /**
     * 简化版：远程调用+BeanUtils浅拷贝（支持任意入参）
     * @param args 入参列表
     * @param argsLogTemplate 入参日志模板
     * @param remoteCallSupplier Feign调用逻辑
     * @param boClass BO类对象（需有无参构造器）
     * @param errorMsg 异常提示
     * @return 转换后的BO
     */
    public static <DTO, BO> BO callAndCopyByBeanUtils(Object[] args,
                                                      String argsLogTemplate,
                                                      Supplier<DTO> remoteCallSupplier,
                                                      Class<BO> boClass,
                                                      String errorMsg) {
        return callAndConvert(
                args,
                argsLogTemplate,
                remoteCallSupplier,
                dto -> {
                    try {
                        BO bo = boClass.getDeclaredConstructor().newInstance();
                        BeanUtils.copyProperties(dto, bo);
                        return bo;
                    } catch (Exception e) {
                        log.error("DTO→BO拷贝失败，DTO类型={}，BO类型={}，入参：{}",
                                dto.getClass().getName(), boClass.getName(), formatLog(argsLogTemplate, args), e);
                        return null;
                    }
                },
                errorMsg
        );
    }

    /**
     * 简化版：远程调用+嵌套属性提取+BeanUtils拷贝（支持任意入参）
     * 适用场景：Feign返回的DTO是包装类，需要先提取内部对象再拷贝
     *
     * @param args 入参列表
     * @param argsLogTemplate 入参日志模板
     * @param remoteCallSupplier Feign调用逻辑
     * @param nestedExtractor 嵌套属性提取器（如 CardWrapper::getCardVo）
     * @param boClass BO类对象（需有无参构造器）
     * @param errorMsg 异常提示
     * @return 转换后的BO
     */
    public static <DTO, NESTED, BO> BO callAndCopyByBeanUtilsWithNested(Object[] args,
                                                                        String argsLogTemplate,
                                                                        Supplier<DTO> remoteCallSupplier,
                                                                        Function<DTO, NESTED> nestedExtractor,
                                                                        Class<BO> boClass,
                                                                        String errorMsg) {
        return callAndConvert(
                args,
                argsLogTemplate,
                remoteCallSupplier,
                dto -> {
                    try {
                        // 1. 提取嵌套对象
                        NESTED nested = nestedExtractor.apply(dto);
                        if (nested == null) {
                            log.warn("嵌套对象为空，DTO类型={}，入参：{}",
                                    dto.getClass().getName(), formatLog(argsLogTemplate, args));
                            return null;
                        }
                        // 2. 拷贝到BO
                        BO bo = boClass.getDeclaredConstructor().newInstance();
                        BeanUtils.copyProperties(nested, bo);
                        return bo;
                    } catch (Exception e) {
                        log.error("嵌套DTO→BO拷贝失败，DTO类型={}，BO类型={}，入参：{}",
                                dto.getClass().getName(), boClass.getName(), formatLog(argsLogTemplate, args), e);
                        return null;
                    }
                },
                errorMsg
        );
    }

    // ========================== 工具方法：格式化日志 ==========================

    /**
     * 格式化日志模板与入参（适配任意参数类型）
     * @param template 日志模板（如 "uid={}, name={}"）
     * @param args 入参列表
     * @return 格式化后的日志字符串
     */
    private static String formatLog(String template, Object[] args) {
        if (args == null || args.length == 0) {
            return "无";
        }
        // 替换占位符{}，处理null值和对象类型（调用toString()）
        Object[] formattedArgs = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            formattedArgs[i] = args[i] == null ? "null" : args[i].toString();
        }
        return String.format(template, formattedArgs);
    }

    // ========================== 重载方法：简化单个入参场景 ==========================

    /**
     * 单个入参快捷方法（避免手动传数组）
     */
    public static <DTO, BO> BO callAndConvert(Object arg,
                                              String argsLogTemplate,
                                              Supplier<DTO> remoteCallSupplier,
                                              Function<DTO, BO> convertFunction,
                                              String errorMsg) {
        return callAndConvert(new Object[]{arg}, argsLogTemplate, remoteCallSupplier, convertFunction, errorMsg);
    }

    /**
     * 单个入参+BeanUtils拷贝快捷方法
     */
    public static <DTO, BO> BO callAndCopyByBeanUtils(Object arg,
                                                      String argsLogTemplate,
                                                      Supplier<DTO> remoteCallSupplier,
                                                      Class<BO> boClass,
                                                      String errorMsg) {
        return callAndCopyByBeanUtils(new Object[]{arg}, argsLogTemplate, remoteCallSupplier, boClass, errorMsg);
    }


    // ========================== List转换版：支持List<DTO>→List<BO> ==========================

    /**
     * List转换版：远程调用+BeanUtils批量拷贝（支持任意入参）
     * 适用场景：Feign返回 List<DTO>，需要转换为 List<BO>
     *
     * @param args 入参列表
     * @param argsLogTemplate 入参日志模板
     * @param remoteCallSupplier Feign调用逻辑
     * @param boClass BO类对象（需有无参构造器）
     * @param errorMsg 异常提示
     * @param <DTO> 远程返回DTO类型
     * @param <BO> 内部BO类型
     * @return 转换后的BO列表，异常/空值返回空List
     */
    public static <DTO, BO> java.util.List<BO> callAndCopyListByBeanUtils(Object[] args,
                                                                          String argsLogTemplate,
                                                                          Supplier<java.util.List<DTO>> remoteCallSupplier,
                                                                          Class<BO> boClass,
                                                                          String errorMsg) {
        try {
            // 1. 执行远程调用
            java.util.List<DTO> dtoList = remoteCallSupplier.get();

            // 2. 空值判断
            if (dtoList == null || dtoList.isEmpty()) {
                log.warn("{}返回空列表，入参：{}", errorMsg, formatLog(argsLogTemplate, args));
                return Collections.emptyList();
            }

            // 3. 批量转换
            return dtoList.stream()
                    .map(dto -> {
                        try {
                            BO bo = boClass.getDeclaredConstructor().newInstance();
                            BeanUtils.copyProperties(dto, bo);
                            return bo;
                        } catch (Exception e) {
                            log.error("List元素DTO→BO拷贝失败，DTO类型={}，BO类型={}，入参：{}",
                                    dto.getClass().getName(), boClass.getName(), formatLog(argsLogTemplate, args), e);
                            return null;
                        }
                    })
                    .filter(java.util.Objects::nonNull)
                    .collect(java.util.stream.Collectors.toList());
        } catch (Exception e) {
            log.warn("{}，入参：{}", errorMsg, formatLog(argsLogTemplate, args), e);
            return Collections.emptyList();
        }
    }

}
