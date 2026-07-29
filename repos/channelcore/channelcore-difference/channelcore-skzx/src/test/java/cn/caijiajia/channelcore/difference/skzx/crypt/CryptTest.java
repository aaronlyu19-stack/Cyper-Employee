package cn.caijiajia.channelcore.difference.skzx.crypt;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.crypt.config.RsaEncryptConfig;
import cn.caijiajia.channelcore.difference.skzx.crypt.util.CryptUtil;
import cn.caijiajia.channelcore.difference.skzx.crypt.vo.SignAndData;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxRequestWrapper;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxResponseWrapper;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/16.
 */
public class CryptTest extends PowerMockBaseTest {

    private static final String privateKey_360 = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCdzm22P8rOAbfwn8lB2c16bxcr81f6SaDHQ0mvl4qoSngJUbc0XBnw984Ziy+dYARzcxCP/Mzi/gRimxq45sVGex0IJgwEYE9bXiLNuxzjFOs6J6VsCR6m+p47LceGPBxqzj/Q9UVLDnVjmDAxjLyePsl6RPJVsZHNnMyTtw5TmtRfdtvspOO3eidWGFubRAvjqDDBFNVZbfzjUXMMSD8zMyiLxkLGmFhA4wwXIWpxzLycMahfmCibQXXovYOT4npjMUXa+DYzX0+8qdTatMKlSQwN/USuJ1oreP8Rq+MfKPlaUZUSSgPGv2ufaCeIamQn6xhrssE7+cb8OHMxzk9HAgMBAAECggEBAIJNqPP7GtgePSc4mXOBiBTX1DdbWUL3NwYyfo66QCkUTKfNTMy0XEtII2ueLXPyi9pUodFzOi8Y9sABOQCCtVSsZd2LpRKcAAr+4RglsAWmCVHc2NAre57/hFZzR7SEwCZFJhbB4DTIvI+/Y9QWVM0KJU2LztqJpE42cgpq9i57cgyKdIyPe+Ysj1iOeAnNiqHzc6tf+m8ERW8kxe2gapyR/X5aLPuiBkT31uiTFwWEwSOVhgE5+KsUsXIWE9GGxVC292DxqctH6sfWHzewe20SgW2sOzsIn0bAXDDDPIp568fJB4vnc/Ebily/KG8OZhZMkEQzNLuDL9Ebb5f1TGECgYEA8OEHO90aKSl6FDJRlWebyWVohSAcVH74K3Rtlv/y5EK7QXAM/2yRDeB6hTFniLgeSWLYaPLAaHUrwMyzJveCIzcex8WqN43lQmFkgmomp2ARf3sNA90AwSqZDdFtdLdu+Ra8q3x79plHp6EVwMaft11m/GcB8HGst/wrFLMLwzECgYEAp7ZoKiAIaTBYWeyVq/zlpcTCRsWVQAim33s1LyGHp8BP4/cr4Ec6kRJbRa7kmMotp5Oijly8JwHku60+7LV0ne0qz/sex3fZ0coFWCB3YnRvIJm0d61iBdhF75IsGTd57+gf5w8vL91sNNPzmkvtjbFviuWUYAlAmx3NXCH36/cCgYAA93Y2+EktlxwFTrpjFhpa8Yw81Icok6XdTsdNztMjtVzZA2EZ+U6PtrHnLO6UbuC4PKxPp4G8KZQ2XtvtMRsVlxgJhzKKrIgZ/xgPKevjyg/n6g+AT3e8TrZ0hr2gtUe9uiihq4s3zx+pfYz/zAxCCR7rrmIkm+AskNd/asSGUQKBgAIGMpWnk1JpsfdL4raTs9XfXRTrl5SRRipWW1r5RaDhslUnC5GGao+LsCxUIxAxCIIIRyL+vYqe/DrDqYnD2ud5EFY4SrPPn4JntM7OfYJjs1+qW0JChndZl+Z/Vibrw34AyDnKtiAWxRKSKFOJbRGTvavof3T1R6FXp73f7xUbAoGAW7prvQ5BQ3VDipNcoeLYqOj4ZsebXtiM/8C4ucHR9tR9Zkk+ZlJCxXCDMBpMy8CpviIp1txT82NuzuhEgkmQAUeZvOuDZMRVYyldW67RciPLFoAvQ7IMrowBLyih2WWGLS2k4F+zB17lpw2jDreriSmWfesWPfkJbyCgFPX0G84=";
    private static final String publicKey_360 = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAnc5ttj/KzgG38J/JQdnNem8XK/NX+kmgx0NJr5eKqEp4CVG3NFwZ8PfOGYsvnWAEc3MQj/zM4v4EYpsauObFRnsdCCYMBGBPW14izbsc4xTrOielbAkepvqeOy3Hhjwcas4/0PVFSw51Y5gwMYy8nj7JekTyVbGRzZzMk7cOU5rUX3bb7KTjt3onVhhbm0QL46gwwRTVWW3841FzDEg/MzMoi8ZCxphYQOMMFyFqccy8nDGoX5gom0F16L2Dk+J6YzFF2vg2M19PvKnU2rTCpUkMDf1EridaK3j/EavjHyj5WlGVEkoDxr9rn2gniGpkJ+sYa7LBO/nG/DhzMc5PRwIDAQAB";
    private static final String privateKey_shuhe = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAIbkqZS0bNPAKwq28QriwptKPPbfVp3HJhoLe1lOgNmYzFbQVzIaBFOSJBQIuIX/hTXi2V8s84Ff2544IzqaM7wNR3IbiGW9H82CAsroaicMXuLdoIaMM1rv6AaBRX1RyfVBXqy6r2DwidSUIs4p3oyyil42wyUFaBVQRpUDQ92PAgMBAAECgYBiZNC9w43ON1IuEptoUVeaZmBpwycvF2DXhqCG2BhsoGQMvxObXBbjzqm6Y1IVi/jjAYGFRwinygAsPM6VpH0vEXHPvXvnlVpiTKi88d9RJMIwkxCcbInJvosZ7BdoUsscDh5g3Q6S00lGoI5an7CfMy/bZRBpbyM56Rz1NWgfQQJBANHxowoNvGRrhBunl9jTHcnMuDOmn3g4OT6exz9LoTSBdO6IDCn+fVhUf4mz6HFogpcREiucBcsqpf7Ng5oxkZcCQQCkfDXDbHQsX8MYtgPbXVrv6WKQx2qjchcsUpsB4Lsi0BRmJZx0lwNqeXCp7V7CMK9TtV5aeZ8csnj0rx8mYaLJAkEArH1AfCEe+M6RQvtmOeHypntJmD485VQkTDu97lYgA3idbuFeRR5vM6RxCN1Ei/DW4nFHIYdWBz9qFLgbeRNizwJACmu0HEVqtsT6Xz5o0CUB9eEbVYDMyL4Zqb0yBNRwBqyYHkCTwO8wUDaRZLKdJkBfWzZKXAEIi5DjCN1vY8cbwQJBAMb0zm1Vit1oOHWRY0oJH6KEHwcmGN6wZjAYtxPx4Qb0GEuoOkBCFNuQMyZNeJSEn0pRkkSteeVEFq7MZNkVBEs=";
    private static final String publicKey_shuhe = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCG5KmUtGzTwCsKtvEK4sKbSjz231adxyYaC3tZToDZmMxW0FcyGgRTkiQUCLiF/4U14tlfLPOBX9ueOCM6mjO8DUdyG4hlvR/NggLK6GonDF7i3aCGjDNa7+gGgUV9Ucn1QV6suq9g8InUlCLOKd6MsopeNsMlBWgVUEaVA0PdjwIDAQAB";

