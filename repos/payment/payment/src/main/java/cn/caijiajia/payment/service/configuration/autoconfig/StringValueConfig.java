package cn.caijiajia.payment.service.configuration.autoconfig;

import cn.caijiajia.cloud.service.oss.api.serializer.SerializerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

/**
 * @author liMingLiang
 * @date 2019-08-13
 */
@Configuration
public class StringValueConfig {

    @Bean("keyBucketName")
    public String keyBucketName(@Value("${aws.s3.bucketName.chinapay.key}") String keyBucketName) {
        return keyBucketName;
    }

    @Bean("purgeJobConfigName")
    public String purgeJobConfigName(@Value("${payment.datapurge.config.name}") String purgeJobConfigName) {
        return purgeJobConfigName;
    }

    /**
     * fix 访问 oss 时报 bean 找不到问题
     * 具体报错信息如下：
     * Parameter 0 of method ossStoreService in cn.caijiajia.aliyun.service.oss.starter.OssStoreMapperAutoConfiguration required a bean of type 'cn.caijiajia.cloud.service.oss.api.serializer.SerializerFactory' that could not be found.
     *
     * The injection point has the following annotations:
     * 	- @org.springframework.beans.factory.annotation.Autowired(required=false)
     *
     *
     * Action:
     *
     * Consider defining a bean of type 'cn.caijiajia.cloud.service.oss.api.serializer.SerializerFactory' in your configuration.
     * @return
     */
    @Bean
    public SerializerFactory serializerFactoryPayment() {
        return new SerializerFactory();
    }
}
