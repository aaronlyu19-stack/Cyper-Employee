//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package cn.sunline;

import cn.sunline.common.conf.KiteInitAutoConfiguration;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.apache.commons.daemon.Daemon;
import org.apache.commons.daemon.DaemonContext;
import org.apache.commons.daemon.DaemonInitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@ComponentScan({"cn.sunline", "cn.caijiajia"})
@EnableAutoConfiguration(
    excludeName = {"org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration"}
)
@AutoConfigureAfter({KiteInitAutoConfiguration.class})
@ImportResource(
    locations = {"classpath*:config/application.xml", "classpath*:config/**/*-start.xml", "classpath*:config/**/*-context.xml", "classpath:config/**/*-deamon.xml"}
)
@RestController
@EnableScheduling
@EnableFeignClients(basePackages = {"cn.sunline", "cn.caijiajia"})
public class ServiceDaemon implements Daemon {
    private static Logger logger;
    private ConfigurableApplicationContext ctx;

    public ServiceDaemon() {
    }

    @RequestMapping({"/hello"})
    String hello() {
        return "I'm Kite!";
    }

    public void init(DaemonContext context) throws DaemonInitException, Exception {
        initLogging((String)null);
        SpringApplicationBuilder springAppBuilder = new SpringApplicationBuilder(new Class[]{ServiceDaemon.class});
        this.ctx = springAppBuilder.run(context.getArguments());
        this.ctx.registerShutdownHook();
    }

    public static void initLogging(String logFilePath) throws FileNotFoundException {
        logger = LoggerFactory.getLogger(ServiceDaemon.class);
    }

    public void start() throws Exception {
        this.ctx.start();
        logger.info("容器启动完毕！");
    }

    public void stop() throws Exception {
        logger.info("容器开始停止......");
        this.ctx.stop();
        logger.info("容器停止完毕！");
    }

    public void destroy() {
        logger.info("容器开始销毁......");
        this.ctx.close();
        logger.info("容器销毁完毕！");
    }

    public static void main(String[] args) throws FileNotFoundException {
        initLogging((String)null);
        logger.info("容器开始启动...");
        SpringApplicationBuilder springAppBuilder = new SpringApplicationBuilder(new Class[]{ServiceDaemon.class});
        logger.trace("加载ApplicationContextInitializer类.");
        Iterator var2 = springAppBuilder.application().getInitializers().iterator();

        while(var2.hasNext()) {
            ApplicationContextInitializer initializer = (ApplicationContextInitializer)var2.next();
            logger.trace("加载:" + initializer.getClass().getCanonicalName());
        }

        logger.trace("加载ApplicationListener类.");
        var2 = springAppBuilder.application().getListeners().iterator();

        while(var2.hasNext()) {
            ApplicationListener listener = (ApplicationListener)var2.next();
            logger.trace("加载:" + listener.getClass().getCanonicalName());
        }

        ConfigurableApplicationContext ctx = springAppBuilder.web(WebApplicationType.SERVLET).run(args);
        ctx.registerShutdownHook();
        logger.info("容器启动完毕！");

        try {
            Thread.sleep(50000000L);
        } catch (InterruptedException var4) {
            var4.printStackTrace();
        }

        logger.info("容器超时自动停止！");
    }

    /** @deprecated */
    @Deprecated
    public static String[] getContextFilename(String[] args) {
        List<String> list = new ArrayList();
        list.add("classpath*:config/application.xml");
        list.add("classpath*:config/**/*-start.xml");
        list.add("classpath:alone/**/*-start.xml");
        list.add("classpath*:config/**/*-context.xml");
        list.add("classpath:alone/**/*-context.xml");
        return (String[])list.toArray(new String[list.size()]);
    }
}
