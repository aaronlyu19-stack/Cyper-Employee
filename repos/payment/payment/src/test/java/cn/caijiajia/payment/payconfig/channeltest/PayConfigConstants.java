package cn.caijiajia.payment.payconfig.channeltest;

/**
 * @author liMingLiang
 * @date 2019-06-26
 */
public class PayConfigConstants {
    public static final String paymentS3Bucket = "secretkeys";
    public static final String paymentS3BucketProd = "lattebank-payment";
    public static final String paymentS3BucketDev = "lattebank-secretkeys-dev";

    public static final String payGwS3Bucket = "lattebank-fundgw-sit";
    public static final String payGwS3BucketProd = "lattebank-fundgw-prod";
    public static final String payGwS3BucketDev = "lattebank-fundgw-dev";

    public static final String COMMON_DOCKER_PATH = "/usr/local/tomcat/webapps/payment";
    public static final String COMMON_DEBUG_PATH = "projectTempFile";
}
