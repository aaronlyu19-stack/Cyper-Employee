package cn.caijiajia.channelcore.difference.tckj;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjRequestWrapper;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.difference.tckj.config.KeyConfig;
import cn.caijiajia.channelcore.difference.tckj.common.http.RSAStrategy;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * @Descriprion:
 * @Author:wuxiaoguang@58.com
 * @Date：created in 2019/8/14
 */
public class RASStrategyTest {
    private static final String privateKey_58="MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCdzm22P8rOAbfwn8lB2c16bxcr81f6SaDHQ0mvl4qoSngJUbc0XBnw984Ziy+dYARzcxCP/Mzi/gRimxq45sVGex0IJgwEYE9bXiLNuxzjFOs6J6VsCR6m+p47LceGPBxqzj/Q9UVLDnVjmDAxjLyePsl6RPJVsZHNnMyTtw5TmtRfdtvspOO3eidWGFubRAvjqDDBFNVZbfzjUXMMSD8zMyiLxkLGmFhA4wwXIWpxzLycMahfmCibQXXovYOT4npjMUXa+DYzX0+8qdTatMKlSQwN/USuJ1oreP8Rq+MfKPlaUZUSSgPGv2ufaCeIamQn6xhrssE7+cb8OHMxzk9HAgMBAAECggEBAIJNqPP7GtgePSc4mXOBiBTX1DdbWUL3NwYyfo66QCkUTKfNTMy0XEtII2ueLXPyi9pUodFzOi8Y9sABOQCCtVSsZd2LpRKcAAr+4RglsAWmCVHc2NAre57/hFZzR7SEwCZFJhbB4DTIvI+/Y9QWVM0KJU2LztqJpE42cgpq9i57cgyKdIyPe+Ysj1iOeAnNiqHzc6tf+m8ERW8kxe2gapyR/X5aLPuiBkT31uiTFwWEwSOVhgE5+KsUsXIWE9GGxVC292DxqctH6sfWHzewe20SgW2sOzsIn0bAXDDDPIp568fJB4vnc/Ebily/KG8OZhZMkEQzNLuDL9Ebb5f1TGECgYEA8OEHO90aKSl6FDJRlWebyWVohSAcVH74K3Rtlv/y5EK7QXAM/2yRDeB6hTFniLgeSWLYaPLAaHUrwMyzJveCIzcex8WqN43lQmFkgmomp2ARf3sNA90AwSqZDdFtdLdu+Ra8q3x79plHp6EVwMaft11m/GcB8HGst/wrFLMLwzECgYEAp7ZoKiAIaTBYWeyVq/zlpcTCRsWVQAim33s1LyGHp8BP4/cr4Ec6kRJbRa7kmMotp5Oijly8JwHku60+7LV0ne0qz/sex3fZ0coFWCB3YnRvIJm0d61iBdhF75IsGTd57+gf5w8vL91sNNPzmkvtjbFviuWUYAlAmx3NXCH36/cCgYAA93Y2+EktlxwFTrpjFhpa8Yw81Icok6XdTsdNztMjtVzZA2EZ+U6PtrHnLO6UbuC4PKxPp4G8KZQ2XtvtMRsVlxgJhzKKrIgZ/xgPKevjyg/n6g+AT3e8TrZ0hr2gtUe9uiihq4s3zx+pfYz/zAxCCR7rrmIkm+AskNd/asSGUQKBgAIGMpWnk1JpsfdL4raTs9XfXRTrl5SRRipWW1r5RaDhslUnC5GGao+LsCxUIxAxCIIIRyL+vYqe/DrDqYnD2ud5EFY4SrPPn4JntM7OfYJjs1+qW0JChndZl+Z/Vibrw34AyDnKtiAWxRKSKFOJbRGTvavof3T1R6FXp73f7xUbAoGAW7prvQ5BQ3VDipNcoeLYqOj4ZsebXtiM/8C4ucHR9tR9Zkk+ZlJCxXCDMBpMy8CpviIp1txT82NuzuhEgkmQAUeZvOuDZMRVYyldW67RciPLFoAvQ7IMrowBLyih2WWGLS2k4F+zB17lpw2jDreriSmWfesWPfkJbyCgFPX0G84=";
    private static final String publicKey_58="MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAnc5ttj/KzgG38J/JQdnNem8XK/NX+kmgx0NJr5eKqEp4CVG3NFwZ8PfOGYsvnWAEc3MQj/zM4v4EYpsauObFRnsdCCYMBGBPW14izbsc4xTrOielbAkepvqeOy3Hhjwcas4/0PVFSw51Y5gwMYy8nj7JekTyVbGRzZzMk7cOU5rUX3bb7KTjt3onVhhbm0QL46gwwRTVWW3841FzDEg/MzMoi8ZCxphYQOMMFyFqccy8nDGoX5gom0F16L2Dk+J6YzFF2vg2M19PvKnU2rTCpUkMDf1EridaK3j/EavjHyj5WlGVEkoDxr9rn2gniGpkJ+sYa7LBO/nG/DhzMc5PRwIDAQAB";
    private static final String privateKey_org="MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCFNvdiqah6P/r2LN+KgqRdzOXqKKVuvyuNezTCexn8W0WR1/vYoe2G3Z/cYnv0TwkgNLdjT1LB9AABoM1wX1a2yz5U/A0xwHZUsvnBfRCF46p/PfHE3eHmlDOwwBtX+2G+tGjMlZDICIfgTTb3QafgyWHJH5aDG3C+Vsc0SfxaKjW4CHgubL18ve6MR156k84CGpDw5kUfxmuvw5V4RHOqEr4RMlF3AEQYeJBaQTyPpDO4GkcU8XrQ96F2/uuSL510sTjC089VW9oYqFPvpoJPxcUiXov2aWNYsN6K850XR18MuwsRxZ1JSbpF/Mpwsp+T59h7ruPKjmZX8uVDz/b9AgMBAAECggEAKNN4q6cdOCIlko6cD8IMB6dFCydb0/4IpfqNZ9D8XMfIIXNU/sZZmkyPsqYIIQ6b2F/vmCL2VPSnj9gtPfQqCiltt/PrQ0UdvsV/H5pplu74ELj2QIRTuCvRT6kAeE1VXnHB8Hkh/vwGUGq5nrtjbNOrAU2J/jJJsju8Hz1RdnwokoSavV80WOFppwc39fMcqk9taeG54zGmzAyqqLzN78zBQwAcMzDcSaYAECfR8trNWB610TINY2/g8aP0wOXSi3PgEA5dsw+JNnd0SaneYNFr+K9fqnliDd5ZRrYqvwPywzZ795YscattydQ6fya4l4tzriXJ6qmF4ZRKdI647QKBgQDYMbp/Uxldoag9DRo7Qtbp5hWH56gygI+ryTeAR01wFir0IS9PidK2JcJ2A1awK3hT88QWothWBRN+g31p1X5MhvZOuigPbJDY+B7iK1ddyhvssCKXYsz5VGPCkGcwnfDFxWVjnpU0aSWZ6M9gh7hCILuhlMG53Jxeu1/xrM9YzwKBgQCdvgOsYc7B9ZlgYG9dc4cSAHZF1GwGPyrLTJWbjXsg77r2AMSM5zZOBXGsmI8IMhigFvrdvTyOlKJz0R5w8J/jDlqmr48weZ7wRu571aQ4demDey1obOa6c9j67ZFP8kzTVXdw5ZtLulNrnLCNKQKgqwL6lMYIhFPvr7dQn6ROcwKBgGPJKCRmjZmq6MUtDAN4SUvyN9Pft8F/l1CZ8jUSNArdIHxH6NdUbN5HtWbVCakMl2Bgbgxoo2OouiO1uygjM0VNMdiKkbz0xjJu64pGqO+QPq1TatPm9WbLbbQ7BHXrIFuYTcDaTFHBimpsi3MpkYFsLE5bI8OOsNoEsDcTJSz/AoGAc9hSVkzWTTeTVmY8I0Nu1NemBI6GbugBA6DQ1pZG8N9eTMAvmNNM3Gu/GeRIVtqDnz6BKkuJp6Sc0bWoR4VPxq6KAJQ58n2/LfLJvgQeQKDHx5m0tVYU9KWTmmTSLQZjSWkg+LaHIExMa2F9f424skolO+X6sdKM2iAP3pP/VOUCgYEAm/pA/jif8keJ1fgXji/UedLVOGKlqLLw/mNQk/rQr+2EofFUgul5bFIyrC2E54i+hSi7knCCb50/Diwa07ovF4DmpNYretdJv4+lOIcy+wfXXuBBNojdr5VZEkUFdxnqfv2n+SOOsH3cUPA4i5ZtV8BwDIajVMAe/S/vUbjrxD4=";
    private static final String publicKey_org="MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAhTb3Yqmoej/69izfioKkXczl6iilbr8rjXs0wnsZ/FtFkdf72KHtht2f3GJ79E8JIDS3Y09SwfQAAaDNcF9Wtss+VPwNMcB2VLL5wX0QheOqfz3xxN3h5pQzsMAbV/thvrRozJWQyAiH4E0290Gn4MlhyR+WgxtwvlbHNEn8Wio1uAh4Lmy9fL3ujEdeepPOAhqQ8OZFH8Zrr8OVeERzqhK+ETJRdwBEGHiQWkE8j6QzuBpHFPF60Pehdv7rki+ddLE4wtPPVVvaGKhT76aCT8XFIl6L9mljWLDeivOdF0dfDLsLEcWdSUm6RfzKcLKfk+fYe67jyo5mV/LlQ8/2/QIDAQAB";

