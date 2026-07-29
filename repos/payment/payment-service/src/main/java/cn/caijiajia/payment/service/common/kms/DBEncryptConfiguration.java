package cn.caijiajia.payment.service.common.kms;

import cn.caijiajia.dal.jdbc.mybatis.plus.plugin.ColumnsDecryptInterceptor;
import cn.caijiajia.dal.jdbc.mybatis.plus.plugin.ColumnsEncryptInterceptor;
import cn.caijiajia.dal.jdbc.mybatis.plus.plugin.DBEncryptDecryptByKmsService;
import cn.caijiajia.kms.starter.SecretKeyClient;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author GengZhuozhuo
 * @date 2020-10-12
 */
@Configuration
public class DBEncryptConfiguration {

    /**
     * 加解密处理类
     *
     * @param secretKeyClient
     * @return
     */
    @Bean
    public DBEncryptDecryptByKmsService dbEncryptDecryptByKmsService(SecretKeyClient secretKeyClient) {
        return new DBEncryptDecryptByKmsService(PaymentConstants.KMS_ENCRYPT_CODE, secretKeyClient);
    }

    /**
     * 解密拦截器
     * @return
     */
    @Bean
    public ColumnsDecryptInterceptor columnsDecryptInterceptor() {
        return new ColumnsDecryptInterceptor();
    }

    /**
     * 加密拦截器
     * @return
     */
    @Bean
    public ColumnsEncryptInterceptor columnsEncryptInterceptor() {
        return new ColumnsEncryptInterceptor();
    }

}
