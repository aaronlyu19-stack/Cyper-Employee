package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.service.EncryptDecryptService;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.ParamsMapService;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.convert.ParamMapServiceImpl;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.encrypt.IEncryptService;
import cn.caijiajia.channelcore.config.service.handle.DateFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.IFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.StringFieldHandleServiceImpl;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.EncryptDecryptConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.openapi.crypt.dxm.DxmRsaAesEncryptServiceImpl;
import cn.caijiajia.channelcore.openapi.handle.dxm.DxmUserInfoChangeHandler;
import cn.caijiajia.channelcore.openapi.sign.dxm.DxmRsaSignServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/8/18 10:33
 */
public class DxmCreditSubmitServiceImplTest {

    @InjectMocks
    private DxmCreditSubmitServiceImpl dxmCreditSubmitService;
    @Spy
    private DxmCallBackService dxmCallBackService;
    @Spy
    private ConfigNotifyService configNotifyService;
    @Mock
    private ConfigsUtil configsUtil;
    @Spy
    private EncryptDecryptService encryptDecryptService;
    @Mock
    private InterfaceService interfaceService;
    @Spy
    private ServiceFetchCommon serviceFetchCommon;
    @Spy
    private DxmRsaAesEncryptServiceImpl dxmRsaAesEncryptService;
    @Spy
    private DxmRsaSignServiceImpl dxmRsaSignService;
    @Mock
    private EncryptDecryptConfigWrapMapper encryptDecryptConfigWrapMapper;
    @Spy
    private ParamsMapService paramsMapService;
    @Mock
    private ParamsMapConfigWrapMapper paramsMapConfigWrapMapper;
    @Spy
    private ParamMapServiceImpl paramMapService;
    @Spy
    private DateFieldHandleService dateFieldHandleService;
    @Spy
    private StringFieldHandleServiceImpl stringFieldHandleService;