    public static void main(String[] args){
        test58RequestOrg();
        //test58ResponseOrg();
    }

    /**
     * 模拟58调机构：58侧机密和签名；机构侧验签和解密
     */
    public static void test58RequestOrg(){
        TckjRequestWrapper requestWrapper = new TckjRequestWrapper();

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("productId", "221132713426608128");
        paramMap.put("userName", "221132713426608128");
        paramMap.put("phoneIdCard", "513436200004299933");

        String paramsStr = JSON.toJSONString(paramMap);

        requestWrapper.setParams(paramsStr);
        requestWrapper.set_t(System.currentTimeMillis());
        requestWrapper.setAppId("58jrbaidu");
        requestWrapper.setUid("64176410287376");

        //58--》调用机构[机密加签名]
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setStrategy(1);
        keyConfig.setPublicKey(publicKey_org);
        keyConfig.setPrivateKey(privateKey_58);
        JSONObject jsonObject = RSAStrategy.getInstance().encAndSignRequest(requestWrapper,keyConfig);
        System.err.println(jsonObject);


        KeyConfig keyConfig1 = new KeyConfig();
        keyConfig1.setPrivateKey(privateKey_org);
        keyConfig1.setPublicKey(publicKey_58);
        requestWrapper = RSAStrategy.getInstance().verifyAndDecRequest(requestWrapper, keyConfig1);
        System.err.println(JSON.toJSONString(requestWrapper));
    }

