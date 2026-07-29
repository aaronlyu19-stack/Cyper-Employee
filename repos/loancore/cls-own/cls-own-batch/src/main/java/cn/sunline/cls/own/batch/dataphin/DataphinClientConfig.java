package cn.sunline.cls.own.batch.dataphin;

import com.aliyuncs.dataphin.DataphinAcsClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 数仓数据源客户端配置
 * @author moruihai
 */
@Configuration
@EnableConfigurationProperties({DataphinClientProperty.class})
public class DataphinClientConfig {

    @Autowired
    private DataphinClientProperty dataphinClientProperty;

    @Bean("dataphinAcsClient")
    public DataphinAcsClient getDataphinAcsClient(){
        return DataphinAcsClient.create(dataphinClientProperty.getRegionId(),
                dataphinClientProperty.getEndpoint(),
                dataphinClientProperty.getAccessKey(),
                dataphinClientProperty.getSecretKey());
    }


}