    @Spy
    private DxmUserInfoChangeHandler dxmUserInfoChangeHandler;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(dxmCallBackService, "configNotifyService", configNotifyService);
        ReflectionTestUtils.setField(dxmCallBackService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(configNotifyService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(configNotifyService, "encryptDecryptService", encryptDecryptService);
        ReflectionTestUtils.setField(configNotifyService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(configNotifyService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(encryptDecryptService, "serviceFetchCommon", serviceFetchCommon);
        ReflectionTestUtils.setField(encryptDecryptService, "encryptDecryptConfigWrapMapper", encryptDecryptConfigWrapMapper);
        ReflectionTestUtils.setField(encryptDecryptService, "configsUtil", configsUtil);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(
                dateFieldHandleService,stringFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        List<IEncryptService> encryptServiceList = Lists.newArrayList(dxmRsaAesEncryptService);
        ReflectionTestUtils.setField(serviceFetchCommon, "encryptServiceList", encryptServiceList);

        List<ISignService> signServiceList = Lists.newArrayList(dxmRsaSignService);
        ReflectionTestUtils.setField(serviceFetchCommon, "signServiceList", signServiceList);

        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);

       Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = new HashMap<>();
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(dxmRsaAesEncryptService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(dxmRsaAesEncryptService, "serviceFetchCommon", serviceFetchCommon);


        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":3237,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3241,\"interfaceCode\":\"getImageInfo\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"configValue\":\"getImageInfo\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":3236,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3234,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3231,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"imageId\",\"fieldName\":\"影像文件数据ID\",\"fieldParent\":\"bizMsg\",\"id\":3242,\"innerFieldPath\":\"$.imageId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"getImageInfo\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.imageId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3232,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"STRING\\\",\\\"method\\\":\\\"uuid\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.StringFieldHandleVo\\\"}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":3239,\"interfaceCode\":\"getImageInfo\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3233,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3235,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫米时间戳\",\"fieldParent\":\"data\",\"id\":3240,\"interfaceCode\":\"getImageInfo\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":3238,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3251,\"interfaceCode\":\"getImageInfo\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3245,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3247,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"imageData\",\"fieldName\":\"影像文件base64转码\",\"fieldParent\":\"bizMsg\",\"id\":3252,\"innerFieldPath\":\"$.imageData\",\"innerFieldType\":\"String\",\"interfaceCode\":\"getImageInfo\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.imageData\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692237351000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"imageType\",\"fieldName\":\"图片类型\",\"fieldParent\":\"bizMsg\",\"id\":3253,\"innerFieldPath\":\"$.imageType\",\"innerFieldType\":\"String\",\"interfaceCode\":\"getImageInfo\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.imageType\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692237351000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3243,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"respCode\",\"fieldName\":\"返回码\",\"fieldParent\":\"data\",\"id\":3248,\"interfaceCode\":\"getImageInfo\",\"level\":1,\"outerFieldPath\":\"$.data.respCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"respMsg\",\"fieldName\":\"返回信息\",\"fieldParent\":\"data\",\"id\":3249,\"interfaceCode\":\"getImageInfo\",\"level\":1,\"outerFieldPath\":\"$.data.respMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3244,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3246,\"interfaceCode\":\"getImageInfo\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3250,\"interfaceCode\":\"getImageInfo\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(encryptDecryptConfigWrapMapper.queryByChannelAndType(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(1, String.class);
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690187396000,\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptAlgorithm\":\"AES/CFB/PKCS5Padding\",\"encryptConfig\":true,\"encryptFieldPath\":\"$.data\",\"encryptKeyAlgorithm\":\"RSA/ECB/PKCS1Padding\",\"encryptKeyFieldPath\":\"$.key\",\"encryptType\":\"AES\",\"extInfo\":\"{\\\"symmetricalKeySize\\\":128,\\\"asymmetricKeySize\\\":2048}\",\"id\":6,\"innerPrk\":\"MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDBGDxX27KiQF3CYP6dd9Mou+w2/VwZG/i9jmTdytsts/i2dvVA61yYQ6Gqlij7dp1WO69BRVnmdIP0PSvWTAEnAZNnj098m0Q9OXgnNeU0hRs78Z+cKRskErj7GeBMScz6jxXfzRHUYAPCdr5SHshy4HWj+dRcR0mhXtPV/5JW1PA+y/hFZAemQv7pUtZzHPDtMSDqMoT5/ZHH31zh8VHiS1gjeE+WOdsX2lpgEvAbfKSpyPNHkeJb5oomhX+GBa6u2j+I+imqdHj16zWsnIpR704DRzc4tUZTyUPbWG69RIPJu4aBYnG5uhld5F478oMipAvwPQFv0j774G5UDWUhAgMBAAECggEAXZl55rzAYpYA3PBXe81RtjUh06YMtr8wW/JiQoDKreTHcutHBykPwV9HRoFzbDGbIunbkjAj2+ou7H2aek5tYJMK+PAm/6fj9CmfbKJbcJH1GaGOVQw388x/jniEmXZMvkgNumaVdfT03ZbhurzhPY5AeDPqFLEZp/dniBxSu3O1NPcy+icoM7nhVpoHKbFOjBX2Cos0Dc5V1wd9sENPIBKWjAByee5x/JhWRHqxJM2KwDMdICiB4bPyPAJyv/mwC9ND3HJvRfOdY8RfMbD0wYwoGMgG+j8LRq6TYef832lNinMlHp/FOQX6EZhcd0Kf+mGsVvmIbPzvF0lfigHkYQKBgQDmBCopoe7K6D1JquCuNlR5bEdb4Y3IMR61htKjzrZDYicelvWw7tf5GLSiON6II4FLw2gPg1nAWOQymS45ZZhdeqyar0dV94Sl/rvrNZf9E4jDh90/WYWskN52I7YyPZ4OhKSKhlsFJr/wYnGT7oSNv6lBofIEc9NeejrrOA7RJwKBgQDW6FYO91AVx954k4QIXE3Ij2HKceiiBcXh0cztOzFDNSbxjNc2lZT5TzJ1+IXIev16cO+kXmE/IhmVP20z7WXGO2+5vXm+Su158OrNem7veMz3ZGXoo6JO3l2J9U1HNH720bAIiZdpy67F1bckLEz1FqMPeV/Q5oybnwo4PEf0dwKBgF919QWoRhGCBwWO3IaQ18g47visCIrAEA2ocb04Kh6XGsMwRbFzvsCLx1PYJEr96UhHReXCTrpsafCx8CQ0DOMm6YGdIw8DldLKgLUiXfzTYZw8w87p2Xd//EOtmI0LU5CU7jDrh9UAewJJ6PdLM0oc9CLgEjBU3bFFKzS55DRbAoGAMNmVHkfHM3xALKZTf9cDc1BsSSlFWPb4+RDIhTBMTVuao5OBJA4yU81Vyg0Y0+5pCdj8EB/H+SLWL9/AAeq3lKzUA6N3NfMwMeS6asSmzNZnuOBgbdYsQcM3/fD9hO8A4TfezMIB4fGDo8Klo5pST++6Vv0e84xEb+dh2lCRhpcCgYBAJKEughVmOlLEwEKi3Vzzx6zD45aTFI0+kh3P9F0Ek4Rxy5UvFfPOGd11OgOoIwYSacUIERAHtNqmVVuh5A1mLQYwFm3XALRhCtg5TwwCUxPOOdsKvR5nAwBJO+8QUw/1rvPZVO+pZ5BpHLxR6mm9nEvly/6RRpkpeT1ChBVHzQ==\",\"innerPuk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwRg8V9uyokBdwmD+nXfTKLvsNv1cGRv4vY5k3crbLbP4tnb1QOtcmEOhqpYo+3adVjuvQUVZ5nSD9D0r1kwBJwGTZ49PfJtEPTl4JzXlNIUbO/GfnCkbJBK4+xngTEnM+o8V380R1GADwna+Uh7IcuB1o/nUXEdJoV7T1f+SVtTwPsv4RWQHpkL+6VLWcxzw7TEg6jKE+f2Rx99c4fFR4ktYI3hPljnbF9paYBLwG3ykqcjzR5HiW+aKJoV/hgWurto/iPopqnR49es1rJyKUe9OA0c3OLVGU8lD21huvUSDybuGgWJxuboZXeReO/KDIqQL8D0Bb9I+++BuVA1lIQIDAQAB\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEArIGhXYMqK9dbb7CYXjOdYnYiONCX4KGkHo8pMpAK59l1L1Ve6y2IdW/6W5ZHth8mE/BK1YIVvS8HCifQsT02ewU2Oq6/fcnlgH1vlFRHJNHjPpVlPyUjIPJjLQcnNFeMNHupBdUY6UK6dneBSzB+Yv7dF9/DKOClOOE2k5BUgYwLS74GN7XewrnRODvK2Lka1y4VRUKwHuKRtWT2XrOBIka6R0q4pwV96MW+52+9ASc8stKU5ymSiILKEHUo/wY6AYSZYIfMphpuSMIKEn0cJ3SdE1sFUeARJrPBu77bOl9YV9BGMIMb7CJm+TPW+KCBdjeo1pZP45CVSybFoFTw6wIDAQAB\",\"sign\":true,\"signAlgorithm\":\"SHA256withRSA\",\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"DXM_RSA_AES\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"data=${data}&icode=${icode}&key=${key}&salt=${salt}\",\"signType\":\"RSA\",\"type\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691550457000}";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690187396000,\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptAlgorithm\":\"AES/CFB/PKCS5Padding\",\"encryptConfig\":true,\"encryptFieldPath\":\"$.data\",\"encryptKeyAlgorithm\":\"RSA/ECB/PKCS1Padding\",\"encryptKeyFieldPath\":\"$.key\",\"encryptType\":\"AES\",\"extInfo\":\"{\\\"symmetricalKeySize\\\":128,\\\"asymmetricKeySize\\\":2048}\",\"id\":7,\"innerPrk\":\"MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDBGDxX27KiQF3CYP6dd9Mou+w2/VwZG/i9jmTdytsts/i2dvVA61yYQ6Gqlij7dp1WO69BRVnmdIP0PSvWTAEnAZNnj098m0Q9OXgnNeU0hRs78Z+cKRskErj7GeBMScz6jxXfzRHUYAPCdr5SHshy4HWj+dRcR0mhXtPV/5JW1PA+y/hFZAemQv7pUtZzHPDtMSDqMoT5/ZHH31zh8VHiS1gjeE+WOdsX2lpgEvAbfKSpyPNHkeJb5oomhX+GBa6u2j+I+imqdHj16zWsnIpR704DRzc4tUZTyUPbWG69RIPJu4aBYnG5uhld5F478oMipAvwPQFv0j774G5UDWUhAgMBAAECggEAXZl55rzAYpYA3PBXe81RtjUh06YMtr8wW/JiQoDKreTHcutHBykPwV9HRoFzbDGbIunbkjAj2+ou7H2aek5tYJMK+PAm/6fj9CmfbKJbcJH1GaGOVQw388x/jniEmXZMvkgNumaVdfT03ZbhurzhPY5AeDPqFLEZp/dniBxSu3O1NPcy+icoM7nhVpoHKbFOjBX2Cos0Dc5V1wd9sENPIBKWjAByee5x/JhWRHqxJM2KwDMdICiB4bPyPAJyv/mwC9ND3HJvRfOdY8RfMbD0wYwoGMgG+j8LRq6TYef832lNinMlHp/FOQX6EZhcd0Kf+mGsVvmIbPzvF0lfigHkYQKBgQDmBCopoe7K6D1JquCuNlR5bEdb4Y3IMR61htKjzrZDYicelvWw7tf5GLSiON6II4FLw2gPg1nAWOQymS45ZZhdeqyar0dV94Sl/rvrNZf9E4jDh90/WYWskN52I7YyPZ4OhKSKhlsFJr/wYnGT7oSNv6lBofIEc9NeejrrOA7RJwKBgQDW6FYO91AVx954k4QIXE3Ij2HKceiiBcXh0cztOzFDNSbxjNc2lZT5TzJ1+IXIev16cO+kXmE/IhmVP20z7WXGO2+5vXm+Su158OrNem7veMz3ZGXoo6JO3l2J9U1HNH720bAIiZdpy67F1bckLEz1FqMPeV/Q5oybnwo4PEf0dwKBgF919QWoRhGCBwWO3IaQ18g47visCIrAEA2ocb04Kh6XGsMwRbFzvsCLx1PYJEr96UhHReXCTrpsafCx8CQ0DOMm6YGdIw8DldLKgLUiXfzTYZw8w87p2Xd//EOtmI0LU5CU7jDrh9UAewJJ6PdLM0oc9CLgEjBU3bFFKzS55DRbAoGAMNmVHkfHM3xALKZTf9cDc1BsSSlFWPb4+RDIhTBMTVuao5OBJA4yU81Vyg0Y0+5pCdj8EB/H+SLWL9/AAeq3lKzUA6N3NfMwMeS6asSmzNZnuOBgbdYsQcM3/fD9hO8A4TfezMIB4fGDo8Klo5pST++6Vv0e84xEb+dh2lCRhpcCgYBAJKEughVmOlLEwEKi3Vzzx6zD45aTFI0+kh3P9F0Ek4Rxy5UvFfPOGd11OgOoIwYSacUIERAHtNqmVVuh5A1mLQYwFm3XALRhCtg5TwwCUxPOOdsKvR5nAwBJO+8QUw/1rvPZVO+pZ5BpHLxR6mm9nEvly/6RRpkpeT1ChBVHzQ==\",\"innerPuk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwRg8V9uyokBdwmD+nXfTKLvsNv1cGRv4vY5k3crbLbP4tnb1QOtcmEOhqpYo+3adVjuvQUVZ5nSD9D0r1kwBJwGTZ49PfJtEPTl4JzXlNIUbO/GfnCkbJBK4+xngTEnM+o8V380R1GADwna+Uh7IcuB1o/nUXEdJoV7T1f+SVtTwPsv4RWQHpkL+6VLWcxzw7TEg6jKE+f2Rx99c4fFR4ktYI3hPljnbF9paYBLwG3ykqcjzR5HiW+aKJoV/hgWurto/iPopqnR49es1rJyKUe9OA0c3OLVGU8lD21huvUSDybuGgWJxuboZXeReO/KDIqQL8D0Bb9I+++BuVA1lIQIDAQAB\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEArIGhXYMqK9dbb7CYXjOdYnYiONCX4KGkHo8pMpAK59l1L1Ve6y2IdW/6W5ZHth8mE/BK1YIVvS8HCifQsT02ewU2Oq6/fcnlgH1vlFRHJNHjPpVlPyUjIPJjLQcnNFeMNHupBdUY6UK6dneBSzB+Yv7dF9/DKOClOOE2k5BUgYwLS74GN7XewrnRODvK2Lka1y4VRUKwHuKRtWT2XrOBIka6R0q4pwV96MW+52+9ASc8stKU5ymSiILKEHUo/wY6AYSZYIfMphpuSMIKEn0cJ3SdE1sFUeARJrPBu77bOl9YV9BGMIMb7CJm+TPW+KCBdjeo1pZP45CVSybFoFTw6wIDAQAB\",\"sign\":true,\"signAlgorithm\":\"SHA256withRSA\",\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"DXM_RSA_AES\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"data=${data}&icode=${icode}&key=${key}&salt=${salt}\",\"signType\":\"RSA\",\"type\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691550457000}";
                    }
                    return JSON.parseObject(str, EncryptDecryptConfigWithBLOBs.class);
                });

        Mockito.when(interfaceService.loadInterfaceConfig(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    String json = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690534445000,\"id\":77,\"interfaceCode\":\"getImageInfo\",\"interfaceName\":\"拉取影像文件\",\"interfaceType\":\"HTTP_OUT\",\"methodField\":\"$.method\",\"methodValue\":\"getImageInfo\",\"serviceType\":\"getImageInfo\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690534445000,\"useConfig\":true}";
                    return JSON.parseObject(json, InterfaceConfig.class);
                });

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e -> {
                    ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
                    channelBaseConfig.setAppId("1202");
                    channelBaseConfig.setEgressAlias("egress_api_dxm");
                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setChannelBaseConfig(channelBaseConfig);

                    CreditConfig creditConfig = new CreditConfig();
                    creditConfig.setFileDownloadNotify("/extrisk/distr/t/instCommonCallback");
                    channelConfig.setCreditConfig(creditConfig);
                    return channelConfig;
                });


    }

    @Test
    public void conventPhoto() {
        dxmCreditSubmitService.conventPhoto("749477B483455336FA4C4E5D35F5D0F0");
    }

    @Test
    public void convertTimeFormat() {
        String s = dxmUserInfoChangeHandler.convertTimeFormat("20230405");
        Assert.assertEquals("2023.04.05", s);
    }

    @Test
    public void convertTimeFormat2() {
        String s = dxmUserInfoChangeHandler.convertTimeFormat(DateUtil.LONG_TERM_DESC);
        Assert.assertEquals(DateUtil.LONG_TERM_FORMAT_VALUE, s );
    }

}