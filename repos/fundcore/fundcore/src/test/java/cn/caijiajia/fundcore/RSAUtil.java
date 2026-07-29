package cn.caijiajia.fundcore;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;

/**
 * 美团授信申请和结果通知报文加签/验签-SHA256withRSA算法实现demo
 *
 * 算法:SHA256withRSA
 * 密钥长度:2048
 *
 * 加签:
 * 1. 加签内容:request或者response标签内所有的内容（不包含request或者response标签）;(要求:去掉不同标签间空格和换行)
 * 2. 对加签内容进行base64编码
 * 3. 签名
 * 4. 对签名结果进行base64编码
 *
 * 验签:
 * 1. 验签内容:request或者response标签内所有的内容（不包含request或者response标签）;
 * 2. 对签名进行base64解码
 * 3. 对验签内容进行base64编码
 * 4. 验签
 *
 */
public class RSAUtil {

    /** 默认编码 */
    private static final String DEFAULT_ENCODING = "UTF-8";

    /** 签名算法 */
    private static final String SIG_ALGORITHM    = "SHA256withRSA";

    private static final String LINE_BREAK       = "\r\n";

    /**银行公钥 */
    private static PublicKey           bankPublicKey;

    /**美团私钥 */
    private static PrivateKey          alipayPrivateKey;

