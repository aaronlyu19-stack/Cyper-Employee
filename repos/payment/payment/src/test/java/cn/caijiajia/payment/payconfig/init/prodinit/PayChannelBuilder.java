package cn.caijiajia.payment.payconfig.init.prodinit;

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
                .s3bucket(PayConfigConstants.payGwS3BucketProd)
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.KUAIQIANPAY, s3PathInit)
                .addCustomizedText("terminalId", "终端号", "示例：13198114")
                .addCustomizedFileNoDownload("priKeyStoreName", "私钥证书", "示例：kuaiqiankey_81231006051155190.jks")
                .addCustomizedText("keyStorePassWord", "私钥证书密码", "示例：vpos123")
                .build();
    }

    public static PayChannelInfo allInPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
                .localPath("allinpay/")
                .remotePath("allin/")
                .absolutePath(PayConfigConstants.COMMON_DOCKER_PATH)
                .s3bucket(PayConfigConstants.paymentS3BucketProd)
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.ALLINPAY, s3PathInit)
                .addCustomizedText("userName", "用户名", "示例：20029000002006804")
                .addCustomizedText("userPass", "用户密码", "用户密码")
                .addCustomizedFile("priKeyStoreName", "私钥证书", "示例：20029000002006804.p12")
                .addCustomizedText("keyStorePassWord", "私钥证书密码", "示例：111111")
                .addCommonFile("pubKeyStoreName", "公钥证书", "示例：allinpay-pds.cer", "allinpay-pds.cer")
                .build();
    }

    public static PayChannelInfo baiDuPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.BAIDUFULLCARDPAY, s3PathInit)
                .addCustomizedText("signKey", "签名秘钥", "签名秘钥")
                .build();
    }

    public static PayChannelInfo jdPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
                .localPath("/")
                .remotePath("jd/")
                .absolutePath(PayConfigConstants.COMMON_DOCKER_PATH)
                .s3bucket(PayConfigConstants.paymentS3BucketProd)
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.JDPAY, s3PathInit)
                .addCommonFile("pubKeyStoreName", "公钥证书", "示例：npp_11_API2_pro.cer", "npp_11_API2_pro.cer")
                .addCustomizedText("agreementNo", "协议号", "示例：2017111500248795724")
                .addCustomizedText("customerNo", "客户号", "示例：360080004005374908")
                .addCustomizedFile("priKeyStoreName", "私钥证书", "示例：cert_110600300.pfx")
                .addCustomizedText("keyStorePassWord", "私钥证书密码", "示例：666666")
                .addCustomizedText("signKey", "签名秘钥", "示例：9c---7d")
                .addCustomizedText("md5key", "md5秘钥", "示例：huanbei5678")
                .build();
    }

    public static PayChannelInfo baoFooPay() {
        S3PathInit s3PathInit = S3PathInit.builder()
                .localPath("/")
                .remotePath("baofoo/")
                .absolutePath(PayConfigConstants.COMMON_DOCKER_PATH)
                .s3bucket(PayConfigConstants.paymentS3BucketProd)
                .build();
        return PayChannelInfoFactory.create(PayChannelEnum.BAOFOOPAY, s3PathInit)
                .addCustomizedText("terminalId", "终端号", "示例：32301")
                .addCustomizedFile("priKeyStoreName", "私钥证书", "示例：985052-withhold_pri.pfx")
                .addCustomizedFile("pubKeyStoreName", "公钥证书", "示例：bfkey_985052@@32301.cer")
                .addCustomizedText("keyStorePassWord", "私钥证书密码", "示例：666666")
                .build();
    }
}
