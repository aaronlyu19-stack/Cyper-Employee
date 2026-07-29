package cn.caijiajia.repayengine.service.test.base;

/**
 * @desc：repayengine 应用启动主入口
 * @date：2019-07-18 16:53
 * @author：lujie
 */

import cn.caijiajia.sysconfig.starter.SysConfigListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.test.context.SpringBootContextLoader;
import org.springframework.context.ApplicationListener;
import org.springframework.core.io.support.SpringFactoriesLoader;

import java.lang.reflect.Field;
import java.util.List;


@Slf4j
public class ApplicationLoader extends SpringBootContextLoader {

    public static void main(String[] args) {
        org.springframework.boot.SpringApplication application = new org.springframework.boot.SpringApplication(ApplicationLoader.class);
        refreshSpringApplication(application);
        application.run(args);
    }

    public static void refreshSpringApplication(org.springframework.boot.SpringApplication application) {
        try {
            log.info("ApplicationContextTool.refreshSpringApplication() start...");
            Field field = org.springframework.boot.SpringApplication.class.getDeclaredField("listeners");
            field.setAccessible(true);
            List<ApplicationListener<?>> list = (List<ApplicationListener<?>>) field.get(application);
            list.removeIf(applicationListener -> applicationListener instanceof SysConfigListener);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        List<String> names = SpringFactoriesLoader.loadFactoryNames(ApplicationListener.class, classLoader);
        names.remove("cn.caijiajia.consul.starter.ConsulPropertiesListener");
        names.remove("cn.caijiajia.sysconfig.starter.SysConfigListener");
    }

    @Override
    protected org.springframework.boot.SpringApplication getSpringApplication() {
        org.springframework.boot.SpringApplication application = new org.springframework.boot.SpringApplication(ApplicationLoader.class);
        ApplicationLoader.refreshSpringApplication(application);
        return application;
    }
}
