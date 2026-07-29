package cn.caijiajia.customercenter.base.aspect;

import cn.caijiajia.customercenter.base.annotations.ChannelNotConvert;
import cn.caijiajia.customercenter.base.configuration.ChannelProperties;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.base.util.ThreadUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * 渠道转换切面
 *  客户中心新增了渠道的信息数据独立保存，如果按照上游传入的渠道直接保存，还呗的小程序、还呗APP的数据将会相互隔离。
 *  为了保证还呗的各个渠道（或者称为一级渠道）的数据一致，暂时会做一个渠道的映射，我这边会统一写一个Controller的切面，拿到参数后进行映射并重赋值
 *  切面逻辑：
 *      1. 根据方法名找到Controller方法（没有根据参数，所以不要在Controller中使用重载），查询方法参数列表，
 *          如果有@RequestParam(value = "channel")，则认为是渠道，会重新赋值；
 *      2. 如果参数是Java类，会查询类中属性，是否为String类型的channel字段，如果是也会重新赋值（再深层次的channel将不会解析）
 *  注: 不需要转换的渠道，可以使用 {@link ChannelNotConvert} 标记；
 *
 * @author 付晓飞
 * @date 2024/6/12 4:28 下午
 */
@Slf4j
@Aspect
@Component
public class ChannelConvertAspect {

    /**
     * API渠道前缀
     */
    public static final String API_CHANNEL_PREFIX = "API_";

    @Resource
    private CommonConfigs commonConfigs;

    private final Map<String, Future<Integer>> channelParamIndexMap = new ConcurrentHashMap<>();

    @Resource
    private ThreadPoolTaskExecutor commonThreadPoolTaskExecutor;

    @Pointcut("execution(* cn.caijiajia.customercenter.*.controller..*.*(..))")
    public void point() {

    }

