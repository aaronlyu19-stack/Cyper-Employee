package cn.caijiajia.customercenter.base.util;

import org.springframework.beans.BeansException;
import org.springframework.boot.web.servlet.context.AnnotationConfigServletWebServerApplicationContext;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * spring bean 工具类
 *
 * @author 付晓飞
 * @date 2024/4/25 4:05 下午
 */
@Component
public class SpringBeanUtil implements ApplicationContextAware {

    private static ApplicationContext context;

    /**
     * 获取所有匹配给定类型的bean的映射。
     *
     * @param clazz 指定的bean类型。
     * @param <T>   泛型参数，指定要获取的bean的类型。
     * @return 一个包含所有匹配bean的映射，其中bean的名称作为键，bean的实例作为值。
     */
    public static <T> Map<String, T> getBeans(Class<T> clazz) {
        // 从ApplicationContext中获取所有指定类型的bean的映射
        return context.getBeansOfType(clazz);
    }

    /**
     * 从当前上下文中获取指定类型的Bean实例。
     *
     * @param clazz 需要获取的Bean的类类型。
     * @return 返回与给定类类型匹配的Bean实例。如果找不到匹配的Bean，则会抛出异常。
     */
    public static <T> T getBean(Class<T> clazz) {
        return context.getBean(clazz);
    }

    /**
     * 通过名称和类型获取Bean实例。
     *
     * @param name  要获取的Bean的名称。
     * @param clazz 要获取的Bean的类型。
     * @param <T>   获取的Bean的类型。
     * @return 返回与给定名称和类型匹配的Bean实例。
     */
    public static <T> T getBean(String name, Class<T> clazz) {
        return context.getBean(name, clazz);
    }

    /**
     * 通过名称获取Bean实例。
     *
     * @param name 要获取的Bean的名称。
     * @return 返回与给定名称匹配的Bean实例。如果找不到匹配的Bean，则返回null。
     */
    public static Object getBean(String name) {
        return context.getBean(name);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    /**
     * 注册别名
     *
     * @param clazz 需要注册别名的类类型
     * @param alias 别名
     * @Throws IllegalStateException ConfigurableBeanFactory 未注入进来
     * @Throws IllegalStateException 类类型对应的 bean 不存在或者不唯一
     */
    public void registerAlias(Class<?> clazz, String alias) {
        if (!(context instanceof AnnotationConfigServletWebServerApplicationContext)) {
            throw new IllegalStateException("AnnotationConfigServletWebServerApplicationContext is null");
        }
        final Map<String, ?> type = context.getBeansOfType(clazz);
        if (type == null || type.size() != 1) {
            throw new IllegalStateException(clazz.getSimpleName() + "is null or not unique");
        }
        type.keySet().stream().findFirst()
                .ifPresent(beanName -> ((AnnotationConfigServletWebServerApplicationContext) context).registerAlias(beanName, alias));
    }
}
