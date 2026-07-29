package cn.caijiajia.channelcore.openapi.controller;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.service.*;
import cn.caijiajia.channelcore.config.service.encrypt.IEncryptService;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.EncryptDecryptConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.InterfaceConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.crypt.dxm.DxmRsaAesEncryptServiceImpl;
import cn.caijiajia.channelcore.openapi.sign.dxm.DxmRsaSignServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static cn.caijiajia.channelcore.enums.ParamConfigChannel.DXM;

/**
 * @author wuxiaoxing
 * @date 2023/6/13 10:15
 */
public class DxmOpenApiBusinessMainControllerTest {

    @InjectMocks
    private InterfaceHandleService interfaceHandleService;
    @Spy
    private EncryptDecryptService encryptDecryptService;
    @Spy
    private ServiceFetchCommon serviceFetchCommon;
    @Mock
    private EncryptDecryptConfigWrapMapper encryptDecryptConfigWrapMapper;
    @Spy
    private InterfaceService interfaceService;
    @Mock
    private InterfaceConfigWrapMapper interfaceConfigWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Spy
    private ConfigPublicParamCheckService configPublicParamCheckService;
    @Spy
    private ConfigDegradationService configDegradationService;
    @Spy
    private ParamsMapService paramsMapService;
    @Spy
    private ValidateHandleService validateHandleService;
    @Spy
    private NotEmptyValidateService notEmptyValidateService;
    @Spy
    private NotNullValidateService notNullValidateService;
    @Spy
    private RangeValidateService rangeValidateService;
    @Spy
    private EnumValidateService enumValidateService;
    @Mock
    private ParamsMapConfigWrapMapper paramsMapConfigWrapMapper;
    @Spy
    private DxmRsaAesEncryptServiceImpl dxmRsaAesEncryptService;
    @Spy
    private DxmRsaSignServiceImpl dxmRsaSignService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(encryptDecryptService, "encryptDecryptConfigWrapMapper", encryptDecryptConfigWrapMapper);
        ReflectionTestUtils.setField(encryptDecryptService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(encryptDecryptService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(configPublicParamCheckService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(configPublicParamCheckService, "validateHandleService", validateHandleService);

        ReflectionTestUtils.setField(configDegradationService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(dxmRsaAesEncryptService, "serviceFetchCommon", serviceFetchCommon);
        ReflectionTestUtils.setField(dxmRsaAesEncryptService, "configsUtil", configsUtil);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IEncryptService> encryptServiceList = Lists.newArrayList(dxmRsaAesEncryptService);
        ReflectionTestUtils.setField(serviceFetchCommon, "encryptServiceList", encryptServiceList);

        List<ISignService> signServiceList = Lists.newArrayList(dxmRsaSignService);
        ReflectionTestUtils.setField(serviceFetchCommon, "signServiceList", signServiceList);

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":2939,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":2943,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":2938,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":2936,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":2933,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"splitMd5\\\",\\\"handleParam\\\":{\\\"splitString\\\":\\\"$.data.bizMsg.prcidPhoneMd5\\\",\\\"splitIndex\\\":1},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"identityMd5\",\"fieldName\":\"身份证号（MD5）\",\"fieldParent\":\"bizMsg\",\"id\":2946,\"innerFieldPath\":\"$.idNoMd5\",\"innerFieldType\":\"String\",\"interfaceCode\":\"access\",\"level\":2,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":2934,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"splitMd5\\\",\\\"handleParam\\\":{\\\"splitString\\\":\\\"$.data.bizMsg.prcidPhoneMd5\\\",\\\"splitIndex\\\":0},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"mobileMd5\",\"fieldName\":\"手机号（MD5）\",\"fieldParent\":\"bizMsg\",\"id\":2945,\"innerFieldPath\":\"$.mobileMd5\",\"innerFieldType\":\"String\",\"interfaceCode\":\"access\",\"level\":2,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"prcidPhoneMd5\",\"fieldName\":\"身份证号+手机号MD5\",\"fieldParent\":\"bizMsg\",\"id\":2944,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.prcidPhoneMd5\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":2941,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":2935,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":2937,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":2942,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":2940,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":2955,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"canLoanConvert\\\",\\\"handleParam\\\":{\\\"result\\\":\\\"$.result\\\",\\\"reasonCode\\\":\\\"$.reasonCode\\\",\\\"reasonMsg\\\":\\\"$.reasonMsg\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"checkResult\",\"fieldName\":\"结果\",\"fieldParent\":\"bizMsg\",\"id\":2956,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.checkResult\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":2949,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":2951,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":2947,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"reasonCodeConvert\\\",\\\"handleParam\\\":{\\\"result\\\":\\\"$.result\\\",\\\"reasonCode\\\":\\\"$.reasonCode\\\",\\\"reasonMsg\\\":\\\"$.reasonMsg\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"reasonCode\",\"fieldName\":\"原因码\",\"fieldParent\":\"bizMsg\",\"id\":2957,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.reasonCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"reasonMsgConvert\\\",\\\"handleParam\\\":{\\\"result\\\":\\\"$.result\\\",\\\"reasonCode\\\":\\\"$.reasonCode\\\",\\\"reasonMsg\\\":\\\"$.reasonMsg\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"reasonMsg\",\"fieldName\":\"原因\",\"fieldParent\":\"bizMsg\",\"id\":2958,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.reasonMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"respCode\",\"fieldName\":\"返回码\",\"fieldParent\":\"data\",\"id\":2952,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.respCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"configValue\":\"success\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"respMsg\",\"fieldName\":\"返回信息\",\"fieldParent\":\"data\",\"id\":2953,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.respMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":2948,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":2950,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":2954,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000}]";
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

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690281100000,\"id\":73,\"interfaceCode\":\"access\",\"interfaceName\":\"撞库\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"access\",\"serviceType\":\"access\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690281100000,\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(configsUtil.configVersion(Mockito.anyString()))
                .thenAnswer(e -> "1");

        Mockito.when(configsUtil.isDegradation(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> false);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e -> {
                    ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
                    channelBaseConfig.setAppId("1202");
                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setChannelBaseConfig(channelBaseConfig);
                    return channelConfig;
                });
    }

    @Test
    public void preHandle() {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(DXM.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        String requestStr = "{\"bizType\":\"userPreCheck\",\"data\":\"B2l8tdLJhgTPS2U4Yx%2FX4yZsip2RW5Vhfm8MPR%2FR9dRNqMk1LbMBVvzOdqnGtpE3CeE6S0hic14KC%2FCUWdP92y0hybBrQUfHPTgQvZjnt%2FWhsWl4P0iqa3kiqmspdRdclZGiLZ6mI%2FjjBU0oGjKwadU41dpmqBWJLzmES1tn%2FnjBNXYMP2UOsSYQBmBJdFXPeeXobn6CYwNn54kx3MhW9g%3D%3D\",\"icode\":\"1202\",\"salt\":\"JKYzp6pmGCQ%2FnR2V3%2BcJko2%2FoLEJE9DuYKdoG3MRiFfjY0Qmb0%2FBU1FWPDjhs1n7OpypJVt3j5ucr%2BytYcznzQGPnFvRHnGnQbLnwVfy6Zt%2Bd0idGG6mlLSQcolTwcK9OklAEz2mjLJwgqyR1xe05N7u36gY9mAHpxOiKvNR9Pj%2BWJ9oMCbQPb0WoSAH3%2Be5fyTKekPtDeuGIM%2BthvtparvOzjZFqRr5j5j04sJRXZqe88JIQuKBQp%2BBk2dd8RJtDCLyzUK4qNET62rp6JrkuyXe%2BsW69f4v5TzKcZZj9wSvbazpxhRibkaKLdX20GXVlZN445oHlf4Vq2rMgttE9w%3D%3D\",\"sign\":\"L8Mg3xki9tsn4K2W9%2BtsDuBXooLCwkK7scAjqY5NkwHXOzrWBhpzftudL0pEQhwP7pzPXV3%2FtvvOnyvvn%2Few3%2FI26NbOTWWLRAxfrDXo%2FSCvtm6UHT%2Bqq4bk5MxvrSvjUa103l9JCl1W3ibX7zhuo1JetsomxxA%2FvNOEBFPb6HKZDAEGH7TFEXnUEcmzGG%2Br2SUwZH%2FS0TfoUti3pD6EdrQWuroWoPlwxVZ27T3kup%2BLReSTwTPpD1aGcUnB8VerOCVlTcu4iy0Ga3yjfMF7Q4%2B2HDZ7qN7FL3cRFB1SsxKF%2BE6Hh8YKb36tX6Nq1ijJcnmb97Rx2C5UJbghYWPH9g%3D%3D\",\"key\":\"qtBbRePP9xF3bsu%2BRxX0sioCcPa1%2BmIIU1qY5x8pNeVWlhLLg5%2BHGse50kTH07u58thczyfOB%2BaJyMTigFb6Bt%2BcyeV660XMD0ze1T7D5%2BkIJU8b9zXtRoFUoAma0M39iGzAJIzT7PHQ6tpYF0bigjEAwBWZOk4aB7bRJJMYER0A6kd%2BqWab4WHuV3AwyoHsXNdra45K0st3lUCKKzJjoXbEGO01GQ6Ovkhgod1KDiWkAICcu8BMunugeC35lY5vIORx19bJNH%2F6oNRFVGCrKKcyss0qMjuDZ3xTBZwlr470IVDGv3IVXAD2cIR5JoV9%2FUh4MuL2r8ATQulsuaBeKw%3D%3D\",\"alg\":\"0\"}";
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTJSON, requestStr);
        Object access = interfaceHandleService.preHandle(requestStr, DXM.getChannel(), "access");
        System.out.println(access);
    }

    @Test
    public void postHandle() {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(DXM.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        String respStr = "{\"data\":{\"bizMsg\":{\"reasonMsg\":\"success\",\"checkResult\":1},\"respMsg\":\"success\",\"respCode\":\"0\",\"timestamp\":\"1691661711082\"}}";
        Object respBody = interfaceHandleService.postHandle(JSON.parseObject(respStr), DXM.getChannel(),"");
        System.out.println(respBody);

    }

}