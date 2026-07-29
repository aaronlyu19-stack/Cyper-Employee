package cn.caijiajia.fundcore.datapurge;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author chenlong
 * @date 2019-10-17 15:43
 */
@Configuration
public class DataPurgeConfigBean {

    @Value("${fundcore.datapurge.config.name}")
    private String purgeJobConfigName;

    @Bean("purgeJobConfigName")
    public String purgeJobConfigName(){
        return purgeJobConfigName;
    }

}
