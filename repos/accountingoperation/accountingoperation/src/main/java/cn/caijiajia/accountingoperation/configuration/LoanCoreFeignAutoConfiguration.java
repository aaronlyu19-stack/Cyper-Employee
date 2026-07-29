package cn.caijiajia.accountingoperation.configuration;

import cn.caijiajia.feign.aspect.HttpLogControlAspect;
import cn.caijiajia.feign.autoconfigure.HttpClientConfiguration;
import cn.caijiajia.feign.autoconfigure.OkHttpConfig;
import cn.caijiajia.feign.client.CjjFeignClient;
import feign.Retryer;
import org.springframework.cloud.netflix.ribbon.RibbonAutoConfiguration;
import org.springframework.cloud.netflix.ribbon.RibbonClients;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@EnableFeignClients(
        basePackages = {"cn.sunline"}
)
@Import({CjjFeignClient.class, OkHttpConfig.class, HttpClientConfiguration.class})
@RibbonClients(
        defaultConfiguration = {RibbonAutoConfiguration.class}
)
public class LoanCoreFeignAutoConfiguration {

    public LoanCoreFeignAutoConfiguration() {
    }

    @Bean
    public Retryer feignRetryer() {
        return Retryer.NEVER_RETRY;
    }

    @Bean
    public HttpLogControlAspect feignHttpClientLogControlAspect() {
        return new HttpLogControlAspect();
    }
}