    public static void main(String[] args) {
        mockRequest();
//        mockResponse();
//        mockRequestAes();
//        mockResponseAes();
//        mockRequestCmp();
//        mockResponseCmp();
    }

    private static void mockRequestCmp() {
        boolean encFlag = true;
        boolean cmp = true;
        final SkzxRequestWrapper encrypt = encryptRequest(encFlag, cmp, null);
        final String decrypt = checkSignAndDecryptRequest(encrypt);
        System.out.println(decrypt);
    }

    private static void mockResponseCmp() {
        boolean encFlag = true;
        boolean cmp = true;
        final SkzxResponseWrapper encrypt = encryptResponse(encFlag, cmp, null);
        final String decrypt = checkSignAndDecryptResponse(encrypt);
        System.out.println(decrypt);
    }

    private static void mockRequestAes() {
        boolean encFlag = true;
        boolean cmp = false;
        String encType = "AES";
        final SkzxRequestWrapper encrypt = encryptRequest(encFlag, cmp, encType);
        final String decrypt = checkSignAndDecryptRequest(encrypt);
        System.out.println(decrypt);
    }

    private static void mockResponseAes() {
        boolean encFlag = true;
        boolean cmp = false;
        String encType = "AES";
        final SkzxResponseWrapper encrypt = encryptResponse(encFlag, cmp, encType);
        final String decrypt = checkSignAndDecryptResponse(encrypt);
        System.out.println(decrypt);
    }

    private static void mockRequest() {
        boolean encFlag = true;
        boolean cmp = false;
        String encType = "DES";
        final SkzxRequestWrapper encrypt = encryptRequest(encFlag, cmp, encType);
        System.out.println(JSONUtil.toJsonStr(encrypt));
        final String decrypt = checkSignAndDecryptRequest(encrypt);
        System.out.println(decrypt);
    }

    private static void mockResponse() {
        boolean encFlag = true;
        boolean cmp = false;
        String encType = "DES";
        final SkzxResponseWrapper encrypt = encryptResponse(encFlag, cmp, encType);
        final String decrypt = checkSignAndDecryptResponse(encrypt);
        System.out.println(decrypt);
    }

    private static String checkSignAndDecryptResponse(SkzxResponseWrapper encrypt) {
        RsaEncryptConfig config = new RsaEncryptConfig.Builder()
                //密钥标识，贵司自行维护，这里不影响结果
                .identifier("skzx")
                // 填写贵司自己的私钥
                .privateKey(privateKey_360)
                // 填写360智信公钥
                .partnerPublicKey(publicKey_shuhe)
                .build();
        return CryptUtil.checkSignAndDecrypt(encrypt, config);
    }

