package cn.caijiajia.channelcore;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson.support.config.FastJsonConfig;
import com.alibaba.fastjson.support.spring.FastJsonHttpMessageConverter;

import cn.caijiajia.channelcore.buffer.core.BufferPool;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RequestHandlerMappingLoader;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.web.interceptor.HttpInInvokDetailLogInterceptor;

@Configuration
@ComponentScan(
		  basePackages={ "cn.caijiajia" } ,
		  useDefaultFilters = false ,
		  includeFilters = {
				  @ComponentScan.Filter(type=FilterType.ANNOTATION,value=Controller.class),
				  @ComponentScan.Filter(type=FilterType.ANNOTATION,value=ControllerAdvice.class),
		  }
)
public class MyWebAppConfiguration extends WebMvcConfigurationSupport{
	protected final Logger log = LoggerFactory.getLogger(getClass());
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry .addResourceHandler("/static/**","/channelcore/uploadfile/**")
		         .addResourceLocations("classpath:/static/","file:/channelcore/uploadfile");
		super.addResourceHandlers(registry);
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		ApplicationContext applicationContext = this.getApplicationContext();
		if (applicationContext != null) {
			try {
				BufferPool bufferPool = applicationContext.getBean(BufferPool.class);
				ConfigsUtil configsUtil = applicationContext.getBean(ConfigsUtil.class);
				registry.addInterceptor(new HttpInInvokDetailLogInterceptor(bufferPool,configsUtil))
					         .addPathPatterns("/api_*/**");
			} catch (Exception e) {
				log.warn("spring bean not found BufferPool",e);
			}
		}
		super.addInterceptors(registry);
	}
	
	@Override
	protected RequestMappingHandlerMapping createRequestMappingHandlerMapping() {
		return new RequestHandlerMappingLoader();
	}
	
    /**
     * configureMessageConverters与extendMessageConverters区别：
     *
     * (1)执行顺序：configureMessageConverters > extendMessageConverters
     * (2)适用场景：前者基础架构官方配置; 后者适用于外部应用自定义配置(可设置指定converter属性）
     *
     * @param converters
     */
	@Override
	protected void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
		super.configureMessageConverters(converters);
        StringHttpMessageConverter stringConverter = new StringHttpMessageConverter(StandardCharsets.UTF_8);
        stringConverter.setWriteAcceptCharset(false);
        FastJsonConfig fastJsonConfig = new FastJsonConfig();
        fastJsonConfig.setSerializerFeatures(SerializerFeature.WriteMapNullValue);
        FastJsonHttpMessageConverter fastConverter = new FastJsonHttpMessageConverter();
        List<MediaType> supportedMediaTypes = new ArrayList<>();
        supportedMediaTypes.add(MediaType.APPLICATION_JSON);
        supportedMediaTypes.add(MediaType.APPLICATION_JSON_UTF8);
        fastConverter.setSupportedMediaTypes(supportedMediaTypes);
        fastConverter.setFastJsonConfig(fastJsonConfig);
        converters.add(0,stringConverter);
        converters.add(1,fastConverter);
	}
}
