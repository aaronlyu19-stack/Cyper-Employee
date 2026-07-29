package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.credit.CreditLimitConvertor;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.ParamsMapService;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.ValidateHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamMapServiceImpl;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.*;
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.InterfaceConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmAccessFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmCreditApplyFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmCreditLimitFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmQueryCreditFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmCreditApplyNotifyServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_METHOD;
import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_SERVICE_ID;
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.DXM;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 10:18
 */
public class DxmCreditLimitConvertTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private ParamHandleService paramHandleService;
    @Spy
    private InterfaceService interfaceService;
    @Spy
    private ParamsMapService paramsMapService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private InterfaceConfigWrapMapper interfaceConfigWrapMapper;
    @Mock
    private ParamsMapConfigWrapMapper paramsMapConfigWrapMapper;
    @Spy
    private ParamMapServiceImpl paramMapService;
    @Spy
    private ValidateHandleService validateHandleService;
    @Spy
    private ServiceFetchCommon serviceFetchCommon;
    @Spy
    private RangeValidateService rangeValidateService;
    @Spy
    private EnumValidateService enumValidateService;
    @Spy
    private NotEmptyValidateService notEmptyValidateService;
    @Spy
    private NotNullValidateService notNullValidateService;
    @Spy
    private AmountFieldHandleService amountFieldHandleService;
    @Spy
    private DateFieldHandleService dateFieldHandleService;
    @Spy
    private RepayFieldHandleService repayFieldHandleService;
    @Spy
    private LendFieldHandleService lendFieldHandleService;
    @Spy
    private LendFieldHandleServiceImpl lendFieldHandleServiceImpl;
    @Spy
    private BankFieldHandleService bankFieldHandleService;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Spy
    private DxmAccessFieldHandleServiceImpl dxmAccessFieldHandleService;
    @Spy
    private DxmCreditApplyFieldHandleServiceImpl dxmCreditApplyFieldHandleService;
    @Spy
    private DxmQueryCreditConvertServiceImpl dxmQueryCreditConvertService;
    @Spy
    private DxmCreditApplyNotifyServiceImpl dxmCreditApplyNotifyService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private DxmQueryCreditFieldHandleServiceImpl dxmQueryCreditFieldHandleService;
    @Spy
    private CreditLimitConvertor creditLimitConvertor;
    @Spy
    private DxmCreditLimitConvertServiceImpl dxmCreditLimitConvertService;
    @Spy
    private DxmCreditLimitFieldHandleServiceImpl dxmCreditLimitFieldHandleService;
    @Spy
    private NumberFieldHandleService numberFieldHandleService;
    @Mock
    private UserFeignClient userFeignClient;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.CREDIT_LIMIT, creditLimitConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(creditLimitConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(dxmQueryCreditConvertService.channel(), dxmQueryCreditConvertService.scene()),dxmQueryCreditConvertService);
        convertServiceMap.put(Joiner.on("_").join(dxmCreditLimitConvertService.channel(), dxmCreditLimitConvertService.scene()),dxmCreditLimitConvertService);
        ReflectionTestUtils.setField(creditLimitConvertor, "convertServiceMap", convertServiceMap);
        ReflectionTestUtils.setField(creditLimitConvertor, "userApplyWrapMapper", userApplyWrapMapper);

        ReflectionTestUtils.setField(creditLimitConvertor, "userApplyWrapMapper", userApplyWrapMapper);

        ReflectionTestUtils.setField(dxmCreditLimitConvertService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(dxmCreditLimitConvertService, "userFeignClient", userFeignClient);

        ReflectionTestUtils.setField(dxmCreditApplyNotifyService, "userApplyLogWrapMapper", userApplyLogWrapMapper);
        ReflectionTestUtils.setField(dxmCreditApplyNotifyService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(dxmCreditApplyNotifyService, "dxmQueryCreditFieldHandleService", dxmQueryCreditFieldHandleService);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);

        Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = Maps.newHashMap();
        fieldHandleServiceMap.put(dxmAccessFieldHandleService.channel() + "_" + dxmAccessFieldHandleService.getHandleType(), dxmAccessFieldHandleService);
        fieldHandleServiceMap.put(dxmCreditApplyFieldHandleService.channel() + "_" + dxmCreditApplyFieldHandleService.getHandleType(), dxmCreditApplyFieldHandleService);
        fieldHandleServiceMap.put(dxmQueryCreditFieldHandleService.channel() + "_" + dxmQueryCreditFieldHandleService.getHandleType(), dxmQueryCreditFieldHandleService);
        fieldHandleServiceMap.put(dxmCreditLimitFieldHandleService.channel() + "_" + dxmCreditLimitFieldHandleService.getHandleType(), dxmCreditLimitFieldHandleService);
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                dateFieldHandleService, bankFieldHandleService, lendFieldHandleService,numberFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(bankFieldHandleService, "cardBasicService", cardBasicService);
        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"assetAccountExpireDate\":1693670400000,\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"DXM\",\"createdAt\":1691147342000,\"creditLimit\":10000000,\"cuid\":\"123456654214\",\"firstBusType\":\"API_ASSET\",\"id\":40295,\"lawid\":\"9ea20c8e-b790-43c2-9ec1-e5431153c289\",\"lightLimit\":0,\"message\":\"授信通过,开户失败\",\"serial\":\"0f814130c62b0f8e2e1dd26a8f060233\",\"status\":\"ACCEPTED\",\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"updatedAt\":1693216895000}";
                    return JSON.parseObject(str, UserApply.class);
                });

        Mockito.when(userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"applyInfo\":\"{\\\"applyNo\\\":\\\"0f814130c62b0f8e2e1dd26a8f060232\\\",\\\"channel\\\":\\\"DXM\\\",\\\"channelParams\\\":{\\\"api_appen_audit_apply_ip_info_mark\\\":1,\\\"api_append_access_outs\\\":{\\\"idt_cty\\\":\\\"杭州\\\",\\\"if_strategyError_flg\\\":\\\"0\\\",\\\"bizType\\\":\\\"API_ADMIT_APPLY_AUDIT\\\",\\\"add_code\\\":\\\"API0001\\\",\\\"channel\\\":\\\"DXM\\\",\\\"if_blk\\\":\\\"0\\\",\\\"if_lgt_ent_flg\\\":\\\"0\\\",\\\"reqSerialNo\\\":\\\"ca077411-aca2-4195-9ea4-2712cb4f17b5\\\",\\\"idt_prv\\\":\\\"浙江\\\",\\\"lightList\\\":[],\\\"result\\\":\\\"SUCCESS\\\",\\\"uid\\\":\\\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\\\",\\\"businessNo\\\":\\\"f817ec65-dcf1-4922-870a-6d02f18ba813\\\",\\\"bizSerialNo\\\":\\\"f817ec65-dcf1-4922-870a-6d02f18ba813\\\",\\\"if_blk_lxr\\\":\\\"0\\\",\\\"qm_mdl_lvl\\\":\\\"5\\\",\\\"api_cus_flg\\\":\\\"a\\\",\\\"if_ent_flg\\\":\\\"1\\\",\\\"riskAuditRouteBizScene\\\":\\\"DF_API_ADMIT_APPLY_AUDIT\\\",\\\"mobile\\\":\\\"13004711512\\\",\\\"mob_cty\\\":\\\"杭州\\\",\\\"extendInfo\\\":{},\\\"if_blc_cod\\\":\\\"0\\\",\\\"mob_prv\\\":\\\"浙江\\\",\\\"desc\\\":\\\"SUCCESS\\\"},\\\"api_appen_audit_nation\\\":\\\"汉\\\"},\\\"contactInfoBO\\\":{\\\"closeMobile\\\":\\\"13718888888\\\",\\\"closeName\\\":\\\"张三\\\",\\\"commonMobile\\\":\\\"13718888888\\\",\\\"commonName\\\":\\\"张三\\\",\\\"contactNameFst\\\":\\\"张三\\\",\\\"contactNameSec\\\":\\\"张三\\\",\\\"contactNbrFst\\\":\\\"13718888888\\\",\\\"contactNbrSec\\\":\\\"13718888888\\\",\\\"contactRelFst\\\":\\\"配偶\\\",\\\"contactRelSec\\\":\\\"01\\\"},\\\"cuid\\\":\\\"123456654213\\\",\\\"deviceInfoBO\\\":{\\\"clientIp\\\":\\\"10.185.67.54\\\",\\\"imei\\\":\\\"789229043557578\\\",\\\"imsi\\\":\\\"863218053544983\\\",\\\"osType\\\":\\\"ANDROID\\\"},\\\"extendData\\\":{\\\"originRequest\\\":{\\\"data\\\":{\\\"bizMsg\\\":{\\\"expanding\\\":{\\\"livingPhoto\\\":\\\"0d352ebb0bece51df700d376d32b5282\\\",\\\"nationalityF\\\":\\\"CHN\\\",\\\"customerCompanyName\\\":\\\"度小满科技有限公司\\\",\\\"walletUserAgent\\\":\\\"BaiduWallet-10.2.3.1-Android-walletapppro_1080_2264_PBCM30-PBCM30_29_10_7.9.0_790\\\",\\\"currWifiFinger\\\":\\\"{\\\\\\\"mac\\\\\\\":\\\\\\\"00:11:22:33:44:55\\\\\\\",\\\\\\\"rssi\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"ssid\\\\\\\":\\\\\\\"TP-LINK_111\\\\\\\"}\\\",\\\"userOcrSignDateNew\\\":\\\"20100405\\\",\\\"latitude\\\":\\\"30.019109\\\",\\\"userOcrAddressNew\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"userOcrSignOrgNew\\\":\\\"南京市公安局江宁分局\\\",\\\"imsi\\\":\\\"863218053544983\\\",\\\"ocrExpdate\\\":\\\"20300405\\\",\\\"dcOCREthnicity\\\":\\\"汉\\\",\\\"unionLoanUsed\\\":\\\"01\\\",\\\"sexF\\\":\\\"1\\\",\\\"certTypeF\\\":\\\"身份证\\\",\\\"wifiFinger\\\":\\\"[{\\\\\\\"mac\\\\\\\":\\\\\\\"00:11:22:33:44:55\\\\\\\",\\\\\\\"rssi\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"ssid\\\\\\\":\\\\\\\"TP-LINK_111deviceId\\\\\\\"},{\\\\\\\"mac\\\\\\\":\\\\\\\"11:22:33:44:55:66\\\\\\\",\\\\\\\"rssi\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"ssid\\\\\\\":\\\\\\\"TP-LINK_112\\\\\\\"}]\\\",\\\"idpicture1\\\":\\\"0d352ebb0bece51df700d376d32b5282\\\",\\\"companyDetailAddress\\\":\\\"湖南省-长沙市-雨花区时代阳光大道489号中航城47栋809\\\",\\\"localIp\\\":\\\"10.185.67.54\\\",\\\"userSecondContactName\\\":\\\"张三\\\",\\\"idpicture0\\\":\\\"0d352ebb0bece51df700d376d32b5281\\\",\\\"longitude\\\":\\\"121.087764\\\",\\\"careerType\\\":\\\"03\\\",\\\"userHomeAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"contactName\\\":\\\"张三\\\",\\\"ifInLangQiao\\\":\\\"1\\\",\\\"taxMonthlyIncomeSection\\\":\\\"03\\\",\\\"userSecondContactRelation\\\":\\\"01\\\",\\\"userHighestEducation\\\":\\\"01\\\",\\\"contactRalation\\\":\\\"配偶\\\",\\\"userSecondContactPhone\\\":\\\"13718888888\\\",\\\"isBreak\\\":\\\"01\\\",\\\"imei\\\":\\\"789229043557578\\\",\\\"contactPhone\\\":\\\"13718888888\\\",\\\"userMarriageStatus\\\":\\\"01\\\"},\\\"sessionId\\\":\\\"0f814130c62b0f8e2e1dd26a8f060232\\\",\\\"transactionId\\\":\\\"0f814130c62b0f8e2e1dd26a8f060232\\\",\\\"basicInfo\\\":{\\\"prcid\\\":\\\"420101199406124611\\\",\\\"phone\\\":\\\"13004711512\\\",\\\"customerId\\\":\\\"123456654213\\\",\\\"name\\\":\\\"贺晨涛\\\",\\\"bankcard\\\":\\\"6222023605477761761\\\"}},\\\"reqSn\\\":\\\"11111\\\",\\\"timestamp\\\":\\\"22222\\\"},\\\"profile\\\":\\\"test\\\"},\\\"diversionFlag\\\":false},\\\"faceInfoBO\\\":{\\\"facePhoto\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"f4398f7d-d9ac-4f60-8ff6-aa45093aa0a1\\\",\\\"filePath\\\":\\\"channelcore/DDJR/face/photo/\\\"},\\\"photo1\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo2\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo3\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo4\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"supplier\\\":\\\"TC\\\"},\\\"identificationInfoBO\\\":{\\\"idCardBack\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"4bf483a1-d155-475e-9798-f48843bc0ccb\\\",\\\"filePath\\\":\\\"channelcore/DDJR/idCard/photo/\\\"},\\\"idCardFront\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"1c1c32d7-d49a-402a-9cc7-b8ff06f0848b\\\",\\\"filePath\\\":\\\"channelcore/DDJR/idCard/photo/\\\"},\\\"identificationAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"identificationNo\\\":\\\"01\\\",\\\"issueGroup\\\":\\\"南京市公安局江宁分局\\\",\\\"name\\\":\\\"贺晨涛\\\",\\\"nation\\\":\\\"汉\\\"},\\\"lawId\\\":\\\"90289bdc-5c1e-4e28-8909-3ce58dff77e0\\\",\\\"lbsInfoBO\\\":{\\\"detailAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"ip\\\":\\\"10.185.67.54\\\",\\\"meridian\\\":\\\"121.087764\\\",\\\"parallel\\\":\\\"30.019109\\\"},\\\"uid\\\":\\\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\\\",\\\"userBaseInfoBO\\\":{\\\"auditMobile\\\":\\\"13004711512\\\",\\\"companyName\\\":\\\"度小满科技有限公司\\\",\\\"educationEnum\\\":\\\"DOCTOR\\\",\\\"identificationNo\\\":\\\"420101199406124611\\\",\\\"marriageEnum\\\":\\\"UN_MARRIAGED\\\",\\\"mobile\\\":\\\"13004711512\\\",\\\"name\\\":\\\"贺晨涛\\\",\\\"sex\\\":\\\"男\\\",\\\"workType\\\":\\\"工人/服务人员\\\"},\\\"userId\\\":\\\"123456654213\\\"}\",\"channel\":\"DXM\",\"createdAt\":1691137392000,\"cuid\":\"123456654213\",\"extInfo\":\"null\",\"id\":5925,\"lawId\":\"90289bdc-5c1e-4e28-8909-3ce58dff77e0\",\"message\":\"提交成功\",\"serial\":\"0f814130c62b0f8e2e1dd26a8f060233\",\"status\":\"SUBMIT_SUCCESS\",\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"updatedAt\":1693298179000}";
                    return JSON.parseObject(str, UserApplyLog.class);
                });

        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByLawIdLatest(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"applyInfo\":\"{\\\"applyNo\\\":\\\"0f814130c62b0f8e2e1dd26a8f060232\\\",\\\"channel\\\":\\\"DXM\\\",\\\"channelParams\\\":{\\\"api_appen_audit_apply_ip_info_mark\\\":1,\\\"api_append_access_outs\\\":{\\\"idt_cty\\\":\\\"杭州\\\",\\\"if_strategyError_flg\\\":\\\"0\\\",\\\"bizType\\\":\\\"API_ADMIT_APPLY_AUDIT\\\",\\\"add_code\\\":\\\"API0001\\\",\\\"channel\\\":\\\"DXM\\\",\\\"if_blk\\\":\\\"0\\\",\\\"if_lgt_ent_flg\\\":\\\"0\\\",\\\"reqSerialNo\\\":\\\"ca077411-aca2-4195-9ea4-2712cb4f17b5\\\",\\\"idt_prv\\\":\\\"浙江\\\",\\\"lightList\\\":[],\\\"result\\\":\\\"SUCCESS\\\",\\\"uid\\\":\\\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\\\",\\\"businessNo\\\":\\\"f817ec65-dcf1-4922-870a-6d02f18ba813\\\",\\\"bizSerialNo\\\":\\\"f817ec65-dcf1-4922-870a-6d02f18ba813\\\",\\\"if_blk_lxr\\\":\\\"0\\\",\\\"qm_mdl_lvl\\\":\\\"5\\\",\\\"api_cus_flg\\\":\\\"a\\\",\\\"if_ent_flg\\\":\\\"1\\\",\\\"riskAuditRouteBizScene\\\":\\\"DF_API_ADMIT_APPLY_AUDIT\\\",\\\"mobile\\\":\\\"13004711512\\\",\\\"mob_cty\\\":\\\"杭州\\\",\\\"extendInfo\\\":{},\\\"if_blc_cod\\\":\\\"0\\\",\\\"mob_prv\\\":\\\"浙江\\\",\\\"desc\\\":\\\"SUCCESS\\\"},\\\"api_appen_audit_nation\\\":\\\"汉\\\"},\\\"contactInfoBO\\\":{\\\"closeMobile\\\":\\\"13718888888\\\",\\\"closeName\\\":\\\"张三\\\",\\\"commonMobile\\\":\\\"13718888888\\\",\\\"commonName\\\":\\\"张三\\\",\\\"contactNameFst\\\":\\\"张三\\\",\\\"contactNameSec\\\":\\\"张三\\\",\\\"contactNbrFst\\\":\\\"13718888888\\\",\\\"contactNbrSec\\\":\\\"13718888888\\\",\\\"contactRelFst\\\":\\\"配偶\\\",\\\"contactRelSec\\\":\\\"01\\\"},\\\"cuid\\\":\\\"123456654213\\\",\\\"deviceInfoBO\\\":{\\\"clientIp\\\":\\\"10.185.67.54\\\",\\\"imei\\\":\\\"789229043557578\\\",\\\"imsi\\\":\\\"863218053544983\\\",\\\"osType\\\":\\\"ANDROID\\\"},\\\"extendData\\\":{\\\"originRequest\\\":{\\\"data\\\":{\\\"bizMsg\\\":{\\\"expanding\\\":{\\\"livingPhoto\\\":\\\"0d352ebb0bece51df700d376d32b5282\\\",\\\"nationalityF\\\":\\\"CHN\\\",\\\"customerCompanyName\\\":\\\"度小满科技有限公司\\\",\\\"walletUserAgent\\\":\\\"BaiduWallet-10.2.3.1-Android-walletapppro_1080_2264_PBCM30-PBCM30_29_10_7.9.0_790\\\",\\\"currWifiFinger\\\":\\\"{\\\\\\\"mac\\\\\\\":\\\\\\\"00:11:22:33:44:55\\\\\\\",\\\\\\\"rssi\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"ssid\\\\\\\":\\\\\\\"TP-LINK_111\\\\\\\"}\\\",\\\"userOcrSignDateNew\\\":\\\"20100405\\\",\\\"latitude\\\":\\\"30.019109\\\",\\\"userOcrAddressNew\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"userOcrSignOrgNew\\\":\\\"南京市公安局江宁分局\\\",\\\"imsi\\\":\\\"863218053544983\\\",\\\"ocrExpdate\\\":\\\"20300405\\\",\\\"dcOCREthnicity\\\":\\\"汉\\\",\\\"unionLoanUsed\\\":\\\"01\\\",\\\"sexF\\\":\\\"1\\\",\\\"certTypeF\\\":\\\"身份证\\\",\\\"wifiFinger\\\":\\\"[{\\\\\\\"mac\\\\\\\":\\\\\\\"00:11:22:33:44:55\\\\\\\",\\\\\\\"rssi\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"ssid\\\\\\\":\\\\\\\"TP-LINK_111deviceId\\\\\\\"},{\\\\\\\"mac\\\\\\\":\\\\\\\"11:22:33:44:55:66\\\\\\\",\\\\\\\"rssi\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"ssid\\\\\\\":\\\\\\\"TP-LINK_112\\\\\\\"}]\\\",\\\"idpicture1\\\":\\\"0d352ebb0bece51df700d376d32b5282\\\",\\\"companyDetailAddress\\\":\\\"湖南省-长沙市-雨花区时代阳光大道489号中航城47栋809\\\",\\\"localIp\\\":\\\"10.185.67.54\\\",\\\"userSecondContactName\\\":\\\"张三\\\",\\\"idpicture0\\\":\\\"0d352ebb0bece51df700d376d32b5281\\\",\\\"longitude\\\":\\\"121.087764\\\",\\\"careerType\\\":\\\"03\\\",\\\"userHomeAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"contactName\\\":\\\"张三\\\",\\\"ifInLangQiao\\\":\\\"1\\\",\\\"taxMonthlyIncomeSection\\\":\\\"03\\\",\\\"userSecondContactRelation\\\":\\\"01\\\",\\\"userHighestEducation\\\":\\\"01\\\",\\\"contactRalation\\\":\\\"配偶\\\",\\\"userSecondContactPhone\\\":\\\"13718888888\\\",\\\"isBreak\\\":\\\"01\\\",\\\"imei\\\":\\\"789229043557578\\\",\\\"contactPhone\\\":\\\"13718888888\\\",\\\"userMarriageStatus\\\":\\\"01\\\"},\\\"sessionId\\\":\\\"0f814130c62b0f8e2e1dd26a8f060232\\\",\\\"transactionId\\\":\\\"0f814130c62b0f8e2e1dd26a8f060232\\\",\\\"basicInfo\\\":{\\\"prcid\\\":\\\"420101199406124611\\\",\\\"phone\\\":\\\"13004711512\\\",\\\"customerId\\\":\\\"123456654213\\\",\\\"name\\\":\\\"贺晨涛\\\",\\\"bankcard\\\":\\\"6222023605477761761\\\"}},\\\"reqSn\\\":\\\"11111\\\",\\\"timestamp\\\":\\\"22222\\\"},\\\"profile\\\":\\\"test\\\"},\\\"diversionFlag\\\":false},\\\"faceInfoBO\\\":{\\\"facePhoto\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"f4398f7d-d9ac-4f60-8ff6-aa45093aa0a1\\\",\\\"filePath\\\":\\\"channelcore/DDJR/face/photo/\\\"},\\\"photo1\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo2\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo3\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo4\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"supplier\\\":\\\"TC\\\"},\\\"identificationInfoBO\\\":{\\\"idCardBack\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"4bf483a1-d155-475e-9798-f48843bc0ccb\\\",\\\"filePath\\\":\\\"channelcore/DDJR/idCard/photo/\\\"},\\\"idCardFront\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"1c1c32d7-d49a-402a-9cc7-b8ff06f0848b\\\",\\\"filePath\\\":\\\"channelcore/DDJR/idCard/photo/\\\"},\\\"identificationAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"identificationNo\\\":\\\"01\\\",\\\"issueGroup\\\":\\\"南京市公安局江宁分局\\\",\\\"name\\\":\\\"贺晨涛\\\",\\\"nation\\\":\\\"汉\\\"},\\\"lawId\\\":\\\"90289bdc-5c1e-4e28-8909-3ce58dff77e0\\\",\\\"lbsInfoBO\\\":{\\\"detailAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"ip\\\":\\\"10.185.67.54\\\",\\\"meridian\\\":\\\"121.087764\\\",\\\"parallel\\\":\\\"30.019109\\\"},\\\"uid\\\":\\\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\\\",\\\"userBaseInfoBO\\\":{\\\"auditMobile\\\":\\\"13004711512\\\",\\\"companyName\\\":\\\"度小满科技有限公司\\\",\\\"educationEnum\\\":\\\"DOCTOR\\\",\\\"identificationNo\\\":\\\"420101199406124611\\\",\\\"marriageEnum\\\":\\\"UN_MARRIAGED\\\",\\\"mobile\\\":\\\"13004711512\\\",\\\"name\\\":\\\"贺晨涛\\\",\\\"sex\\\":\\\"男\\\",\\\"workType\\\":\\\"工人/服务人员\\\"},\\\"userId\\\":\\\"123456654213\\\"}\",\"channel\":\"DXM\",\"createdAt\":1691137392000,\"cuid\":\"123456654213\",\"extInfo\":\"null\",\"id\":5925,\"lawId\":\"9ea20c8e-b790-43c2-9ec1-e5431153c289\",\"message\":\"提交成功\",\"serial\":\"0f814130c62b0f8e2e1dd26a8f060233\",\"status\":\"SUBMIT_SUCCESS\",\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"updatedAt\":1693298532000}";
                    return JSON.parseObject(str, UserApplyLog.class);
                });


        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":6394,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":6398,\"interfaceCode\":\"creditLimit\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":6393,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"customerId\",\"fieldName\":\"客户 ID\",\"fieldParent\":\"bizMsg\",\"id\":6399,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"creditLimit\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.customerId\",\"outerFieldType\":\"Long\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":6391,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":6388,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":6389,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"prcid\",\"fieldName\":\"身份证号\",\"fieldParent\":\"bizMsg\",\"id\":6401,\"interfaceCode\":\"creditLimit\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.prcid\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":6396,\"interfaceCode\":\"creditLimit\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":6390,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":6392,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":6397,\"interfaceCode\":\"creditLimit\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"transactionId\",\"fieldName\":\"授信申请单号\",\"fieldParent\":\"bizMsg\",\"id\":6400,\"innerFieldPath\":\"$.applyNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"creditLimit\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.transactionId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":6395,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"NUMBER\\\",\\\"method\\\":\\\"multiply\\\",\\\"handleParam\\\":{\\\"multiply1\\\":\\\"$.annualFeeRate\\\",\\\"multiply2\\\":100},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.NumberFieldHandleVo\\\"}\",\"fieldKey\":\"annualRate\",\"fieldName\":\"利息年利率\",\"fieldParent\":\"priceInfo\",\"id\":6421,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.annualRate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"decimalYuan2Fen\\\",\\\"handleParam\\\":{\\\"decimalAmount\\\":\\\"$.availableAmount\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"availableLimit\",\"fieldName\":\"剩余可用额度\",\"fieldParent\":\"bizMsg\",\"id\":6413,\"innerFieldPath\":\"$.availableAmount\",\"innerFieldType\":\"BigDecimal\",\"interfaceCode\":\"creditLimit\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.availableLimit\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":6410,\"interfaceCode\":\"creditLimit\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"chargeRate\",\"fieldName\":\"分期手续费率\",\"fieldParent\":\"priceInfo\",\"id\":6427,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.chargeRate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"decimalYuan2Fen\\\",\\\"handleParam\\\":{\\\"decimalAmount\\\":\\\"$.creditAmount\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"creditLimit\",\"fieldName\":\"授信总额度\",\"fieldParent\":\"bizMsg\",\"id\":6411,\"innerFieldPath\":\"$.creditAmount\",\"innerFieldType\":\"BigDecimal\",\"interfaceCode\":\"creditLimit\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.creditLimit\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":6404,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"strDate2Str\\\",\\\"handleParam\\\":{\\\"strDate\\\":\\\"$.expireDate\\\",\\\"inFormat\\\":\\\"yyyy-MM-dd\\\",\\\"outFormat\\\":\\\"yyyy-MM-dd HH:mm:ss\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"expireTime\",\"fieldName\":\"额度有效期\",\"fieldParent\":\"bizMsg\",\"id\":6414,\"interfaceCode\":\"creditLimit\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.expireTime\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":6406,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"1\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"interestCalculation\",\"fieldName\":\"计息方式\",\"fieldParent\":\"priceInfo\",\"id\":6419,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.interestCalculation\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"CREDIT_LIMIT\\\",\\\"method\\\":\\\"interestRate\\\",\\\"handleParam\\\":{\\\"annualFeeRate\\\":\\\"$.annualFeeRate\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CreditLimitFieldHandleVo\\\"}\",\"fieldKey\":\"interestRate\",\"fieldName\":\"利息日利率\",\"fieldParent\":\"priceInfo\",\"id\":6420,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.interestRate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":6402,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"decimalYuan2Fen\\\",\\\"handleParam\\\":{\\\"decimalAmount\\\":\\\"$.frozenAmount\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"lockedLimit\",\"fieldName\":\"锁定额度\",\"fieldParent\":\"bizMsg\",\"id\":6412,\"innerFieldPath\":\"$.frozenAmount\",\"innerFieldType\":\"BigDecimal\",\"interfaceCode\":\"creditLimit\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.lockedLimit\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"mgntFeeRate\",\"fieldName\":\"账户管理费率\",\"fieldParent\":\"priceInfo\",\"id\":6428,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.mgntFeeRate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"overdueFeeRate\",\"fieldName\":\"逾期费率\",\"fieldParent\":\"priceInfo\",\"id\":6424,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.overdueFeeRate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"penaltyAnnualRate\",\"fieldName\":\"罚息年利率\",\"fieldParent\":\"priceInfo\",\"id\":6423,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.penaltyAnnualRate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"penaltyInterestRate\",\"fieldName\":\"罚息日利率\",\"fieldParent\":\"priceInfo\",\"id\":6422,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.penaltyInterestRate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"priceInfo\",\"fieldName\":\"定价信息\",\"fieldParent\":\"bizMsg\",\"id\":6416,\"innerFieldPath\":\"$.feeRateInfoList\",\"innerFieldType\":\"List<Object>\",\"interfaceCode\":\"creditLimit\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.priceInfo\",\"outerFieldType\":\"List<Object>\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"22\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"repaymentMethod\",\"fieldName\":\"还款方式\",\"fieldParent\":\"priceInfo\",\"id\":6417,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.repaymentMethod\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"respCode\",\"fieldName\":\"返回码\",\"fieldParent\":\"data\",\"id\":6407,\"interfaceCode\":\"creditLimit\",\"level\":1,\"outerFieldPath\":\"$.data.respCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"success\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"respMsg\",\"fieldName\":\"返回信息\",\"fieldParent\":\"data\",\"id\":6408,\"interfaceCode\":\"creditLimit\",\"level\":1,\"outerFieldPath\":\"$.data.respMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":6403,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"serviceFeeRate\",\"fieldName\":\"服务费率\",\"fieldParent\":\"priceInfo\",\"id\":6426,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.serviceFeeRate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":6405,\"interfaceCode\":\"creditLimit\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"CREDIT_LIMIT\\\",\\\"method\\\":\\\"statusConvert\\\",\\\"handleParam\\\":{\\\"accountStatus\\\":\\\"$.accountStatus\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CreditLimitFieldHandleVo\\\"}\",\"fieldKey\":\"status\",\"fieldName\":\"状态\",\"fieldParent\":\"bizMsg\",\"id\":6415,\"innerFieldPath\":\"$.accountStatus\",\"innerFieldType\":\"String\",\"interfaceCode\":\"creditLimit\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.status\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"supportPeriods\",\"fieldName\":\"支持的期数\",\"fieldParent\":\"priceInfo\",\"id\":6418,\"innerFieldPath\":\"$.stage\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.supportPeriods\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":6409,\"interfaceCode\":\"creditLimit\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963370000,\"fieldKey\":\"violateFeeRate\",\"fieldName\":\"违约金利率\",\"fieldParent\":\"priceInfo\",\"id\":6425,\"interfaceCode\":\"creditLimit\",\"level\":3,\"outerFieldPath\":\"$.violateFeeRate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963370000}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392868000,\"id\":85,\"interfaceCode\":\"creditLimit\",\"interfaceName\":\"额度信息查询\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"creditLimit\",\"serviceType\":\"creditLimit\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392868000,\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(configsUtil.configVersion(Mockito.anyString()))
                .thenAnswer(e -> "1");

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e -> {
                    RepayConfig repayConfig = new RepayConfig();
                    repayConfig.setCanPrepay(1);
                    repayConfig.setExpireRepay(true);
                    repayConfig.setEarlyRepay(true);
                    repayConfig.setExceedRepay(true);

                    CreditConfig creditConfig = new CreditConfig();
                    creditConfig.setSupplier("腾讯");

                    LendConfig lendConfig = new LendConfig();
                    lendConfig.setStageList(Lists.newArrayList(12));

                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setRepayConfig(repayConfig);
                    channelConfig.setCreditConfig(creditConfig);
                    channelConfig.setLendConfig(lendConfig);

                    return channelConfig;
                });
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.CREDIT_LIMIT);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.CREDIT_LIMIT);
        String requestStr = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"customerId\":\"123456654214\",\"transactionId\":\"0f814130c62b0f8e2e1dd26a8f0602331\",\"prcid\":\"42010119810218205X\"}}}";
        Request request = configConvert.convertorToRequest(requestStr, CreditLimitRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.CREDIT_LIMIT);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.CREDIT_LIMIT);
        String str = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"0f814130c62b0f8e2e1dd26a8f060233\",\"availableAmount\":99000.00,\"creditAmount\":100000.00,\"effectiveDate\":\"2023-08-04\",\"expireDate\":\"2023-09-03\",\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"cooperateFeeRate\":0.0,\"cooperateLateFeeRate\":0.0,\"discountRate\":0.0,\"feeRate\":0.0134,\"interestRate\":0.0,\"lateFeeRate\":0.0,\"stage\":3},{\"annualFeeRate\":0.2399,\"cooperateFeeRate\":0.0,\"cooperateLateFeeRate\":0.0,\"discountRate\":0.0,\"feeRate\":0.0118,\"interestRate\":0.0,\"lateFeeRate\":0.0,\"stage\":6},{\"annualFeeRate\":0.2399,\"cooperateFeeRate\":0.0,\"cooperateLateFeeRate\":0.0,\"discountRate\":0.0,\"feeRate\":0.0112,\"interestRate\":0.0,\"lateFeeRate\":0.0,\"stage\":12}],\"frozenAmount\":0.0,\"lawId\":\"9ea20c8e-b790-43c2-9ec1-e5431153c289\",\"maxLoanPeriods\":12,\"startLoanAmount\":500.00,\"status\":1,\"supportPeriods\":[3,6,12],\"usedAmount\":1000.00,\"userId\":\"123456654214\"}";
        CreditLimitResponse creditLimitResponse = JSON.parseObject(str, CreditLimitResponse.class);
        creditLimitResponse.getFeeRateInfoList().forEach(e->{
            if(e.getStage() == 12){
                e.setAnnualFeeRate((float) 0.3599);
            }
        });
        Object o = configConvert.convertToDto(creditLimitResponse);
        System.out.println(JSON.toJSONString(o));

    }

}
