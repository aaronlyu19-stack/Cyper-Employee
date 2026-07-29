package cn.caijiajia.accountingoperation.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

/**
 * Created by roderickWang on 1/26/16.
 */
@Service
@PropertySource("classpath:application-local.properties")
public class SpringConfigService {
    @Autowired
    private Environment env;

    //贷款订单列表排序规则
    public static final String BUCKET_KEY = "aws.s3.bucketName.loan";

    //银联对账文件存储s3桶
    public static final String BUCKET_KEY_CP = "aws.s3.bucketName.chinapay.key";

    public String getBucketName() {
        return env.getProperty(BUCKET_KEY);
    }

    public String getBucketNameCP() {
        return env.getProperty(BUCKET_KEY_CP);
    }
}
