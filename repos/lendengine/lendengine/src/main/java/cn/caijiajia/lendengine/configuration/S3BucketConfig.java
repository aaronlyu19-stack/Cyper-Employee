package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.awsservice.S3JsonStoreMapper;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.awsservice.S3StoreMapper;
import cn.caijiajia.awsservice.S3StoreService;
import cn.caijiajia.awsservice.serializer.SerializerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.PropertyResolver;

/**
 * @Auther: handian
 * @Date: 2021/1/4 2:07 下午
 * @Description: 多个桶配置
 */
@Configuration
public class S3BucketConfig {

    private static final String URL_LE_COMMON_OSS_BUCKET_KEY = "caijiajia.aliyun.oss.objStore.bucketName";
    private static final String URL_LE_COMMON_OSS_INCR_BUCKET_KEY = "caijiajia.aliyun.oss.objStore.bucketNameInc";

    @Autowired
    private S3Service s3Service;
    @Autowired
    private PropertyResolver propertyResolver;


    @Bean
    @ConditionalOnMissingBean(SerializerFactory.class)
    public SerializerFactory serializerFactory() {
        return new SerializerFactory();
    }

    @Bean
    @ConditionalOnMissingBean(cn.caijiajia.cloud.service.oss.api.serializer.SerializerFactory.class)
    public cn.caijiajia.cloud.service.oss.api.serializer.SerializerFactory serializerFactoryOss() {
        return new cn.caijiajia.cloud.service.oss.api.serializer.SerializerFactory();
    }

    //单个桶start
    @Bean("s3StoreServiceLeCommon")
    public S3StoreService s3StoreServiceLeCommon(SerializerFactory serializerFactory) {
        return new S3StoreService(s3Service, propertyResolver.getProperty(URL_LE_COMMON_OSS_BUCKET_KEY),
                propertyResolver.getProperty(URL_LE_COMMON_OSS_INCR_BUCKET_KEY),
                serializerFactory, false);
    }

    @Bean("s3StoreMapperLeCommon")
    public S3StoreMapper s3StoreMapperLeCommon(@Qualifier("s3StoreServiceLeCommon")
                                               S3StoreService s3StoreServiceLeCommon) {
        return new S3StoreMapper(s3StoreServiceLeCommon, false, true);
    }

    @Bean("s3JsonStoreMapperLeCommon")
    public S3JsonStoreMapper s3JsonStoreMapperLeCommon(@Qualifier("s3StoreServiceLeCommon")
                                                       S3StoreService s3StoreServiceLeCommon) {
        return new S3JsonStoreMapper(s3StoreServiceLeCommon, false, true);
    }
    //单个桶end
}
