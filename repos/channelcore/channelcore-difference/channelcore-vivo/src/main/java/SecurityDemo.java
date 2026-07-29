import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoInDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.web.filter.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

public class SecurityDemo {
//
//    public static void main(String[] args) {
//        try {
//            //vivo请求解密
//            //VIVO公钥
//            String vivoPublicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDg45u5WBGpzopHP9bl73vcb4fkMl3V/dpIXXJ3xmAX8xx/4TMxazTzAgilZV9Umni8XxcHkO+RxQIE38ZAQc7nGD23LmGXJ2xXhExhg+ScEMytOEZJ/jz0dngrjpjB8G54vLFGnmT5WI02sJdmmtJDSW/DlGyglcbCN34GcIzFWwIDAQAB";
//            //数禾私钥
//            String shuhePrivateKey = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBALGBw3Kz0BXHeqOkXL6T95SnQG8mR79mE5Tekmm2VEfhbmnoYinq7GJiHTHtVbE5Eec6RaLSd2QjH5Uq+eEI0AdAGMoJLInz2fw9t2iaCHuX8DiqONwbNpClJFdAG2R2v6ka7j1PPI6IQzxBQ4IDwVjYHa5WMhWJy6mBRMO2fPDBAgMBAAECgYA3QN1F5xLutJlINvFnoUd/zlAQSSosOen+fQm2Pjsd5N4puVxVD/tk5IWR9P6nm8wm3cyvUjQ3x3cdR7NgiQ23rwz6ob3sfzJuEmTMQyZVcgBpklYWZCcGZsGR8LbgRnd47BXT6l8tajNbj6+bYrWGwZCvRbyvE74LSlzrb4u0AQJBAOObc6BIevfkV9GzboB96HKRMwRoXHmXcivgmUFH5GBSNZcSxzuTfE408X4arvPisKR5ykukgMwgG5HN6OUgxZkCQQDHpmB3Cgdj+rI3LFn5lYKTuqKgZcXG//cl1s7VJzcJFBwhFkqBDJAAOGJqrJnPNKy7E4Qvv7d4ou7PCPP10C1pAkEA0wjGe53YjlHk7yVcVrznMprYX8TXwVGfZXl4/6NF590xnSKnIeEMx4KlStQ41R6hw868t8gON7WpelYeE5yAOQJAZxnwbwjq0CLCreNlg5JGIGwdV5+3BxFgXFYV8dWSgkm0TRHp38LRCowTpusDcxHMsb9eYBotcUsS8C+7bJHZIQJASDl5rqxxbv7DaDXRFMlGlZDo9xErhSMI/GbcNwEk4z83SAuZIecfqaSmVOg96IyO+NwEhaGVTUAG6Q5uOYaOIg==";
//            VivoInDTO reqBody = VivoInDTO.builder().build();
//            reqBody.setSign("eFbbsEbNBOwwLFvH2EKpmOcA7OAFSByN7wW5v6z/MJT6fjHp6y0B9eKDvtCB5w/UXHi5425x6VRxC1TF2C9vrYFx4QeZ0wkEEIz/9iLXnHrXiOiaYK97MCaNeZB5EexCqwEpIzncIPQfyKXzLXesU2JugAMX7PE0P6S3H+tm/Us=");
//            reqBody.setEncoding("UTF-8");
//            reqBody.setEncryptType("AES");
//            reqBody.setEncryptKey("T/w9xvVbJ388XnYoQCUKtKqTqdO+GcOZPqwQ2lld+oiwx1nAvphDCpwjPIpaID/8B9v8MJxvXFA99ywU6NAn4GMZW9wMl95Q5p2bVllTaNCa4NtWCva4mhPE4LU/3vp2taUpxqKd+yQfGozSkE1+G6BNYjMaeYx2BVUr+YxPmDM=");
//            reqBody.setBizContent("L8gzxckxH1sm8fGDXz6CdWcYebl/Ap21qos/lnNAS+unhbqpfm+O4ZyZR+cUrHae");
//            String testBody="{\"appId\":\"10125\",\"bizContent\":\"CkZaPbkFR4ehuITb2KKSMGAktRXAFQHioafCraBFTqNztAGMB9VBeKr2OCVaVCNdtZTawPysRobHwOKRq3sQgeiU4pgs0RkdsOgTzc7yNG0drPSg/r5nHtQKavmoK7rtDkBffaDeMdPD1TtVtvRmyVbxmkl2LJYx2/jnlY8MnY/0y63BUvauJcRrAe/wUK2Sj/quo2vLjSyF5smUYL8w2+ZcvrzMkKahETtfJE62mwItDWQThfI2GCSkXQVsZQ7bzMgnUhIQN8tneIfwEMCCnEeXRChKmv92EiAlJFQkWfTaSN3Em8NfsVjBPb/0bSsti5MdlkGXaiK1j+zi/IjC17ng1a368W0UYMC6D6IqEVJziUT3npDqbyfRMCVVyPmNihGvMYBvGBFkG6Y2viDCV/K1pEhbahb77UEolGhh200d9zmoGXAFsw/gztCmZ+kYa3JpO36DC8B4N0SOtNyzvpNy8/6QdV/9YgrWbT/SjZxasU24kvYgI5NKihqQ3rPA0qCIui1Fy1Tx8a3D2yqkMicXcU88zXK39NVOEc7StuGH4HY7RuCWGXn2KDrjiSeeU/czG7VZjnfEgvl5zGcRVISTnZxjU/sDE41RrsZxrqk2SVstKABD1l12J5puRqK4uG10amE3k4pbF3Ec/+ClcVAlB+XWSow/1jB7qONkVFUto3wtS10TSKOrOXB3BhAVRVEkcjxlelXGQGsb9lkYpyRxX2pAZNzN4AWWhlkRrxw4P6opY92BqWhIGGV0GxHOIH3c6HwHJ141iWcTpLvrPnarfLv7RJxGwor33aY2Qcqm8iuJBA8SSaTZ514xinUE12AU8W3Muyq8yhMdA4vCpylI6Q1MA2K9MqP74f/03Zmebc8Io1pGPtpDzkc7nvViXFASqDx4i4JAd8I8stHUxlncFBL8HEuJIABGScTWiYxxsardmP3R2h8Kh4cSsBzF/g5CuLM2W+lQuochdyU82GCll3DgZAMUtF+sSOw5hwKBZQ5fqymvE+M1HscqaOL7eXzkTp2GLKnvBYCSUPVy75vgrM78n4T+qZvZ2emPwHoHOgt4LyrzAWuRKAo9sNsZH0UybpqeigSNZJUjtRf1XR3z+6CJ0D9FAihDL4ng/F42ahIHUckDUBqb058Hs55HAPX2d368vOk4mrhT3c1mGnGxqt2Y/dHaHwqHhxKwHMWvtdHRHgT5TfU82ooXzPWxux96jx57RbTNagbYJrsPDTzXzzp9F+E0IRN/LnPJH5XY6+U2ISeYMNtSbs6/BE07EJVq4isCpaaZjduJ/WDBuSErfNZGZ4oOYa1DYr39doDt1IOzXK2SyyDZnajJXWmaYhXyz2CPWDcjnEcAuZtQ4PrihogBrw+Ps09A5dJbV7sQVxnrEQUryvFthEVJD6KYj3SiI0Hlf71MhQmkWgYnAY4FJn0+Visv2g5v13xkSB0xnver78xFNyw/RCd4u/o5USrh9cF+n5UpAPT9l8irOdzdwFTfnaVkk6JbnDL8P6KBiU1z07+zBt6eQWwvkRfLN+UcMBubQj27Yqfd48rJ7JH9gSnsb466lCzQCQkcMhQoQ87Fg7sVxhxFKeGwd3b1l3EvYsJb0dWXysVMTNV8wl2KSYoeZBbJiPS5x6SeamSDtFI0GJpxZfB+weA0SOrGsVYZVJo1qYpKWeB/zEXOgJ8ijQFFhJJ2ARX2yAupQb3PuHaXSjdnCCoCSEB/9d1MpFkSG7tpSDCAYsBVM48GpJgXcexD6JzKG3mZ272e1mXnx+bj2ZoRlS/6NimCpu7D1AYGE7t18U6UY+m5SMhMpudEuy3izqzmbTsN2g7mPr/5EOaVKXGl4fU4Z+uSVFyQK6Oyg8uky/fO4zCpOaSMtg==\",\"encoding\":\"UTF-8\",\"encryptKey\":\"O1mnwNYOnAP2yyCufRRcdeHz5ZCthyMdgu144wBC2m4LB+Ecr4tlSNWp2qY7XNP5t4+yucQCGlYXquKVD8BKbbI8QZPdEdAN//CnfRU5gVG1nu1hbcrE8pSUwbrMm1wcJBxsl0YYKTM4eaXFxkt6fiT+bAPITWmkHbChckD3qtc=\",\"encryptType\":\"AES\",\"flowNo\":\"9bbd69176895420899759c5a1bae1b1f\",\"merchantId\":\"40120036\",\"reqDateTime\":\"20210903 143152\",\"reqServiceId\":\"api.vivo.finance.loanplatform.register.apply\",\"sign\":\"VT4Ti2dZXzFYIMxvitiQR1H0ynCJOiw1DL9NiW2WacKtDTnVgwVH1ELZHBA8f+XEiYy4W1VvG7Nmg4UGM+xLc7iIYCuyBCTl/Yg8dY3yOqmJe2ObZ7olnE4rcGCQqABCj/d0EQeTbYQQesSvEDfP9hwynz/QhPEp3pEdxYLn1MY=\"}";
//            System.out.println("请求密文数据:" + JSON.toJSONString(reqBody, true));
//            JSONObject decryptRequest = decrypt(JSONObject.parseObject(testBody), vivoPublicKey, shuhePrivateKey);
//            System.out.println("请求明文数据:" + JSON.toJSONString(decryptRequest, true));
//
//
//            //数禾响应加密
//            VivoOutDTO response = VivoOutDTO.builder().build();
//            response.setRespCode("00000");
//            response.setErrorMsg("调用成功");
//            response.setEncryptType("AES");
//            response.setRespDateTime("2019-04-15 00:00:00");
//            JSONObject bizContent = new JSONObject();
//            bizContent.put("openId", "1001003618127457897021449");
//            response.setBizContent(bizContent.toJSONString());
//            System.out.println("响应明文数据:\n" + JSON.toJSONString(response, true));
//            VivoOutDTO decryptReseponse = encrypt(response, vivoPublicKey, shuhePrivateKey);
//            System.out.println("响应密文数据:\n" + JSON.toJSONString(decryptReseponse, true));
//
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//
//    }
//
//    public static JSONObject decrypt(JSONObject input, String publicKey, String privateKey) throws Exception {
//        String sign = input.get(ParamConstants.PARAM_SIGN).toString();
//        String encoding = input.get(ParamConstants.PARAM_ENCODING).toString();
//        Object encryptType = input.get(ParamConstants.PARAM_ENCRYPT_TYPE).toString();
//        String encryptKey = input.get(ParamConstants.PARAM_ENCRYPT_KEY).toString();
//        // 业务参数 json字符串
//        String bizContent = input.get(ParamConstants.PARAM_BIZ_CONTENT).toString();
//        input.remove(ParamConstants.PARAM_SIGN);
//        input.remove(ParamConstants.PARAM_SIGNED);
//        //排序
//        String toVerifyStr = ParamUtil.sortContentMap(input);
//        // 验证签名
//        boolean verifyResult = AsymmetricUtil.verifySignature(toVerifyStr.getBytes(encoding),
//                Base64.base64ToByteArray(sign), getPublicKey(publicKey), null);
//        if (verifyResult == false) {
//            throw new RuntimeException("生成签名失败");
//        }
//        try {
//            // 解密
//            if (ParamConstants.PARAM_AES.equals(encryptType)) {
//                byte[] key = AsymmetricUtil.decryptData(Base64.base64ToByteArray(encryptKey), getPrivateKey(privateKey), null);
//                byte[] byteBizContent = AESUtil.decrypt(key, Base64.base64ToByteArray(bizContent));
//                bizContent = (new String(byteBizContent, encoding));
//            }
//
//        } catch (Exception e) {
//            throw new RuntimeException("解密业务报文失败", e);
//        }
//        input.put("bizContent", bizContent);
//        return input;
//    }
//
//    public static VivoOutDTO encrypt(VivoOutDTO response, String publicKey, String privateKey) throws Exception {
//        // 生成AES的128位key
//        byte[] key = AESUtil.generateKey(128);
//        // 使用机构方公钥和key加密请求数据
//        response.setEncryptKey(Base64.byteArrayToBase64(AsymmetricUtil.encryptData(key, getPublicKey(publicKey), null)));
//        // 用AES生成的KEY 进行数据加密
//        byte[] byteBizContent = AESUtil.encrypt(key, response.getBizContent().getBytes(ParamConstants.PARAM_UTF8));
//        // 加密后数据进行BASE64
//        response.setBizContent(Base64.byteArrayToBase64(byteBizContent));
//        // 自身私钥签名
//        response.sign(getPrivateKey(privateKey));
//        return response;
//    }
//
//    /**
//     * 得到私钥
//     *
//     * @param key 密钥字符串（经过base64编码）
//     * @throws Exception
//     */
//
//    private static PrivateKey getPrivateKey(String key) throws Exception {
//        byte[] keyBytes = Base64.base64ToByteArray(key);
//        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
//        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
//        return keyFactory.generatePrivate(keySpec);
//    }
//
//    /**
//     * 得到公钥
//     *
//     * @param key 密钥字符串（经过base64编码）
//     * @throws Exception
//     */
//
//    private static PublicKey getPublicKey(String key) throws Exception {
//
//        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
//        byte[] encodedKey = Base64.base64ToByteArray(key);
//        return keyFactory.generatePublic(new X509EncodedKeySpec(encodedKey));
//    }

}
