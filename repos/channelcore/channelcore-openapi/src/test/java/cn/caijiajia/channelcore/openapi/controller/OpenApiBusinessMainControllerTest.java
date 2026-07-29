package cn.caijiajia.channelcore.openapi.controller;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.service.*;
import cn.caijiajia.channelcore.config.service.encrypt.IEncryptService;
import cn.caijiajia.channelcore.config.service.encrypt.Md5AesEncryptService;
import cn.caijiajia.channelcore.config.service.encrypt.RsaSIgnNotCryptService;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.config.service.sign.Md5SignService;
import cn.caijiajia.channelcore.config.service.sign.RsaSignService;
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
import cn.caijiajia.channelcore.openapi.crypt.xykd.Md5RsaAesEncryptServiceImpl;
import cn.caijiajia.channelcore.openapi.sign.xykd.Md5SignServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static cn.caijiajia.channelcore.enums.ParamConfigChannel.XYKD;

/**
 * @author wuxiaoxing
 * @date 2023/6/13 10:15
 */
public class OpenApiBusinessMainControllerTest {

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
    private Md5AesEncryptService md5AesEncryptService;
    @Spy
    private RsaSIgnNotCryptService rsaSIgnNotCryptService;
    @Spy
    private Md5RsaAesEncryptServiceImpl xykdMd5RsaAesEncryptService;
    @Spy
    private Md5SignService md5SignService;
    @Spy
    private RsaSignService rsaSignService;
    @Spy
    private Md5SignServiceImpl xykdMd5SignService;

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

        ReflectionTestUtils.setField(xykdMd5RsaAesEncryptService, "serviceFetchCommon", serviceFetchCommon);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IEncryptService> encryptServiceList = Lists.newArrayList(md5AesEncryptService,rsaSIgnNotCryptService,
                xykdMd5RsaAesEncryptService);
        ReflectionTestUtils.setField(serviceFetchCommon, "encryptServiceList", encryptServiceList);

        List<ISignService> signServiceList = Lists.newArrayList(md5SignService,rsaSignService,
                xykdMd5SignService);
        ReflectionTestUtils.setField(serviceFetchCommon, "signServiceList", signServiceList);