    /**
     * 模拟58调机构：58侧机密和签名；机构侧验签和解密
     */
    public static void test58ResponseOrg(){
        TckjResponseWrapper responseWrapper = new TckjResponseWrapper();

        Map<String, String> responseData = new HashMap<>();
        responseData.put("orderId", "221132713426608128");
        responseData.put("status", "513436200004299933");
        responseData.put("updateTime",Long.toString(System.currentTimeMillis()) );

        String responseDataStr = JSON.toJSONString(responseData);
        System.err.println(responseDataStr);

        responseWrapper.setData(responseDataStr);
        responseWrapper.setCode(0);
        responseWrapper.setMsg("操作成功");

        //58--》调用机构[机密加签名]
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setStrategy(1);
        keyConfig.setPublicKey(publicKey_org);
        keyConfig.setPrivateKey(privateKey_58);
        RSAStrategy.getInstance().encAndSignResponse(responseWrapper,keyConfig);
        System.err.println(JSON.toJSONString(responseWrapper));


        KeyConfig keyConfig1 = new KeyConfig();
        keyConfig1.setPrivateKey(privateKey_org);
        keyConfig1.setPublicKey(publicKey_58);
        RSAStrategy.getInstance().verifyAndDecResponse(responseWrapper, keyConfig1);
        System.err.println(responseWrapper);
    }
}
