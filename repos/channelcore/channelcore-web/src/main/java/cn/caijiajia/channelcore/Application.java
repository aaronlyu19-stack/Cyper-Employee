package cn.caijiajia.channelcore;

import cn.caijiajia.channelcore.web.RequestContextListenerProcess;
import cn.caijiajia.dal.jdbc.core.datasource.DataSourceAutoConfiguration;
import cn.caijiajia.dal.jdbc.mybatis.starter.MybatisAutoConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationExcludeFilter;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.context.TypeExcludeFilter;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.RequestContextListener;
@SpringBootApplication
(
   exclude = {
		   // 防止重复加载 ,请见cn.caijiajia.channelcore.config.MybatisAutoDecortorConfiguration@Import
		   DataSourceAutoConfiguration.class,MybatisAutoConfiguration.class,SecurityAutoConfiguration.class
	}
)
@ComponentScan(
		basePackages = {"cn.caijiajia","cn.sunline.cls.param.sdk","cn.caijiajia.flowtrace"},
	    excludeFilters = {
	    		@ComponentScan.Filter(type=FilterType.ANNOTATION,value=Controller.class),
	    		@ComponentScan.Filter(type=FilterType.ANNOTATION,value=ControllerAdvice.class),
	    		@ComponentScan.Filter(type =FilterType.CUSTOM, classes = { TypeExcludeFilter.class }),
	    		@ComponentScan.Filter(type =FilterType.CUSTOM, classes = { AutoConfigurationExcludeFilter.class })
			  }
		)
@ImportResource(locations={
		"classpath*:/api/applicationContext.xml",
		"classpath*:/spring/applicationContext.xml",
		"classpath*:/spring/applicationContext-rabbitmq.xml",
		"classpath*:/spring/applicationContext-bizflow.xml",
		"classpath*:/spring/applicationContext-pipeline.xml",
		"classpath:applicationContext-loan-proxy.xml"
})
@EnableFeignClients(basePackages = {"cn.caijiajia","cn.sunline"})
@Slf4j
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
public class Application {
	
	@ConditionalOnMissingBean(RequestContextListener.class)
	@Bean
	public RequestContextListener requestContextListener() {
		return new RequestContextListenerProcess() ;
	} ;
	
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(Application.class);
        application.setBannerMode(Banner.Mode.LOG);
        application.run(args);
        log.info("服务启动成功");
    } ;
    
}
