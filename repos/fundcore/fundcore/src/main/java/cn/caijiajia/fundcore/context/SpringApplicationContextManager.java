package cn.caijiajia.fundcore.context;

import cn.caijiajia.fundcore.config.groovy.GroovyBean;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 从spring容器获取bean实例的工具类
 *
 * @author wangyue
 */
@Slf4j
@Component
public class SpringApplicationContextManager implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext context) throws BeansException {
        if (applicationContext == null) {
            applicationContext = context;
        }
    }

    /**
     * 获取applicationContext
     */
    public static ApplicationContext getApplicationContext() {
        return applicationContext;
    }

    /**
     * 获取所有的bean实例(包括java bean和groovy bean)
     */
    public static <T> List<T> getTargetService(Class<T> target) {
        List<T> targetBeanList = new ArrayList<>();
        Map<String, T> map = applicationContext.getBeansOfType(target);
        if (MapUtils.isEmpty(map)) {
            return Collections.emptyList();
        }
        for (Map.Entry<String, T> entry : map.entrySet()) {
            targetBeanList.add(entry.getValue());
        }
        return targetBeanList;
    }

    /**
     * 获取所有的groovy bean实例
     */
    public static List<Object> getGroovyTargetService() {
        Map<String, Object> map = applicationContext.getBeansWithAnnotation(GroovyBean.class);
        if (MapUtils.isEmpty(map)) {
            return Collections.emptyList();
        }
        List<Object> targetBeanList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            targetBeanList.add(entry.getValue());
        }
        return targetBeanList;
    }

    /**
     * 获取指定资方的所有groovy bean实例
     */
    public static List<Object> getGroovyTargetServiceByBank(BankEnum bankEnum) {
        Map<String, Object> map = applicationContext.getBeansWithAnnotation(GroovyBean.class);
        if (MapUtils.isEmpty(map)) {
            return Collections.emptyList();
        }
        List<Object> targetBeanList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (bankEnum.equals(entry.getValue().getClass().getAnnotation(GroovyBean.class).bank())) {
                targetBeanList.add(entry.getValue());
            }
        }
        return targetBeanList;
    }

    /**
     * 获取指定资方以及对账类型的所有groovy bean实例
     */
    public static List<Object> getGroovyTargetServiceByBank(BankEnum bankEnum, String type) {
        Map<String, Object> map = applicationContext.getBeansWithAnnotation(GroovyBean.class);
        if (MapUtils.isEmpty(map)) {
            return Collections.emptyList();
        }
        List<Object> targetBeanList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            GroovyBean groovyBean = entry.getValue().getClass().getAnnotation(GroovyBean.class);
            if (bankEnum.equals(groovyBean.bank()) && StringUtils.equals(groovyBean.type(), type)) {
                targetBeanList.add(entry.getValue());
            }
        }
        return targetBeanList;
    }

    /**
     * 获取实现了指定接口或继承了指定抽象类的所有groovy bean实例
     */
    public static <T> List<T> getGroovyTargetService(Class<T> target) {
        List<Object> beanList = getGroovyTargetService();
        List<T> groovyServiceList = null;
        if (target.isInterface()) {
            groovyServiceList = getGroovyServiceByInterface(target, beanList);
        } else {
            groovyServiceList = getGroovyServiceByAbstractClass(target, beanList);
        }
        if (CollectionUtils.isEmpty(groovyServiceList)) {
            return Collections.emptyList();
        }
        return groovyServiceList;
    }

    /**
     * 根据资方bankEnum获取实现了指定接口或继承了指定抽象类的groovy bean实例
     */
    public static <T> T getGroovyTargetService(Class<T> target, BankEnum bankEnum) {
        List<Object> beanList = getGroovyTargetServiceByBank(bankEnum);
        List<T> groovyServiceList = null;
        if (target.isInterface()) {
            groovyServiceList = getGroovyServiceByInterface(target, beanList);
        } else {
            groovyServiceList = getGroovyServiceByAbstractClass(target, beanList);
        }
        if (CollectionUtils.isEmpty(groovyServiceList)) {
            return null;
        }
        return groovyServiceList.get(0);
    }

    /**
     * 根据资方bankEnum获取实现了指定接口或继承了指定抽象类的groovy bean实例
     */
    public static <T> T getGroovyTargetService(Class<T> target, BankEnum bankEnum, String type) {
        List<T> services = getGroovyTargetServices(target, bankEnum, type);
        if (CollectionUtils.isEmpty(services)) {
            return null;
        }
        return services.get(0);
    }

    /**
     * 根据资方bankEnum获取实现了指定接口或继承了指定抽象类的groovy bean实例
     */
    public static <T> List<T> getGroovyTargetServices(Class<T> target, BankEnum bankEnum, String type) {
        List<Object> beanList = getGroovyTargetServiceByBank(bankEnum, type);
        List<T> groovyServiceList;
        if (target.isInterface()) {
            groovyServiceList = getGroovyServiceByInterface(target, beanList);
        } else {
            groovyServiceList = getGroovyServiceByAbstractClass(target, beanList);
        }
        return groovyServiceList;
    }

    /**
     * 过滤出实现了指定接口的groovy bean实例
     */
    private static <T> List<T> getGroovyServiceByInterface(Class<T> target, List<Object> beanList) {
        if (CollectionUtils.isEmpty(beanList)) {
            return Collections.emptyList();
        }
        List<T> targetBeanList = new ArrayList<>();
        for (Object bean : beanList) {
            try {
                Class<?> superClass = bean.getClass().getSuperclass();
                if (superClass == null) {
                    continue;
                }
                Class<?>[] interfaces = superClass.getInterfaces();
                if (interfaces == null || interfaces.length <= 0) {
                    continue;
                }
                List<Class<?>> interfaceList = new ArrayList<>(Arrays.asList(interfaces));
                if (interfaceList.contains(target)) {
                    targetBeanList.add((T) bean);
                }
            } catch (Exception ex) {
                log.warn("过滤出实现了指定接口的groovyBean实例发生异常，target=[{}]", target.getName());
            }
        }
        return targetBeanList;
    }

    /**
     * 过滤出继承了指定抽象类的groovy bean实例
     */
    private static <T> List<T> getGroovyServiceByAbstractClass(Class<T> target, List<Object> beanList) {
        if (CollectionUtils.isEmpty(beanList)) {
            return Collections.emptyList();
        }
        List<T> targetBeanList = new ArrayList<>();
        for (Object bean : beanList) {
            try {
                Class<?> superClass = bean.getClass().getSuperclass();
                if (superClass == null) {
                    continue;
                }
                Class<?> sperSperClass = superClass.getSuperclass();
                if (sperSperClass == null) {
                    continue;
                }
                if (sperSperClass == target) {
                    targetBeanList.add((T) bean);
                }
            } catch (Exception ex) {
                log.warn("过滤出继承了指定抽象类的groovyBean实例发生异常，target=[{}]", target.getName());
            }
        }
        return targetBeanList;
    }


}