    static {

        try {
            String merPriKey = "MIIEvwIBADANBgkqhkiG9w0BAQEFAASCBKkwggSlAgEAAoIBAQDgKui652miTJ1bBmlPEYTUePX24W5NNVIowxFgL2oSkoDo9vzcYt1zA33i9Ho9XIaJottt15Jw2IohD635/s0Bq2ji43xIyRRelvbRKhASIB6xPdgOUAhzqsuccgAZYs1n1E9rfN3L6QrEJ/XHhIfGOT1YYQo48HQgQACRr1vV8ucEFjvyRYfcamtLktq0iQARnEWCueUvm3Hep9Bxb9Cxw3CGdM0oGEPrygl0a2WbCIuIpMZxmI7vx5MMGgTCmKPHgo7V2+zHxo8SLl4YYLuo1IF0zyXCFQghewV98CWlExUR/TkjQQeSbD9nMUbBKlNpzRsX9sGPW6gWpjqhqijRAgMBAAECggEBAMLYCRoL8uFDPrLTy80SKSaVTRWdtEYfxp3vj7bO/5/M/4d+xyK4PEuwCUevwGB9f+M6TwgWjA7R6J38Bvh45LBC0RQFLw4E2VOuXDJKIVXf3U2pt5YZMn93QStmW3e1TVymSbHgAtkuYlFFenhFVc6SCiQ7lKsRNZ6igtweU/CNZCde5wLddtiXJZDUjtE6CAqlI2yVusNwqFLxuUdK1ozfJai20FU8dfsGVrHqCHmZvmNlAtnWwpykm9ojxE7UgP2ByOUX3ms8xTVkJ2TXvjIdUpcZV8ySHqStK6FCiTAM2oTtDtLEAK/KPY8sZwSi2JhMiPoMX7QHuDc9VCBfjcECgYEA+rIVX+g7ic5F2cbVtSfJ6KtwniRZAyyQ4zjd4zB1k43/8uqPhjVZU9SwuIBISzzL8Rw5jK0uJKnGFS6fM9q0ZrBi+y6ZA/y1c3dieO8QbuUBxx27s0c17lPGlOTJSs2luM936Vm7ikzPPbz1/DSgFjpaMe3OHhI0yvkjIsy9CAUCgYEA5OkiUhTXM6a3aCe881WFAR+bvpYU6wfcif5ZQCNHueoNXJrsOrAtGZTuasjPoOLbC8txr+BhJ8OS09nsEtAow9TVFx5sL18/s0dYMkZrztCbP/3lYQQzl8ArZ8dpty7WKx9qPZP5tVdAum/ILeh674ge5ufyMtkH9h/8Yb4Uc10CgYB3MeTnzMtCIkkj2l4R2/EsJxdMmYuY7r+UyZz2QDwnBAUFwnCrJwJp0V6U2qmE3Es7QGg8crrVw8Lin2Aij4HmsUbelrE6LBU56TFwvnnZwBiwS3rLKriBsGNit8TdRBnfXQVudbOtdgezGvz6BSt4ZhYsVx0BPzbKqtoB2cam4QKBgQC7Q/XtzFrZSHQWYxvyvW2Xo7IX0lO+iqniwg9lpvcQoubXcW37/RCIMwxwk2M4LR4hogeZaChTDW3anhbAtUYEHuNMjHjYsEU+dwkx5+ZeRM4dJao3GebTKETaG4ribxCKKqMRSTMpJP4xBy1uURfxSRxuriW3b1FSCoy/sW6tiQKBgQDq0tk667JJtJoJtNL8zmbzlbvRQB3kmCDNjO4KpSOXG90qh2p8vEbAy9MVwNwisbzS1gs64q38hEkmNA4S+iPWIxm6UvAoRW4Tky1LCRKxUA5E8T4kLZcmbJfJv3yGfW+CZtkP8dw8heDOa9p2khb8AYQbf2J3yXWTsRxHWTHXrg==";
            byte[] privateKeys;
            privateKeys = decodeBase64(merPriKey);
            System.out.println("privateKeys:" + privateKeys);
            PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeys);
            System.out.println("privateKeySpec:" + privateKeySpec);
            KeyFactory mykeyFactory = KeyFactory
                    .getInstance(StringUtils.substringAfter(SIG_ALGORITHM, "with"));

            alipayPrivateKey = mykeyFactory.generatePrivate(privateKeySpec);

            String bankPubkey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA4CrouudpokydWwZpTxGE1Hj19uFuTTVSKMMRYC9qEpKA6Pb83GLdcwN94vR6PVyGiaLbbdeScNiKIQ+t+f7NAato4uN8SMkUXpb20SoQEiAesT3YDlAIc6rLnHIAGWLNZ9RPa3zdy+kKxCf1x4SHxjk9WGEKOPB0IEAAka9b1fLnBBY78kWH3GprS5LatIkAEZxFgrnlL5tx3qfQcW/QscNwhnTNKBhD68oJdGtlmwiLiKTGcZiO78eTDBoEwpijx4KO1dvsx8aPEi5eGGC7qNSBdM8lwhUIIXsFffAlpRMVEf05I0EHkmw/ZzFGwSpTac0bF/bBj1uoFqY6oaoo0QIDAQAB";
            System.out.println("公钥:" + bankPubkey);
            if (bankPubkey != null || bankPubkey.trim().length() != 0) {
                byte[] pubKeys;
                pubKeys = decodeBase64(bankPubkey);
                X509EncodedKeySpec pubKeySpec = new X509EncodedKeySpec(pubKeys);
                KeyFactory kf = KeyFactory
                        .getInstance(StringUtils.substringAfter(SIG_ALGORITHM, "with"));
                bankPublicKey = kf.generatePublic(pubKeySpec);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * 报文签名。
     *
     * @param unsigned 未加密的报文。
     * @return 加密之后的报文。
     */
    public static String sign(String unsigned) {

        String signed = null;
        try {

            System.out.println("加签的数据[" + unsigned + "]");

            byte sigData[];
            byte sourceData[] = unsigned.getBytes(DEFAULT_ENCODING);

            //初始化签名
            Signature sig = Signature.getInstance(SIG_ALGORITHM);
            sig.initSign(alipayPrivateKey);
            sig.update(sourceData);

            //1. 签名
            sigData = sig.sign();
            System.out.println("Base64之前的签名[" + sigData + "]");

            //2. 对签名结果进行base64编码
            signed = new String(encodeBase64(sigData));
            System.out.println("Base64之后的签名[" + signed + "]");

        } catch (Exception e) {
            System.out.println("签名异常");
        }
        System.out.println("signed报文签名结果：====等于   " + signed);
        return signed;
    }

    /**
     * 报文验签。
     *
     * @param signed 银行的签名
     * @param unsigned 未签名的源报文
     * @return 验签是否成功
     */
    public static boolean verify(String signed, String unsigned) {

        boolean valid = false;
        try {
            byte sourceData[] = unsigned.getBytes(DEFAULT_ENCODING);

            //base64解密
            byte[] sigData = decodeBase64(signed);
            //初始化签名
            Signature sig = Signature.getInstance(SIG_ALGORITHM);
            sig.initVerify(bankPublicKey);
            sig.update(sourceData);

            //验签
            valid = sig.verify(sigData);
        } catch (Exception e) {
            System.out.println("[PointExpressRsaCertifier]签名异常");
        }

        System.out.println("valid验签结果=====  " + valid);

        return valid;

    }

    public static void main(String[] args) {


        //1. 加签内容:request或者response下面所有的内容;(要求:去掉空格和换行)
        String request = "<head><reqTimeZone>UTC+8</reqTimeZone><appId>HUANBEI</appId><function>credit.query</function><reserve/><signType>RSA</signType><inputCharset>UTF-8</inputCharset><reqTime>20190612173917</reqTime><version>1.0.0</version><reqMsgId>68baca8f66274e5181ccd7edf9c62dc2</reqMsgId></head><body><applyNo>cebt2019061200000000000000000005</applyNo></body>";
        //2. 对加签内容进行base64处理
        try {
            String signed = RSAUtil.sign(encodeBase64(request.getBytes(DEFAULT_ENCODING)));

            RSAUtil.verify(signed, encodeBase64(request.getBytes(DEFAULT_ENCODING)));
        } catch (Exception e) {
            System.out.println("签名异常");
        }

    }

    /**
     * Base64解码
     */
    public static byte[] decodeBase64(String str) {
        Base64 base64 = new Base64();
        return base64.decode(str.getBytes());
    }

    /**
     * Base64编码
     */
    public static String encodeBase64(byte[] b) {
        Base64 base64 = new Base64();
        return new String(base64.encode(b));
    }

}
