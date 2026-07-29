package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.InitBaseParams;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * InitBaseParamsAspect - 注解（@InitBaseParams）的切面处理类；
 *
 * @author: huang_jiangling
 * @date: 2019/11/13
 **/
@Slf4j
@Aspect
@Component
public class InitBaseParamsAspect {

    private Map<String, ParamterInitor> properties;

    /**
     * 初始化操作；
     * 初始化 paramters 和 properties；
     */
    @PostConstruct
    public void init() {
        List<ParamterInitor> paramterInitors = ImmutableList.of(
                new ParamterInitor() {
                    @Override
                    public String getPropName() {
                        return "uid";
                    }

                    @Override
                    public Object getPropValue() {
                        return ParameterThreadLocal.getUid();
                    }
                },
                new ParamterInitor() {
                    @Override
                    public String getPropName() {
                        return "sessionId";
                    }

                    @Override
                    public Object getPropValue() {
                        return ParameterThreadLocal.getSessionId();
                    }
                }
        );

        properties = paramterInitors.stream().collect(Collectors.toMap(ParamterInitor::getPropName, e -> e));

    }

    @Before("@annotation(initBaseParams)")
    public void before(JoinPoint joinPoint, InitBaseParams initBaseParams) {
        Object[] args = joinPoint.getArgs();
        for (Object eachArg : args) {
            if (Objects.nonNull(eachArg)) {
                initBaseParams(eachArg);
            }
        }
    }

    private void initBaseParams(Object arg) {
        //设置Map值；
        try {
            Map<?, ?> map;
            if (arg instanceof Map && MapUtils.isNotEmpty(map = (Map<?, ?>) arg)) {
                Object firstEle = map.keySet().iterator().next();
                if (firstEle instanceof String) {
                    Map<String, Object> argMap = (Map<String, Object>) arg;
                    for (Map.Entry<String, ParamterInitor> each : properties.entrySet()) {
                        if (!argMap.containsKey(each.getKey())) {
                            argMap.put(each.getKey(), each.getValue().getPropValue());
                        }
                    }
                    return;
                }
            }
        } catch (Exception e) {
            log.warn("向map中设置初始化参数异常；", e);
        }

        //设置对象值；
        try {
            BeanInfo beanInfo = Introspector.getBeanInfo(arg.getClass());
            PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
            for (PropertyDescriptor each : propertyDescriptors) {
                if (properties.containsKey(each.getName())) {
                    Method readMethod = each.getReadMethod();
                    Object value = readMethod.invoke(arg);
                    if (isEmpty(value)) {
                        Method writeMethod = each.getWriteMethod();
                        writeMethod.invoke(arg, properties.get(each.getName()).getPropValue());
                    }
                }
            }
        } catch (IntrospectionException | IllegalAccessException | InvocationTargetException e) {
            log.warn("给对象设置初始化参数报错；", e);
        }
    }

    /**
     * 判断给定值是否为空值；
     */
    private boolean isEmpty(Object value) {
        if (Objects.isNull(value)) {
            return true;
        }
        if (value instanceof String) {
            String temp = (String) value;
            return StringUtils.isBlank(temp);
        }
        return false;
    }

    private interface ParamterInitor {

        /**
         * 获取属性名称；
         */
        String getPropName();

        /**
         * 获取属性值；
         */
        Object getPropValue();
    }
}
