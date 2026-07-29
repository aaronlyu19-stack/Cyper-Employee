package cn.caijiajia.channelcore.difference.tcfq;

import cn.caijiajia.channelcore.constants.EncryptConstant;
import cn.caijiajia.channelcore.entity.config.KeyConfig;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.strategy.RSAStrategy;
import cn.caijiajia.channelcore.utils.AESUtil;
import cn.caijiajia.channelcore.utils.RSAUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RASStrategyTest {
    private static final String privateKey_org = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCdzm22P8rOAbfwn8lB2c16bxcr81f6SaDHQ0mvl4qoSngJUbc0XBnw984Ziy+dYARzcxCP/Mzi/gRimxq45sVGex0IJgwEYE9bXiLNuxzjFOs6J6VsCR6m+p47LceGPBxqzj/Q9UVLDnVjmDAxjLyePsl6RPJVsZHNnMyTtw5TmtRfdtvspOO3eidWGFubRAvjqDDBFNVZbfzjUXMMSD8zMyiLxkLGmFhA4wwXIWpxzLycMahfmCibQXXovYOT4npjMUXa+DYzX0+8qdTatMKlSQwN/USuJ1oreP8Rq+MfKPlaUZUSSgPGv2ufaCeIamQn6xhrssE7+cb8OHMxzk9HAgMBAAECggEBAIJNqPP7GtgePSc4mXOBiBTX1DdbWUL3NwYyfo66QCkUTKfNTMy0XEtII2ueLXPyi9pUodFzOi8Y9sABOQCCtVSsZd2LpRKcAAr+4RglsAWmCVHc2NAre57/hFZzR7SEwCZFJhbB4DTIvI+/Y9QWVM0KJU2LztqJpE42cgpq9i57cgyKdIyPe+Ysj1iOeAnNiqHzc6tf+m8ERW8kxe2gapyR/X5aLPuiBkT31uiTFwWEwSOVhgE5+KsUsXIWE9GGxVC292DxqctH6sfWHzewe20SgW2sOzsIn0bAXDDDPIp568fJB4vnc/Ebily/KG8OZhZMkEQzNLuDL9Ebb5f1TGECgYEA8OEHO90aKSl6FDJRlWebyWVohSAcVH74K3Rtlv/y5EK7QXAM/2yRDeB6hTFniLgeSWLYaPLAaHUrwMyzJveCIzcex8WqN43lQmFkgmomp2ARf3sNA90AwSqZDdFtdLdu+Ra8q3x79plHp6EVwMaft11m/GcB8HGst/wrFLMLwzECgYEAp7ZoKiAIaTBYWeyVq/zlpcTCRsWVQAim33s1LyGHp8BP4/cr4Ec6kRJbRa7kmMotp5Oijly8JwHku60+7LV0ne0qz/sex3fZ0coFWCB3YnRvIJm0d61iBdhF75IsGTd57+gf5w8vL91sNNPzmkvtjbFviuWUYAlAmx3NXCH36/cCgYAA93Y2+EktlxwFTrpjFhpa8Yw81Icok6XdTsdNztMjtVzZA2EZ+U6PtrHnLO6UbuC4PKxPp4G8KZQ2XtvtMRsVlxgJhzKKrIgZ/xgPKevjyg/n6g+AT3e8TrZ0hr2gtUe9uiihq4s3zx+pfYz/zAxCCR7rrmIkm+AskNd/asSGUQKBgAIGMpWnk1JpsfdL4raTs9XfXRTrl5SRRipWW1r5RaDhslUnC5GGao+LsCxUIxAxCIIIRyL+vYqe/DrDqYnD2ud5EFY4SrPPn4JntM7OfYJjs1+qW0JChndZl+Z/Vibrw34AyDnKtiAWxRKSKFOJbRGTvavof3T1R6FXp73f7xUbAoGAW7prvQ5BQ3VDipNcoeLYqOj4ZsebXtiM/8C4ucHR9tR9Zkk+ZlJCxXCDMBpMy8CpviIp1txT82NuzuhEgkmQAUeZvOuDZMRVYyldW67RciPLFoAvQ7IMrowBLyih2WWGLS2k4F+zB17lpw2jDreriSmWfesWPfkJbyCgFPX0G84=";
    private static final String publicKey_org = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAnc5ttj/KzgG38J/JQdnNem8XK/NX+kmgx0NJr5eKqEp4CVG3NFwZ8PfOGYsvnWAEc3MQj/zM4v4EYpsauObFRnsdCCYMBGBPW14izbsc4xTrOielbAkepvqeOy3Hhjwcas4/0PVFSw51Y5gwMYy8nj7JekTyVbGRzZzMk7cOU5rUX3bb7KTjt3onVhhbm0QL46gwwRTVWW3841FzDEg/MzMoi8ZCxphYQOMMFyFqccy8nDGoX5gom0F16L2Dk+J6YzFF2vg2M19PvKnU2rTCpUkMDf1EridaK3j/EavjHyj5WlGVEkoDxr9rn2gniGpkJ+sYa7LBO/nG/DhzMc5PRwIDAQAB";
    private static final String privateKey_shuhe = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAIbkqZS0bNPAKwq28QriwptKPPbfVp3HJhoLe1lOgNmYzFbQVzIaBFOSJBQIuIX/hTXi2V8s84Ff2544IzqaM7wNR3IbiGW9H82CAsroaicMXuLdoIaMM1rv6AaBRX1RyfVBXqy6r2DwidSUIs4p3oyyil42wyUFaBVQRpUDQ92PAgMBAAECgYBiZNC9w43ON1IuEptoUVeaZmBpwycvF2DXhqCG2BhsoGQMvxObXBbjzqm6Y1IVi/jjAYGFRwinygAsPM6VpH0vEXHPvXvnlVpiTKi88d9RJMIwkxCcbInJvosZ7BdoUsscDh5g3Q6S00lGoI5an7CfMy/bZRBpbyM56Rz1NWgfQQJBANHxowoNvGRrhBunl9jTHcnMuDOmn3g4OT6exz9LoTSBdO6IDCn+fVhUf4mz6HFogpcREiucBcsqpf7Ng5oxkZcCQQCkfDXDbHQsX8MYtgPbXVrv6WKQx2qjchcsUpsB4Lsi0BRmJZx0lwNqeXCp7V7CMK9TtV5aeZ8csnj0rx8mYaLJAkEArH1AfCEe+M6RQvtmOeHypntJmD485VQkTDu97lYgA3idbuFeRR5vM6RxCN1Ei/DW4nFHIYdWBz9qFLgbeRNizwJACmu0HEVqtsT6Xz5o0CUB9eEbVYDMyL4Zqb0yBNRwBqyYHkCTwO8wUDaRZLKdJkBfWzZKXAEIi5DjCN1vY8cbwQJBAMb0zm1Vit1oOHWRY0oJH6KEHwcmGN6wZjAYtxPx4Qb0GEuoOkBCFNuQMyZNeJSEn0pRkkSteeVEFq7MZNkVBEs=";
    private static final String publicKey_shuhe = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCG5KmUtGzTwCsKtvEK4sKbSjz231adxyYaC3tZToDZmMxW0FcyGgRTkiQUCLiF/4U14tlfLPOBX9ueOCM6mjO8DUdyG4hlvR/NggLK6GonDF7i3aCGjDNa7+gGgUV9Ucn1QV6suq9g8InUlCLOKd6MsopeNsMlBWgVUEaVA0PdjwIDAQAB";

    public static void main(String[] args) {
//        testRequestOrg();
        //testResponseOrg();
//        String aesKey = AESUtil.generateAesKey(EncryptConstant.DEFAULT_AES_KEY_LENGTH);
        String aesKey = "VrldoC4fRU44L1WV";
        final String encryptByPublicKey = RSAUtil.encryptByPublicKey(aesKey, publicKey_shuhe);
//        String encryptByPublicKey = "f7X/dco6IVYfOzm0+Atc+mgSoJHEh6MY4Gbn/OnchzoWGMvqaY5k6vK/3L8bYV07aFIiCXom6TOevIyQ6Ft2YNu4IYe6unqTmGe0jA71YXBKZtrGMzccXZUhoHoGqv3V8pfscKRmLIwf0XP4oiITztEXKuIh0oqFH3Zl9X7xjmnipozRIKTjGWSyuUGdILHOjgBvdQUYuVMbzz5YZ65o9LrLuROku9RfYGMIqpq3VOvJlU+oRM3mEdxX8hj2whYlbeREINAzLHW9renlkw236kNnDq4F3Hy+C1IB7+wvw2BcLD1R0Mk+EOpAoaMUhOcFTeTgtmUNOqvGaAYrj3F2rQ==";
//        String encryptByPublicKey = "EvJN1MZaOz2MwiUzOJ22/IkvgKe6SD0+j8H2+mZSyIP2hH+E7KEOocbXxn7j+vU5xaqsIy1H6dSAbv7EE2zfxNjHN/2DLuYRyDV1fcN5PeHlYNM9JuVDuLcuzF8ozDrpk8yf3qT/AMTu+CEzEJhb2uxfoFZYXQ/wbJ+g/pI2t060zaegM4IT/zS4B9lEV8/XSLkLgfYF2nWQeN5fyYKZrQAOZ5KP4Hw25rA6EBBPRz78O7cpyGSFz5HoxPMm21XaCR+DRFaFpfzd9VinGjps/4WUr7ETl0/Jmf3+760n3TNKAeEvqC546HejLV33v390aJtffxZB36rvTE4m82x5yw==";
        String key = RSAUtil.decryptByPrivateKey(encryptByPublicKey, privateKey_shuhe);
        System.out.println(key);
    }

    public static void testRequestOrg() {
        RequestWrapper requestWrapper = new RequestWrapper();

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("userName", "卫佳琪");
        paramMap.put("userId", "2211327134266081285555");
        paramMap.put("mobileNo", "57b8c68153d1ce900e41b4d618750e65");
        paramMap.put("idNo", "8676d69642cb58e4c22a118db71bb6da");

        String paramsStr = JSON.toJSONString(paramMap);

        requestWrapper.setBizContent(paramsStr);
        requestWrapper.setRequestTime(System.currentTimeMillis());
        requestWrapper.setPartner("jrbaidu");
        requestWrapper.setUserId("2211327134266081285555");


        //58--》调用机构[机密加签名]
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setPublicKey(publicKey_shuhe);
        keyConfig.setPrivateKey(privateKey_org);
        JSONObject jsonObject = RSAStrategy.getInstance().encAndSignRequest(requestWrapper, keyConfig);
        System.err.println(jsonObject);


        KeyConfig keyConfig1 = new KeyConfig();
        keyConfig1.setPrivateKey(privateKey_shuhe);
        keyConfig1.setPublicKey(publicKey_org);
        requestWrapper = RSAStrategy.getInstance().verifyAndDecRequest(requestWrapper, keyConfig1);
        System.err.println(JSON.toJSONString(requestWrapper));
    }

    public static void testResponseOrg() {
        ResponseWrapper responseWrapper = new ResponseWrapper();

        Map<String, String> responseData = new HashMap<>();
        responseData.put("orderId", "221132713426608128");
        responseData.put("status", "513436200004299933");
        responseData.put("updateTime", Long.toString(System.currentTimeMillis()));

        String responseDataStr = JSON.toJSONString(responseData);
        System.err.println(responseDataStr);

        responseWrapper.setBizContent(responseDataStr);
        responseWrapper.setCode("S");
        responseWrapper.setMsg("操作成功");

        //58--》调用机构[机密加签名]
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setPublicKey(publicKey_shuhe);
        keyConfig.setPrivateKey(privateKey_org);
        RSAStrategy.getInstance().encAndSignResponse(responseWrapper, keyConfig);
        System.err.println(JSON.toJSONString(responseWrapper));


        KeyConfig keyConfig1 = new KeyConfig();
        keyConfig1.setPrivateKey(privateKey_shuhe);
        keyConfig1.setPublicKey(publicKey_org);
        RSAStrategy.getInstance().verifyAndDecResponse(responseWrapper, keyConfig1);
        System.err.println(responseWrapper);
    }
}
