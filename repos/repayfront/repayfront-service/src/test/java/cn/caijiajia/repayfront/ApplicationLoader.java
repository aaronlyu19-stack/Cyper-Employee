package cn.caijiajia.repayfront;

//import cn.caijiajia.consul.starter.ConsulPropertiesListener;
import cn.caijiajia.sysconfig.starter.SysConfigListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootContextLoader;
import org.springframework.context.ApplicationListener;
import org.springframework.core.io.support.SpringFactoriesLoader;

import java.lang.reflect.Field;
import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/4/29 21:49
 **/
@Slf4j
public class ApplicationLoader extends SpringBootContextLoader {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(ApplicationLoader.class);
        refreshSpringApplication(application);
        application.run(args);
    }

    public static void refreshSpringApplication(SpringApplication application) {
        try {
            log.info("ApplicationContextTool.refreshSpringApplication() start...");
            Field field = SpringApplication.class.getDeclaredField("listeners");
            field.setAccessible(true);
            List<ApplicationListener<?>> list = (List<ApplicationListener<?>>) field.get(application);
//            list.removeIf(applicationListener -> applicationListener instanceof ConsulPropertiesListener);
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
        SpringApplication application = new SpringApplication(ApplicationLoader.class);
        ApplicationLoader.refreshSpringApplication(application);
        return application;
    }
}
