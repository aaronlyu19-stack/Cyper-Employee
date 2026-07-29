package cn.caijiajia.payment.payconfig.init.sitinit;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.payconfig.channeltest.PayConfigConstants;
import cn.caijiajia.payment.payconfig.db.bo.S3PathInit;
import cn.caijiajia.payment.payconfig.db.tool.paychannelfield.PayChannelInfoFactory;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;

/**
 * @author liMingLiang
 * @date 2019-07-09
 */
public class PayChannelBuilder {

    private PayChannelBuilder() {
    }

    public static PayChannelInfo kuaiQianPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
                .localPath("kuaiqianpay/")
                .remotePath("https_certificate/")
                .absolutePath(PayConfigConstants.COMMON_DOCKER_PATH)
                .s3bucket(PayConfigConstants.payGwS3Bucket)
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.KUAIQIANPAY, s3PathInit)
                .addCustomizedText("terminalId", "终端号", "示例：00002012")
                .addCustomizedFileNoDownload("priKeyStoreName", "私钥证书", "示例：kuaiqiankey_10411004511201290.jks")
                .addCustomizedText("keyStorePassWord", "私钥证书密码", "示例：vpos123")
                .build();
    }

    public static PayChannelInfo allInPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
                .localPath("allinpay/")
                .remotePath("allin/")
                .absolutePath(PayConfigConstants.COMMON_DOCKER_PATH)
                .s3bucket(PayConfigConstants.paymentS3Bucket)
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.ALLINPAY, s3PathInit)
                .addCustomizedText("userName", "用户名", "示例：20029000001862804")
                .addCustomizedText("userPass", "用户密码", "用户密码")
                .addCustomizedFile("priKeyStoreName", "私钥证书", "示例：20060400000044502.p12")
                .addCustomizedText("keyStorePassWord", "私钥证书密码", "私钥证书密码")
                .addCommonFile("pubKeyStoreName", "公钥证书", "示例：allinpay-pds.cer", "allinpay-pds.cer")
                .build();
    }

    public static PayChannelInfo baiDuPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.BAIDUFULLCARDPAY, s3PathInit)
                .addCustomizedText("signKey", "签名秘钥", "示例：s5jtKWmyKZDvQR97reTeG6VUPjx7zFYZ")
                .build();
    }

    public static PayChannelInfo jdPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
                .localPath("/")
                .remotePath("jd/")
                .absolutePath(PayConfigConstants.COMMON_DOCKER_PATH)
                .s3bucket(PayConfigConstants.paymentS3Bucket)
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.JDPAY, s3PathInit)
                .addCommonFile("pubKeyStoreName", "公钥证书", "示例：npp_11_API2_pro.cer", "npp_11_API2_pro.cer")
                .addCustomizedText("agreementNo", "协议号", "示例：20180312200710329326")
                .addCustomizedText("customerNo", "客户号", "示例：360080004005374908")
                .addCustomizedFile("priKeyStoreName", "私钥证书", "示例：cert_110905778002.pfx")
                .addCustomizedText("keyStorePassWord", "私钥证书密码", "示例：666666")
                .addCustomizedText("signKey", "签名秘钥", "示例：f9dc4ee7961a570329c110e7d9bd86f4a750aa3d10dc93f8e0d2e05c7d44cd65")
                .addCustomizedText("md5key", "md5秘钥", "示例：huanbei1109057780021234")
                .build();
    }

    public static PayChannelInfo baoFooPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
                .localPath("/")
                .remotePath("baofoo/")
                .absolutePath(PayConfigConstants.COMMON_DOCKER_PATH)
                .s3bucket(PayConfigConstants.paymentS3Bucket)
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.BAOFOOPAY, s3PathInit)
                .addCustomizedText("terminalId", "终端号", "示例：43691")
                .addCustomizedFile("priKeyStoreName", "私钥证书", "示例：bfkey_1228829@43691_pri.pfx")
                .addCustomizedFile("pubKeyStoreName", "公钥证书", "示例：bfkey_1228829@43691pub.cer")
                .addCustomizedText("keyStorePassWord", "私钥证书密码", "示例：666666")
                .build();
    }

    public static PayChannelInfo lianLianPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
            .build();
        return PayChannelInfoFactory.create(PayChannelEnum.LIANLIANPAY, s3PathInit)
            .addCustomizedText("publicKey", "渠道公钥", "请输入连连支付提供的公钥")
            .addCustomizedText("privateKey", "商户私钥", "请输入本地生成的私钥")
            .build();
    }

    public static PayChannelInfo cpcnPay() {
        S3PathInit s3PathInit = new S3PathInit();
        return PayChannelInfoFactory.create(PayChannelEnum.CPCNPAY, s3PathInit)
                .build();
    }

    public static PayChannelInfo yeePay() {
        S3PathInit s3PathInit = new S3PathInit();
        return PayChannelInfoFactory.create(PayChannelEnum.YEEPAY, s3PathInit)
                .build();
    }

}