    private static SkzxResponseWrapper encryptResponse(boolean encFlag, boolean cmp, String encType) {
        //步骤2.1 构建实际响应内容，以checkUser例，对应文档3.1.1的响应参数部分，实际使用中建议封装成类
        Map<String, String> realResponse = new HashMap<>();
        realResponse.put("result", "ACCEPT");
        realResponse.put("reasonCode", "ICE3101");
        realResponse.put("reasonMsg", "非存量用户");

        //步骤2.2 构建业务层响应内容，对应2.5.2 业务响应报文
        SkzxBizResponse businessResponse = new SkzxBizResponse();
        businessResponse.setPartner("ICE_001");
        businessResponse.setResponseTime(String.valueOf(System.currentTimeMillis()));
        businessResponse.setResponseNo(UUID.randomUUID().toString());
        businessResponse.setVersion("1.0");
        businessResponse.setOutput(JSON.toJSONString(realResponse));
        businessResponse.setCode("222");
        businessResponse.setMsg("222");

        // 步骤2.3 构建RSA Key，这个config可以复用
        RsaEncryptConfig config = new RsaEncryptConfig.Builder()
                .identifier("skzx")
                // 填写贵司自己的私钥
                .privateKey(privateKey_shuhe)
                // 填写360智信公钥
                .partnerPublicKey(publicKey_360)
                .build();
        SignAndData signAndData = CryptUtil.signAndEncryptResponse(config, businessResponse, encFlag, encType, cmp);
        SkzxResponseWrapper proRes = new SkzxResponseWrapper();
        if (encFlag) {
            proRes.setEncKey(signAndData.getEncKey());
        }
        proRes.setData(signAndData.getData());
        proRes.setSign(signAndData.getSign());
        proRes.setPartner(businessResponse.getPartner());
        proRes.setMethod("method");
        proRes.setEncFlag(encFlag ? "Y" : "N");
        proRes.setEncType(encType);
        proRes.setCmp(cmp ? "Y" : "N");
        proRes.setRett(String.valueOf(System.currentTimeMillis()));
        proRes.setRect(String.valueOf(System.currentTimeMillis()));
        return proRes;
    }

    private static String checkSignAndDecryptRequest(SkzxRequestWrapper encrypt) {
        RsaEncryptConfig config = new RsaEncryptConfig.Builder()
                //密钥标识，贵司自行维护，这里不影响结果
                .identifier("skzx")
                // 填写贵司自己的私钥
                .privateKey(privateKey_shuhe)
                // 填写360智信公钥
                .partnerPublicKey(publicKey_360)
                .build();
        return CryptUtil.checkSignAndDecrypt(encrypt, config);
    }

    private static SkzxRequestWrapper encryptRequest(boolean encFlag, boolean cmp, String encType) {
        RsaEncryptConfig encryptConfig = new RsaEncryptConfig.Builder()
                // 自己维护的密钥对标识,不限制命名规范, 随意填写即可
                .identifier("skzx")
                // 填写360智信公钥
                .partnerPublicKey(publicKey_shuhe)
                // 填写贵司自己的私钥 (RSA公私钥建议使用沙盒工具生成，见左侧导航栏 公私钥配置及工具)
                .privateKey(privateKey_360)
                .build();
        //步骤2.1：封装实际请求参数，对应接口文档3.6.1请求参数格式，实际使用中建议封装成类
        Map<String, String> applyQFICOReq = new HashMap<>();
        applyQFICOReq.put("md5", "83d6fca61bc145cfd94239804025c900_d34fa3adbfa33e105c4e3ae109981465");
        applyQFICOReq.put("mode", "I_M");

        //步骤2.2：将上述实际请求参数封装成业务层请求参数，对应接口文档 2.5.2 业务请求报文
        SkzxBizRequest req = new SkzxBizRequest();
        req.setInput(JSON.toJSONString(applyQFICOReq));
        req.setPartner("HuanBei"); //这里改成约定的编码
        req.setRequestNo(UUID.randomUUID().toString());
        req.setRequestTime(String.valueOf(System.currentTimeMillis()));
        req.setVersion("1.0");

        //步骤2.3：调用接口，url参数填写实际的接口url，见文档  2.1 接口URL
        SignAndData signAndData = CryptUtil.signAndEncryptRequest(encryptConfig, req, encFlag, encType, cmp);
        SkzxRequestWrapper proReq = new SkzxRequestWrapper();
        proReq.setEncKey(signAndData.getEncKey());
        proReq.setData(signAndData.getData());
        proReq.setSign(signAndData.getSign());
        proReq.setPartner(req.getPartner());
        proReq.setMethod("apply");
        proReq.setEncFlag(encFlag ? "Y" : "N");
        proReq.setCmp(cmp ? "Y" : "N");
        proReq.setEncType(encType);
        proReq.setCt(String.valueOf(System.currentTimeMillis()));
        return proReq;
    }
}