    @Around("point()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        try {
            int paramIndex = getChannelParamIndex(joinPoint);
            if (paramIndex > -1 && paramIndex < args.length) {
                Object arg = args[paramIndex];
                if (arg.getClass() == String.class) {
                    args[paramIndex] = channelConvert((String) arg, commonConfigs.getChannelConvertMapper());
                } else if (arg instanceof BaseReq) {
                    ((BaseReq) arg).setChannel(channelConvert(((BaseReq) arg).getChannel(), commonConfigs.getChannelConvertMapper()));
                } else {
                    try {
                        Field channelField = arg.getClass().getDeclaredField("channel");
                        if (channelField.getType() == String.class && channelField.getAnnotation(ChannelNotConvert.class) == null) {
                            channelField.setAccessible(true);
                            channelField.set(arg, channelConvert((String) channelField.get(arg), commonConfigs.getChannelConvertMapper()));
                        }
                    } catch (NoSuchFieldException | IllegalAccessException e) {
                        LogUtil.info("渠道参数字段获取异常", "getChannelParamIndex", e);
                    }
                }
            }
        } catch (ExecutionException | InterruptedException e) {
            LogUtil.info("渠道参数索引获取异常", "getChannelParamIndex", e);
        }
        return joinPoint.proceed(joinPoint.getArgs());
    }

    /**
     * 渠道转换
     *    将渠道转换为对应的渠道，
     *    若渠道以 "API_" 开头，则将 "API_" 去掉
     * @param channel       上游传进来的渠道
     * @param mapper        渠道映射配置
     * @return  用户中心定义的渠道
     */
    public static String channelConvert(String channel, Map<String, ChannelProperties> mapper) {
        if (StringUtils.isBlank(channel)) {
            return channel;
        }
        if (mapper.containsKey(channel) && StringUtils.isNotBlank(mapper.get(channel).getTargetChannel())) {
            return mapper.get(channel).getTargetChannel();
        }
        if (StringUtils.startsWith(channel, API_CHANNEL_PREFIX)) {
            return StringUtils.substring(channel, 4);
        }

        String upperCase = channel.toUpperCase();
        if (mapper.containsKey(upperCase) && StringUtils.isNotBlank(mapper.get(upperCase).getTargetChannel())) {
            return mapper.get(upperCase).getTargetChannel();
        }
        return upperCase;
    }

    /**
     * 获取方法中 channel 参数的索引位置。
     *   该方法用于解析方法签名，确定方法参数中名为"channel"的参数的位置。
     *   如果已经解析过相同签名的方法，则直接从缓存中返回结果，避免重复计算。
     *   tips : Controller中不要存在重载方法；
     *          若channel作为参数，需要添加@RequestParam(value = "channel") 注解。
     *
     * @param joinPoint AOP的连接点对象，包含当前执行的方法信息。
     * @return 频道参数的索引位置，如果未找到或方法没有参数，则返回-1。
     * @throws ExecutionException 如果获取未来值时发生异常。
     * @throws InterruptedException 如果线程被中断。
     */
    private int getChannelParamIndex(ProceedingJoinPoint joinPoint) throws ExecutionException, InterruptedException {
        // 获取方法签名信息
        Signature signature = joinPoint.getSignature();
        // 获取方法所在的类
        Class declaringType = signature.getDeclaringType();
        // 用方法的简短签名作为缓存的键
        String key = signature.toShortString();
        // 如果缓存中已存在该方法签名的频道参数索引，则直接返回
        if (channelParamIndexMap.containsKey(key)) {
            return channelParamIndexMap.get(key).get();
        }
        // 创建一个Callable任务，用于计算 channel 参数的索引位置
        Callable<Integer> callable = () -> {
            // 获取方法所在的类的所有方法
            Method[] declaredMethods = declaringType.getDeclaredMethods();
            // 如果类中没有方法，直接返回-1
            if (declaredMethods.length == 0) {
                return -1;
            }
            // 获取当前执行的方法名
            String name = signature.getName();
            // 遍历所有方法，寻找与当前执行方法签名匹配的方法
            for (Method declaredMethod : declaredMethods) {
                if (declaredMethod.getName().equals(name)) {
                    // 获取方法的参数信息
                    Parameter[] parameters = declaredMethod.getParameters();
                    // 如果方法没有参数，直接返回-1
                    if (parameters.length == 0) {
                        return -1;
                    }

                    // 遍历参数，寻找名称为"channel"的参数
                    for (int j = 0; j < parameters.length; j++) {
                        Parameter parameter = parameters[j];
                        // 包含
                        if (parameter.getAnnotation(ChannelNotConvert.class) != null) {
                            continue;
                        }
                        RequestParam annotation = parameter.getAnnotation(RequestParam.class);
                        // 如果参数上有RequestParam注解且值为"channel"，返回参数索引
                        if (annotation != null && StringUtils.equals(annotation.value(), "channel")) {
                            return j;
                        }
                        if (parameter.getType().getSuperclass() == BaseReq.class) {
                            return j;
                        }
                        try {
                            Field channelField = parameter.getType().getDeclaredField("channel");
                            if (channelField.getType() == String.class && channelField.getAnnotation(ChannelNotConvert.class) == null) {
                                return j;
                            }
                        } catch (NoSuchFieldException e) {
                            LogUtil.info("渠道参数字段获取异常", "getChannelParamIndex", e);
                        }
                    }
                    // 如果找到匹配的方法，跳出循环
                    break;
                }
            }

            // 如果没有找到名称为"channel"的参数，返回-1
            return -1;
        };

        // 将callable任务提交给线程池执行，并将结果存入缓存
        channelParamIndexMap.putIfAbsent(key, ThreadUtil.submit(commonThreadPoolTaskExecutor, callable, "getChannelParamIndex", -1));
        // 从缓存中获取Future对象，通过Future对象获取callable任务的执行结果
        Future<Integer> integerFuture = channelParamIndexMap.get(key);
        // 返回方法中频道参数的索引位置
        return integerFuture.get();
    }

}
