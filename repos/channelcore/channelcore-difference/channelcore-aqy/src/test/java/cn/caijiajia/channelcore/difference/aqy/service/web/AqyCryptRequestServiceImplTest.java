package cn.caijiajia.channelcore.difference.aqy.service.web;

import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.aqy.constants.credit.ImgTypeEnum;
import cn.caijiajia.channelcore.entity.config.KeyConfig;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.defaults.impl.DefaultCryptServiceImpl;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.strategy.RSAStrategy;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.SneakyThrows;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;

import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2023/2/10.
 */
@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
public class AqyCryptRequestServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private AqyCryptRequestServiceImpl service;
    @Mock
    private Map<String, String> systemGroup;
    @Mock
    private DefaultCryptServiceImpl defaultCryptService;
    @InjectMocks
    private DefaultCryptServiceImpl defaultCryptService1;

//    String aqyPublicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCPRXk5ezh3XmzyEeFfepaGWDz+jDSX2p48FrtgLWhBcyp1wLFYZPbQ5Yu3stOwp1wbEOCjZQgdwCkI+J572MQ/MknYJKtWU7GoCP8dZCzuG6APkKoUwBwc3QX/Zr9n4xbfBe0hzhpyQ58m7Sug4qryTP/YzcVTgfahSe0EcuDphwIDAQAB";
    String aqyPublicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCPRXk5ezh3XmzyEeFfepaGWDz+jDSX2p48FrtgLWhBcyp1wLFYZPbQ5Yu3stOwp1wbEOCjZQgdwCkI+J572MQ/MknYJKtWU7GoCP8dZCzuG6APkKoUwBwc3QX/Zr9n4xbfBe0hzhpyQ58m7Sug4qryTP/YzcVTgfahSe0EcuDphwIDAQAB";
    String aqyPrivateKey = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQDS9p353YD20ro8BQpki4UqBHfgyql89vVy1NDybp2v/gKUWjhfg3n/2NtNz8528ihniC58YK+u2pbTtA6BHR3AsIfAZ0z8pg7arG/KgjqFxHce2EHrK8o6Ti+PUUQdIUfKHHZ99rLLT2Ia6G/+mj74e8yOXOxG0HkNTnYbUHD5fvbakR3p6p6uhlkCb0H/TmaTUBUg3MkdxH71NsZ1te0QDU5mcUbZ/A4D7VSuH86IIMoK2ns0cXzLuKypSulSNio7K/AX+PBPYGxMhoLMD4R/pXz6qQ+2LFl396hU+hX+Kt//qrPlfmpA44+/fMdk+KhKxS8s0N/QdGk9ErqvWwSDAgMBAAECggEBAMOBd2+7HiwfqCW9Sh9ZyUPiNjJlvmKn/1m27hjt+EbEMSHI5ptlnedD0iEvZxiGXHluFB6B/+4cd1CkehifohYTwwrE8Ozm+7cdvNBAlfmn0/kK0zQdNeGI2byIxIX2dLBSZmFgAdw2qiVjqX6a9aaUHEMGzJTn2HdDcmLnznr3xxGEUKwGLpxYLumVJ6RXnK5KvO5JgHzGMvd4+Bdu2Tt9EfKFN07YlKfFH1YqqJaWAW/YHCo+zmRN5qWmmp9hWBIimh4zjBIQKjVhfHB6vr9ANVo+mtlPRTHaJ7qz5haARDMYJAQPKX61yCNeJ/HgvGR9zuCtt0Jf3557XYt3XwECgYEA6WWaWoF57T0PJjYZ32Bn7tWenHH416tfR1rE9XKQsvEVtnKDQaaLrvxVm87vgbymiZBZ7izZGi4AEJkyDu2CULGNNVQiwHEh7OFwVXS5ApyWINtYunKD57o5deIuY3vH3AK2i4BlFFZ0jXD41j91Wpsz8YRcnp/lM5i36ZZhsIECgYEA52TW/VaDqHnC/OOO3nB8yuVDIAll4YNLddGNXRBADYuq2CusQhL85fW1j1cDfbJVFnwbFAKnxYi1POButCeX19qQDCqhTMFh//L/V0BaQf7ZktCOXHBKW8JfsY66860fGq89YGysMYT9QR1AyWlJqny6n1swqI8LA3TSZ9PscwMCgYEA2JdTQH47Oe+Z6Wn3ZJZAnSFcie4ycWI1jzAq62Qf6A9WiPOH3xrBMeg1Qdwt44XAPpTY//BaoLLjmIOyMqwybNP4KO8lONVEGGG1L3icYFIT9/XWR2ASDK+Ct2Toi6XI+OEDqj3Cj7cTflbCdYB6VVUGRTECCqpztwgYVAscKQECgYAaq9LkDI7MYoyJHamgFhMsR9S+4pZtsfaGtAq5SWA4r3qXxCDs1Md1sialSQBMArwwBUoRumSgLivFwpDADzg/Vx/3ZwqEkF29ZMLtyasdpERr2cIvAXpwrSzeiHcgEzpclwpaDOykIJIYaUjIbmxhTFMufxJSu3ongdWmxhShBQKBgGhmRNH9HWbOAPOGCzxsQz1bsR13CvBlSNqIJi0lNZVd/viGx/YMNjm6fT6VKtsD1HWk0S/Hvtuf3CgReFu6CWFNj2595s/Cn9yvLhrrBLr1FhdJAIqJTYOpYakZ/SjaEFs7pMeS41m9mZgc8uACT1KVRLRPCrEq9cZ0oIYoyE8e";

    String shPublicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCG5KmUtGzTwCsKtvEK4sKbSjz231adxyYaC3tZToDZmMxW0FcyGgRTkiQUCLiF/4U14tlfLPOBX9ueOCM6mjO8DUdyG4hlvR/NggLK6GonDF7i3aCGjDNa7+gGgUV9Ucn1QV6suq9g8InUlCLOKd6MsopeNsMlBWgVUEaVA0PdjwIDAQAB";
    String shPrivateKey = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAIbkqZS0bNPAKwq28QriwptKPPbfVp3HJhoLe1lOgNmYzFbQVzIaBFOSJBQIuIX/hTXi2V8s84Ff2544IzqaM7wNR3IbiGW9H82CAsroaicMXuLdoIaMM1rv6AaBRX1RyfVBXqy6r2DwidSUIs4p3oyyil42wyUFaBVQRpUDQ92PAgMBAAECgYBiZNC9w43ON1IuEptoUVeaZmBpwycvF2DXhqCG2BhsoGQMvxObXBbjzqm6Y1IVi/jjAYGFRwinygAsPM6VpH0vEXHPvXvnlVpiTKi88d9RJMIwkxCcbInJvosZ7BdoUsscDh5g3Q6S00lGoI5an7CfMy/bZRBpbyM56Rz1NWgfQQJBANHxowoNvGRrhBunl9jTHcnMuDOmn3g4OT6exz9LoTSBdO6IDCn+fVhUf4mz6HFogpcREiucBcsqpf7Ng5oxkZcCQQCkfDXDbHQsX8MYtgPbXVrv6WKQx2qjchcsUpsB4Lsi0BRmJZx0lwNqeXCp7V7CMK9TtV5aeZ8csnj0rx8mYaLJAkEArH1AfCEe+M6RQvtmOeHypntJmD485VQkTDu97lYgA3idbuFeRR5vM6RxCN1Ei/DW4nFHIYdWBz9qFLgbeRNizwJACmu0HEVqtsT6Xz5o0CUB9eEbVYDMyL4Zqb0yBNRwBqyYHkCTwO8wUDaRZLKdJkBfWzZKXAEIi5DjCN1vY8cbwQJBAMb0zm1Vit1oOHWRY0oJH6KEHwcmGN6wZjAYtxPx4Qb0GEuoOkBCFNuQMyZNeJSEn0pRkkSteeVEFq7MZNkVBEs=";


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        service.serviceId();
        String channel = service.channel();
        service.setGrouplingValue();
         when(systemGroup,"containsKey",channel).thenReturn(true);
        when(systemGroup,"get",channel).thenReturn(aqyPublicKey);
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setPrivateKey(aqyPrivateKey);
        keyConfig.setPublicKey(shPublicKey);

        String requestBody = "{\n" +
                "    \"requestTime\": 1669114788613,\n" +
                "    \"partner\": \"aqychannel\",\n" +
                "    \"sign\": \"\",\n" +
                "    \"bizContent\": \"{\\\"mobileNo\\\":\\\"c49807adec6d993ddc571ca603d76867\\\",\\\"userName\\\":\\\"韩建政\\\",\\\"userId\\\":\\\"2211327134266081285555112144\\\",\\\"idNo\\\":\\\"84a074cb419254d340b454b9f964999c\\\"}\",\n" +
                "    \"userId\": \"2211327134266081285555112144\",\n" +
                "    \"key\": \"\"\n" +
                "}";
        RequestWrapper requestWrapper = JSONUtil.toBean(requestBody, RequestWrapper.class);
        requestWrapper.setRequestTime(System.currentTimeMillis());
        final JSONObject request = RSAStrategy.getInstance().encAndSignRequest(requestWrapper, keyConfig);
        requestBody = request.toJSONString();
        System.out.println(requestBody);
        ReflectUtil.setFieldValue(defaultCryptService1, "systemPrivateKey", shPrivateKey);
        final RequestWrapper decrypt = defaultCryptService1.decrypt(channel, requestBody);
        when(defaultCryptService,"decrypt",any(),any()).thenReturn(decrypt);
        service.decrypt(requestBody);

        String responseBody = "{\"bizContent\":\"{\\\"reasonCode\\\":\\\"C198\\\",\\\"reasonMsg\\\":\\\"资质不符\\\",\\\"result\\\":\\\"F\\\"}\",\"code\":\"200\",\"key\":null,\"msg\":\"成功\",\"sign\":null}";
        final ResponseWrapper encrypt = defaultCryptService1.encrypt(channel, responseBody);
        when(defaultCryptService,"encrypt",any(),any()).thenReturn(encrypt);
        final String response = service.encrypt(responseBody);
        ResponseWrapper responseWrapper = JSONUtil.toBean(response, ResponseWrapper.class);
        final ResponseWrapper verifyAndDecResponse = RSAStrategy.getInstance().verifyAndDecResponse(responseWrapper, keyConfig);

        System.out.println(1);
    }


    /**
     * 访问爱奇艺请求加密
     */
    @SneakyThrows
    @Test
    public void test2(){
        HttpReqContextLocal.creation();
        service.serviceId();
        String channel = service.channel();
        service.setGrouplingValue();
        when(systemGroup,"containsKey",channel).thenReturn(true);
        when(systemGroup,"get",channel).thenReturn(aqyPublicKey);
        ReflectUtil.setFieldValue(defaultCryptService1, "systemPrivateKey", shPrivateKey);
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setPublicKey(aqyPublicKey);
        keyConfig.setPrivateKey(shPrivateKey);


        String userId = "112233445566";
        Map<String, String> req = Maps.newHashMap();
        req.put("url", "http://10.63.9.21:8081/api/v1/core/file/test_oss_upload/12869_1480402602_2.jpg");
        req.put("type", ImgTypeEnum.ID_FRONT.getValue());
        req.put("userId", userId);
        RequestWrapper requestWrapper = buildCommonRequest(req, userId);

        String str = JSON.toJSONString(requestWrapper);
        System.out.println(str);

    }

    /**
     *
     * @param req 业务参数
     * @return
     * @throws Exception
     */
    public RequestWrapper buildCommonRequest(Map<String, String> req,String userId) throws Exception{
        RequestWrapper requestWrapper = new RequestWrapper();
        requestWrapper.setRequestNo(UuidUtil.randomUUID());
        requestWrapper.setRequestTime(System.currentTimeMillis());
        requestWrapper.setPartner("AQY");
        requestWrapper.setProductId("HuanBei");
        requestWrapper.setBizContent(JSONUtil.toJsonStr(req));
        requestWrapper.setUserId(userId);
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setPrivateKey(shPrivateKey);
        keyConfig.setPublicKey(aqyPublicKey);
        com.alibaba.fastjson.JSONObject jsonObject = RSAStrategy.getInstance().encAndSignRequest(requestWrapper, keyConfig);
        return jsonObject.toJavaObject(RequestWrapper.class);
    }


    /**
     * 解密-爱奇艺返回结果
     */
    @Test
    public void test3(){
        String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCPRXk5ezh3XmzyEeFfepaGWDz+jDSX2p48FrtgLWhBcyp1wLFYZPbQ5Yu3stOwp1wbEOCjZQgdwCkI+J572MQ/MknYJKtWU7GoCP8dZCzuG6APkKoUwBwc3QX/Zr9n4xbfBe0hzhpyQ58m7Sug4qryTP/YzcVTgfahSe0EcuDphwIDAQAB";
        KeyConfig keyConfig = new KeyConfig();
        keyConfig.setPrivateKey(shPrivateKey);
        keyConfig.setPublicKey(publicKey);
        final String responseBody = super.loanCaseJson("test", "fileResult.txt");
        ResponseWrapper responseWrapper = JSONUtil.toBean(responseBody, ResponseWrapper.class);
        final ResponseWrapper verifyAndDecResponse = RSAStrategy.getInstance().verifyAndDecResponse(responseWrapper, keyConfig);
        System.out.println(JSON.toJSONString(verifyAndDecResponse));
    }
}