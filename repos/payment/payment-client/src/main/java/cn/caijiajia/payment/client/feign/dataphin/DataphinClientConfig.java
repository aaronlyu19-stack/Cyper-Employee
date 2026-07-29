package cn.caijiajia.payment.client.feign.dataphin;

import com.aliyuncs.dataphin.DataphinAcsClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 数仓数据源客户端配置
 *
 * @author zhaoqinghe
 */
@Configuration
public class DataphinClientConfig {

    @Value("${dataphin.regionId}")
    private String regionId;
    /**
     * endPoint
     */
    @Value("${dataphin.endPoint}")
    private String endPoint;
    /**
     * accessKey
     */
    @Value("${dataphin.accessKey}")
    private String accessKey;
    /**
     * secretKey
     */
    @Value("${dataphin.secretKey}")
    private String secretKey;

    @Bean("dataphinAcsClient")
    public DataphinAcsClient getDataphinAcsClient() {
        return DataphinAcsClient.create(regionId, endPoint, accessKey, secretKey);
    }

}