        ReflectionTestUtils.setField(xykdMd5SignService, "configsUtil", configsUtil);

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的接口参数\",\"id\":1658,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"flowNo\",\"fieldName\":\"请求流水号\",\"id\":1661,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.flowNo\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"identityMd5\",\"fieldName\":\"身份证号（MD5）\",\"fieldParent\":\"content\",\"id\":1663,\"innerFieldPath\":\"$.idNoMd5\",\"innerFieldType\":\"String\",\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.content.identityMd5\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"id\":1657,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"mobileMd5\",\"fieldName\":\"手机号（MD5）\",\"fieldParent\":\"content\",\"id\":1662,\"innerFieldPath\":\"$.mobileMd5\",\"innerFieldType\":\"String\",\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.content.mobileMd5\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"referralKey\",\"fieldName\":\"分配的产品id\",\"id\":1656,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.referralKey\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":1660,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":1659,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"canLoanConvert\\\",\\\"handleParam\\\":{\\\"result\\\":\\\"$.result\\\",\\\"reasonCode\\\":\\\"$.reasonCode\\\",\\\"reasonMsg\\\":\\\"$.reasonMsg\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"canLoan\",\"fieldName\":\"是否可以进行授信申请\",\"fieldParent\":\"data\",\"id\":1672,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.content.data.canloan\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的返回数据\",\"id\":1665,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"data\",\"fieldName\":\"返回数据\",\"fieldParent\":\"content\",\"id\":1671,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.content.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"errCode\",\"fieldName\":\"错误码\",\"fieldParent\":\"content\",\"id\":1669,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.content.errCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"ok\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"errStr\",\"fieldName\":\"错误信息\",\"fieldParent\":\"content\",\"id\":1670,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.content.errStr\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"id\":1664,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"LEXIANGJIE\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"referralKey\",\"fieldName\":\"分配的产品id\",\"id\":1668,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.referralKey\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"rejectReasonConvert\\\",\\\"handleParam\\\":{\\\"result\\\":\\\"$.result\\\",\\\"reasonCode\\\":\\\"$.reasonCode\\\",\\\"reasonMsg\\\":\\\"$.reasonMsg\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"rejectReason\",\"fieldName\":\"原因\",\"fieldParent\":\"data\",\"id\":1673,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.content.data.rejectReason\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":1667,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"date2SecondInteger\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":1666,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });


        Mockito.when(encryptDecryptConfigWrapMapper.queryByChannelAndType(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(1, String.class);
                    String str = "{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptConfig\":true,\"encryptFieldPath\":\"$.content\",\"encryptKeyFieldPath\":\"$.key\",\"encryptType\":\"AES\",\"extInfo\":\"{\\\"md5Key\\\":\\\"5a72384d7b36484c32795c516368335d\\\"}\",\"id\":4,\"innerPrk\":\"MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBALLztrei1WYMR386SDgeRmIReQfieKGC3SY6hdK6aFrMmZNQKRgJj49X7SA5e2ZFMDEaSKCC6qhcxWPOADezC9tSda+ds7uEM1t99pgiQD9Onsc4mxFjB+HWxr0Jb9Oow07NyOrkZxciLiMksWdTs2qgmIJpmVhb4BJiJMMNPncjAgMBAAECgYEAmUxqRFn70VXHkdgNsfVNeglZ00VQ7Zs7c9pCdck2SEJpdWcALRVTpApAmpBjg7LVm9rWSJqeBuiiN+NrEEwTZLoTlU+yOLdufMF/SppzEmZgRJAfUvuemSbm49HoE9BeUIsHKHSFjByTgwXrwI/K0eu+aY1hFNvIiVNKYoLnW0ECQQDc6o/eszeLAqsqyD7vQ8T4A6vwLEEAGdv9oxo0oNqxLieOfs7rcDHLA70af5tirff52dzxbRj2ExGbhp1KnAaTAkEAz18UGCic9DSQVT3sqpolIpolDGOZz0YrsDEAlm4Tnz+R0HVwgTjrej3oU6/Y7hi/G83X0gbUC5wBu/VHQE4XMQJAbfNoi6STHmLDolVrzVXjcLUTHERKTayRK1nELzFn5wtbsLY4ckGy5qIDum6Mfb6sTvQ53Qc5hy/ScZ+8JWgmdQJAC4O1Au5mYKz2grUwifyLKVOz0O9K4BZ+YIcoCDJOhp4qA5Ax0gsOEDiVyOfPvNDE889HN5NHfOmJsx0YerqbUQJBAJri6rmSIpADwrpQayqFJWdzCrMnRsgfXjXZ5T+P8cBJcKymfyNgkB65Bdsb85GK8+Yz27Ooj5c1GUqVnWDKmS8=\",\"innerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCy87a3otVmDEd/Okg4HkZiEXkH4nihgt0mOoXSumhazJmTUCkYCY+PV+0gOXtmRTAxGkigguqoXMVjzgA3swvbUnWvnbO7hDNbffaYIkA/Tp7HOJsRYwfh1sa9CW/TqMNOzcjq5GcXIi4jJLFnU7NqoJiCaZlYW+ASYiTDDT53IwIDAQAB\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDC3TMrNpRMYx9JpID04eBf0vj8fHxeAex6ka4Pv3gyCGvRJ3N/SOmrE/gxrOxxjiaH897g/KrCSzhBvAyCcGuXHVkh+fzhbbevZn+/VudYZ8WniTDVLjmQsdeCQT7xYSE9I0vFnCOnZO8Z/fbumsluh5yeNq5DqSrL0NoEiJ6oSQIDAQAB\",\"sign\":true,\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"XYKD_MD5_RSA_AES\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"${referralKey}${content}${key}${timestamp}\",\"signType\":\"XYKD_MD5\",\"type\":\"REQUEST\",\"updateBy\":\"SYSTEM\"}";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptConfig\":true,\"encryptFieldPath\":\"$.content\",\"encryptKeyFieldPath\":\"$.key\",\"encryptType\":\"AES\",\"extInfo\":\"{\\\"md5Key\\\":\\\"5a72384d7b36484c32795c516368335d\\\"}\",\"id\":5,\"innerPrk\":\"MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBALLztrei1WYMR386SDgeRmIReQfieKGC3SY6hdK6aFrMmZNQKRgJj49X7SA5e2ZFMDEaSKCC6qhcxWPOADezC9tSda+ds7uEM1t99pgiQD9Onsc4mxFjB+HWxr0Jb9Oow07NyOrkZxciLiMksWdTs2qgmIJpmVhb4BJiJMMNPncjAgMBAAECgYEAmUxqRFn70VXHkdgNsfVNeglZ00VQ7Zs7c9pCdck2SEJpdWcALRVTpApAmpBjg7LVm9rWSJqeBuiiN+NrEEwTZLoTlU+yOLdufMF/SppzEmZgRJAfUvuemSbm49HoE9BeUIsHKHSFjByTgwXrwI/K0eu+aY1hFNvIiVNKYoLnW0ECQQDc6o/eszeLAqsqyD7vQ8T4A6vwLEEAGdv9oxo0oNqxLieOfs7rcDHLA70af5tirff52dzxbRj2ExGbhp1KnAaTAkEAz18UGCic9DSQVT3sqpolIpolDGOZz0YrsDEAlm4Tnz+R0HVwgTjrej3oU6/Y7hi/G83X0gbUC5wBu/VHQE4XMQJAbfNoi6STHmLDolVrzVXjcLUTHERKTayRK1nELzFn5wtbsLY4ckGy5qIDum6Mfb6sTvQ53Qc5hy/ScZ+8JWgmdQJAC4O1Au5mYKz2grUwifyLKVOz0O9K4BZ+YIcoCDJOhp4qA5Ax0gsOEDiVyOfPvNDE889HN5NHfOmJsx0YerqbUQJBAJri6rmSIpADwrpQayqFJWdzCrMnRsgfXjXZ5T+P8cBJcKymfyNgkB65Bdsb85GK8+Yz27Ooj5c1GUqVnWDKmS8=\",\"innerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCy87a3otVmDEd/Okg4HkZiEXkH4nihgt0mOoXSumhazJmTUCkYCY+PV+0gOXtmRTAxGkigguqoXMVjzgA3swvbUnWvnbO7hDNbffaYIkA/Tp7HOJsRYwfh1sa9CW/TqMNOzcjq5GcXIi4jJLFnU7NqoJiCaZlYW+ASYiTDDT53IwIDAQAB\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDC3TMrNpRMYx9JpID04eBf0vj8fHxeAex6ka4Pv3gyCGvRJ3N/SOmrE/gxrOxxjiaH897g/KrCSzhBvAyCcGuXHVkh+fzhbbevZn+/VudYZ8WniTDVLjmQsdeCQT7xYSE9I0vFnCOnZO8Z/fbumsluh5yeNq5DqSrL0NoEiJ6oSQIDAQAB\",\"sign\":true,\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"XYKD_MD5_RSA_AES\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"${referralKey}${content}${key}${timestamp}\",\"signType\":\"XYKD_MD5\",\"type\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"}";
                    }
                    return JSON.parseObject(str, EncryptDecryptConfigWithBLOBs.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"id\":51,\"interfaceCode\":\"access\",\"interfaceName\":\"撞库\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"access\",\"serviceType\":\"access\",\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(configsUtil.configVersion(Mockito.anyString()))
                .thenAnswer(e -> "1");

        Mockito.when(configsUtil.isDegradation(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer(e -> false);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e -> {
                    ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
                    channelBaseConfig.setAppId("LEXIANGJIE");
                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setChannelBaseConfig(channelBaseConfig);
                    return channelConfig;
                });
    }

    @Test
    public void preHandle() {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(XYKD.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, XYKD.getChannel());
        String requestStr = "{\"key\":\"LeXSV4dKDByrmwPpvXMltsNloHh5xCIdrjQ3ZYFa3IXUe2FAV6/pRMEp3j+F46M+GJ//FIo64RPn+ISVGRM3gFlNoPgBS1vauSr7J81OW0qAIizzCQrsnxgLTuSPD877ks5pm9QlKR5bvq2wfWaPeUzAxpNhiLtMpAzQbCa6upE\\u003d\",\"content\":\"+yL1DzyJD/ETv6Pi+qlg2sn3etT47eObYdXlbhwRN5DfgD7+5yrZKC8XgUZma9ulXakq4LMG9uEwG/eBy7fpsB5s026z+OVD6jQhbtumI/IgyD6y2DxHQrIhyT7/2vWrvHHfWUthPmKoFzNWNkMCHQ\\u003d\\u003d\",\"timestamp\":1686289592,\"sign\":\"416ca85bd22ac2a3c8ad7bf4acaf09ec\",\"referralKey\":\"LEXIANGJIE\",\"flowNo\":\"111111\"}";
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTJSON, requestStr);
        Object access = interfaceHandleService.preHandle(requestStr, XYKD.getChannel(), "access");
        System.out.println(access);
    }

    @Test
    public void postHandle() {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(XYKD.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, XYKD.getChannel());
        String respStr = "{\"referralKey\":\"LEXIANGJIE\",\"content\":{\"data\":{\"rejectReason\":\"准入成功\",\"canloan\":1},\"errCode\":\"0\",\"errStr\":\"ok\"},\"timestamp\":1686712605}";
        Object respBody = interfaceHandleService.postHandle(JSON.parseObject(respStr), XYKD.getChannel(),"");
        System.out.println(respBody);

    }

}