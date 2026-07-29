package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.credit.QueryCreditConvertor;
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
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmAccessFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.htjr.HtjrCreditApplyFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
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
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.HTJR;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/7/2 17:02
 */
public class HtjrCreditQueryConvertTest {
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
    private HtjrCreditApplyFieldHandleServiceImpl htjrCreditApplyFieldHandleService;
    @Spy
    private HtjrCreditApplyConvertServiceImpl htjrCreditApplyConvertService;
    @Spy
    private StringFieldHandleServiceImpl stringFieldHandleService;

    @Spy
    private CodeMapFieldHandleService codeMapFieldHandleService;

    @Spy
    private QueryCreditConvertor queryCreditConvertor;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Spy
    private CreditFieldHandleService creditFieldHandleService;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.CREDIT_APPLY, queryCreditConvertor);
        commonConvertorMap.put(RouteKey.QUERY_CREDIT, queryCreditConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(queryCreditConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(htjrCreditApplyConvertService.channel(), htjrCreditApplyConvertService.scene()),htjrCreditApplyConvertService);
        ReflectionTestUtils.setField(queryCreditConvertor, "convertServiceMap", convertServiceMap);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(htjrCreditApplyFieldHandleService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);
        ReflectionTestUtils.setField(queryCreditConvertor, "userApplyWrapMapper", userApplyWrapMapper);
        ReflectionTestUtils.setField(queryCreditConvertor, "userApplyLogWrapMapper", userApplyLogWrapMapper);



        Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = Maps.newHashMap();
        fieldHandleServiceMap.put(dxmAccessFieldHandleService.channel() + "_" + dxmAccessFieldHandleService.getHandleType(), dxmAccessFieldHandleService);
        fieldHandleServiceMap.put(htjrCreditApplyFieldHandleService.channel() + "_" + htjrCreditApplyFieldHandleService.getHandleType(), htjrCreditApplyFieldHandleService);
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);
        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);
        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                dateFieldHandleService, bankFieldHandleService, lendFieldHandleService, stringFieldHandleService, codeMapFieldHandleService, creditFieldHandleService);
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
                    String str = "{\"applyInfo\":\"{\\\"applyNo\\\":\\\"0f814130c62b0f8e2e1dd26a8f060232\\\",\\\"channel\\\":\\\"DXM\\\",\\\"channelParams\\\":{\\\"api_appen_audit_apply_ip_info_mark\\\":1,\\\"api_append_access_outs\\\":{\\\"idt_cty\\\":\\\"杭州\\\",\\\"if_strategyError_flg\\\":\\\"0\\\",\\\"bizType\\\":\\\"API_ADMIT_APPLY_AUDIT\\\",\\\"add_code\\\":\\\"API0001\\\",\\\"channel\\\":\\\"DXM\\\",\\\"if_blk\\\":\\\"0\\\",\\\"if_lgt_ent_flg\\\":\\\"0\\\",\\\"reqSerialNo\\\":\\\"ca077411-aca2-4195-9ea4-2712cb4f17b5\\\",\\\"idt_prv\\\":\\\"浙江\\\",\\\"lightList\\\":[],\\\"result\\\":\\\"SUCCESS\\\",\\\"uid\\\":\\\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\\\",\\\"businessNo\\\":\\\"f817ec65-dcf1-4922-870a-6d02f18ba813\\\",\\\"bizSerialNo\\\":\\\"f817ec65-dcf1-4922-870a-6d02f18ba813\\\",\\\"if_blk_lxr\\\":\\\"0\\\",\\\"qm_mdl_lvl\\\":\\\"5\\\",\\\"api_cus_flg\\\":\\\"a\\\",\\\"if_ent_flg\\\":\\\"1\\\",\\\"riskAuditRouteBizScene\\\":\\\"DF_API_ADMIT_APPLY_AUDIT\\\",\\\"mobile\\\":\\\"13004711512\\\",\\\"mob_cty\\\":\\\"杭州\\\",\\\"extendInfo\\\":{},\\\"if_blc_cod\\\":\\\"0\\\",\\\"mob_prv\\\":\\\"浙江\\\",\\\"desc\\\":\\\"SUCCESS\\\"},\\\"api_appen_audit_nation\\\":\\\"汉\\\"},\\\"contactInfoBO\\\":{\\\"closeMobile\\\":\\\"13718888888\\\",\\\"closeName\\\":\\\"张三\\\",\\\"commonMobile\\\":\\\"13718888888\\\",\\\"commonName\\\":\\\"张三\\\",\\\"contactNameFst\\\":\\\"张三\\\",\\\"contactNameSec\\\":\\\"张三\\\",\\\"contactNbrFst\\\":\\\"13718888888\\\",\\\"contactNbrSec\\\":\\\"13718888888\\\",\\\"contactRelFst\\\":\\\"配偶\\\",\\\"contactRelSec\\\":\\\"01\\\"},\\\"cuid\\\":\\\"123456654213\\\",\\\"deviceInfoBO\\\":{\\\"clientIp\\\":\\\"10.185.67.54\\\",\\\"imei\\\":\\\"789229043557578\\\",\\\"imsi\\\":\\\"863218053544983\\\",\\\"osType\\\":\\\"ANDROID\\\"},\\\"extendData\\\":{\\\"originRequest\\\":{\\\"data\\\":{\\\"bizMsg\\\":{\\\"expanding\\\":{\\\"livingPhoto\\\":\\\"0d352ebb0bece51df700d376d32b5282\\\",\\\"nationalityF\\\":\\\"CHN\\\",\\\"customerCompanyName\\\":\\\"度小满科技有限公司\\\",\\\"walletUserAgent\\\":\\\"BaiduWallet-10.2.3.1-Android-walletapppro_1080_2264_PBCM30-PBCM30_29_10_7.9.0_790\\\",\\\"currWifiFinger\\\":\\\"{\\\\\\\"mac\\\\\\\":\\\\\\\"00:11:22:33:44:55\\\\\\\",\\\\\\\"rssi\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"ssid\\\\\\\":\\\\\\\"TP-LINK_111\\\\\\\"}\\\",\\\"userOcrSignDateNew\\\":\\\"20100405\\\",\\\"latitude\\\":\\\"30.019109\\\",\\\"userOcrAddressNew\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"userOcrSignOrgNew\\\":\\\"南京市公安局江宁分局\\\",\\\"imsi\\\":\\\"863218053544983\\\",\\\"ocrExpdate\\\":\\\"20300405\\\",\\\"dcOCREthnicity\\\":\\\"汉\\\",\\\"unionLoanUsed\\\":\\\"01\\\",\\\"sexF\\\":\\\"1\\\",\\\"certTypeF\\\":\\\"身份证\\\",\\\"wifiFinger\\\":\\\"[{\\\\\\\"mac\\\\\\\":\\\\\\\"00:11:22:33:44:55\\\\\\\",\\\\\\\"rssi\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"ssid\\\\\\\":\\\\\\\"TP-LINK_111deviceId\\\\\\\"},{\\\\\\\"mac\\\\\\\":\\\\\\\"11:22:33:44:55:66\\\\\\\",\\\\\\\"rssi\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"ssid\\\\\\\":\\\\\\\"TP-LINK_112\\\\\\\"}]\\\",\\\"idpicture1\\\":\\\"0d352ebb0bece51df700d376d32b5282\\\",\\\"companyDetailAddress\\\":\\\"湖南省-长沙市-雨花区时代阳光大道489号中航城47栋809\\\",\\\"localIp\\\":\\\"10.185.67.54\\\",\\\"userSecondContactName\\\":\\\"张三\\\",\\\"idpicture0\\\":\\\"0d352ebb0bece51df700d376d32b5281\\\",\\\"longitude\\\":\\\"121.087764\\\",\\\"careerType\\\":\\\"03\\\",\\\"userHomeAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"contactName\\\":\\\"张三\\\",\\\"ifInLangQiao\\\":\\\"1\\\",\\\"taxMonthlyIncomeSection\\\":\\\"03\\\",\\\"userSecondContactRelation\\\":\\\"01\\\",\\\"userHighestEducation\\\":\\\"01\\\",\\\"contactRalation\\\":\\\"配偶\\\",\\\"userSecondContactPhone\\\":\\\"13718888888\\\",\\\"isBreak\\\":\\\"01\\\",\\\"imei\\\":\\\"789229043557578\\\",\\\"contactPhone\\\":\\\"13718888888\\\",\\\"userMarriageStatus\\\":\\\"01\\\"},\\\"sessionId\\\":\\\"0f814130c62b0f8e2e1dd26a8f060232\\\",\\\"transactionId\\\":\\\"0f814130c62b0f8e2e1dd26a8f060232\\\",\\\"basicInfo\\\":{\\\"prcid\\\":\\\"420101199406124611\\\",\\\"phone\\\":\\\"13004711512\\\",\\\"customerId\\\":\\\"123456654213\\\",\\\"name\\\":\\\"贺晨涛\\\",\\\"bankcard\\\":\\\"6222023605477761761\\\"}},\\\"reqSn\\\":\\\"11111\\\",\\\"timestamp\\\":\\\"22222\\\"},\\\"profile\\\":\\\"test\\\"},\\\"diversionFlag\\\":false},\\\"faceInfoBO\\\":{\\\"facePhoto\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"f4398f7d-d9ac-4f60-8ff6-aa45093aa0a1\\\",\\\"filePath\\\":\\\"channelcore/DDJR/face/photo/\\\"},\\\"photo1\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo2\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo3\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo4\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"supplier\\\":\\\"TC\\\"},\\\"identificationInfoBO\\\":{\\\"idCardBack\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"4bf483a1-d155-475e-9798-f48843bc0ccb\\\",\\\"filePath\\\":\\\"channelcore/DDJR/idCard/photo/\\\"},\\\"idCardFront\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"1c1c32d7-d49a-402a-9cc7-b8ff06f0848b\\\",\\\"filePath\\\":\\\"channelcore/DDJR/idCard/photo/\\\"},\\\"identificationAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"identificationNo\\\":\\\"01\\\",\\\"issueGroup\\\":\\\"南京市公安局江宁分局\\\",\\\"name\\\":\\\"贺晨涛\\\",\\\"nation\\\":\\\"汉\\\"},\\\"lawId\\\":\\\"90289bdc-5c1e-4e28-8909-3ce58dff77e0\\\",\\\"lbsInfoBO\\\":{\\\"detailAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"ip\\\":\\\"10.185.67.54\\\",\\\"meridian\\\":\\\"121.087764\\\",\\\"parallel\\\":\\\"30.019109\\\"},\\\"uid\\\":\\\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\\\",\\\"userBaseInfoBO\\\":{\\\"auditMobile\\\":\\\"13004711512\\\",\\\"companyName\\\":\\\"度小满科技有限公司\\\",\\\"educationEnum\\\":\\\"DOCTOR\\\",\\\"identificationNo\\\":\\\"420101199406124611\\\",\\\"marriageEnum\\\":\\\"UN_MARRIAGED\\\",\\\"mobile\\\":\\\"13004711512\\\",\\\"name\\\":\\\"贺晨涛\\\",\\\"sex\\\":\\\"男\\\",\\\"workType\\\":\\\"工人/服务人员\\\"},\\\"userId\\\":\\\"123456654213\\\"}\",\"channel\":\"DXM\",\"createdAt\":1691137392000,\"cuid\":\"123456654213\",\"extInfo\":\"null\",\"id\":5925,\"lawId\":\"90289bdc-5c1e-4e28-8909-3ce58dff77e0\",\"message\":\"提交成功\",\"serial\":\"0f814130c62b0f8e2e1dd26a8f060233\",\"status\":\"SUBMIT_SUCCESS\",\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"updatedAt\":1693298179000}";
                    return JSON.parseObject(str, UserApplyLog.class);
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"id\":831,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"appId\",\"field_name\":\"合作方对应的 app ID\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.appId\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":\"{\\\"NOT_EMPTY\\\":{}}\",\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"},{\"id\":832,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"method\",\"field_name\":\"业务接口标识\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.method\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":\"{\\\"NOT_EMPTY\\\":{}}\",\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"},{\"id\":833,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"version\",\"field_name\":\"版本号\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.version\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":\"{\\\"NOT_EMPTY\\\":{}}\",\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"},{\"id\":834,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"timestamp\",\"field_name\":\"时间戳\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.timestamp\",\"outer_field_type\":\"Long\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":\"{\\\"NOT_EMPTY\\\":{}}\",\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"},{\"id\":835,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"sign\",\"field_name\":\"数字签名\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.sign\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":\"{\\\"NOT_EMPTY\\\":{}}\",\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"},{\"id\":836,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"key\",\"field_name\":\"加密秘钥\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.key\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":\"{\\\"NOT_EMPTY\\\":{}}\",\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"},{\"id\":837,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"params\",\"field_name\":\"业务参数\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params\",\"outer_field_type\":\"Object\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":\"{\\\"NOT_EMPTY\\\":{}}\",\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"},{\"id\":838,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"userId\",\"field_name\":\"用户id\",\"inner_field_path\":\"$.userId\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.userId\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":\"{\\\"NOT_EMPTY\\\":{}}\",\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"},{\"id\":839,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"applyNo\",\"field_name\":\"授信申请流水号\",\"inner_field_path\":\"$.applyNo\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.applyNo\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":\"{\\\"NOT_EMPTY\\\":{}}\",\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"},{\"id\":840,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"outBizNo\",\"field_name\":\"授信外部单号\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.outBizNo\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 18:30:41\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 18:30:41\",\"update_by\":\"SYSTEM\"}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"id\":761,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"openId\",\"field_name\":\"合作方用户ID\",\"inner_field_path\":\"$.userId\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.openId\",\"outer_field_type\":\"String\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":762,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"applyNo\",\"field_name\":\"授信申请流水号\",\"inner_field_path\":\"$.applyNo\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.applyNo\",\"outer_field_type\":\"String\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":763,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"outOrderNo\",\"field_name\":\"授信外部订单号\",\"inner_field_path\":\"$.applyNo\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.outOrderNo\",\"outer_field_type\":\"String\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":764,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"applyResult\",\"field_name\":\"授信申请结果\",\"inner_field_path\":\"$.result\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.applyResult\",\"outer_field_type\":\"String\",\"field_parent\":\"data\",\"field_handle_type\":\"{\\\"handleType\\\":\\\"CODE_MAP\\\",\\\"method\\\":\\\"codeMap\\\",\\\"handleParam\\\":{\\\"sourceCode\\\":\\\"$.result\\\",\\\"codeMap\\\":{\\\"S\\\":\\\"PASS\\\",\\\"F\\\":\\\"REFUSE\\\"}},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CodeMapFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":765,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"refuseInfo\",\"field_name\":\"拒绝原因\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.refuseInfo\",\"outer_field_type\":\"Object\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":766,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"code\",\"field_name\":\"拒绝原因码\",\"inner_field_path\":\"$.result\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.refuseInfo.code\",\"outer_field_type\":\"String\",\"field_parent\":\"refuseInfo\",\"field_handle_type\":\"{\\\"handleType\\\":\\\"CODE_MAP\\\",\\\"method\\\":\\\"codeMap\\\",\\\"handleParam\\\":{\\\"sourceCode\\\":\\\"$.result\\\",\\\"codeMap\\\":{\\\"F\\\":\\\"R006\\\"}},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CodeMapFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":767,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"message\",\"field_name\":\"拒绝原因描述\",\"inner_field_path\":\"$.result\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.refuseInfo.message\",\"outer_field_type\":\"String\",\"field_parent\":\"refuseInfo\",\"field_handle_type\":\"{\\\"handleType\\\":\\\"CODE_MAP\\\",\\\"method\\\":\\\"codeMap\\\",\\\"handleParam\\\":{\\\"sourceCode\\\":\\\"$.result\\\",\\\"codeMap\\\":{\\\"F\\\":\\\"授信拒绝\\\"}},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CodeMapFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":768,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"refuseControlDays\",\"field_name\":\"授信拒绝管控期（天）\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.refuseControlDays\",\"outer_field_type\":\"Integer\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"30\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":769,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"limitType\",\"field_name\":\"额度类型\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.limitType\",\"outer_field_type\":\"String\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"CIRCLE\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":770,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"creditLimit\",\"field_name\":\"授信总额度\",\"inner_field_path\":\"$.limit\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.creditLimit\",\"outer_field_type\":\"BigDecimal\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":771,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"remainLimit\",\"field_name\":\"可用额度\",\"inner_field_path\":\"$.maxAmount\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.remainLimit\",\"outer_field_type\":\"BigDecimal\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":772,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"limitExpireDate\",\"field_name\":\"额度失效日期\",\"inner_field_path\":\"$.expiryTime\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.limitExpireDate\",\"outer_field_type\":\"String\",\"field_parent\":\"data\",\"field_handle_type\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"date2Str\\\",\\\"handleParam\\\":{\\\"date\\\":\\\"$.expiryTime\\\",\\\"format\\\":\\\"yyyyMMdd\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":773,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"productInfo\",\"field_name\":\"用户自定义产品信息\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.productInfo\",\"outer_field_type\":\"Object\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":774,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"dayRate\",\"field_name\":\"日利率\",\"inner_field_path\":\"$.loanDayRate[0]\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.productInfo.dayRate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":775,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"annualRate\",\"field_name\":\"年利率\",\"inner_field_path\":\"$.loanRate[0]\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.productInfo.annualRate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":776,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"repayMethod\",\"field_name\":\"还款方式\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.productInfo.repayMethod\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"FIXED_INSTALLMENT\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":777,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"overdueDayRate\",\"field_name\":\"逾期日利率\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.productInfo.overdueDayRate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":778,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"earlyRepay\",\"field_name\":\"是否可提前还款\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.productInfo.earlyRepay\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":\"{\\n    \\\"handleType\\\":\\\"CREDIT_APPLY\\\",\\n    \\\"method\\\":\\\"supportEarlyRepay\\\",\\n    \\\"handleParam\\\":{\\n    },\\n    \\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo\\\"\\n}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":779,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"termNum\",\"field_name\":\"期数\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.productInfo.termNum\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":780,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"tempAnnualRate\",\"field_name\":\"临时年利率\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.productInfo.tempAnnualRate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":781,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":2,\"field_key\":\"tempAnnualRateExpireDate\",\"field_name\":\"临时利率到期日\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.productInfo.tempAnnualRateExpireDate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":782,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"extInfo\",\"field_name\":\"扩展字段\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data.extInfo\",\"outer_field_type\":\"Object\",\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":783,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"flowNo\",\"field_name\":\"每次请求的唯一标识 ID\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.flowNo\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":\"{\\\"handleType\\\":\\\"STRING\\\",\\\"method\\\":\\\"uuid\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.StringFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":784,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"success\",\"field_name\":\"方法调用是否成功\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.success\",\"outer_field_type\":\"Boolean\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":785,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"code\",\"field_name\":\"响应码\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.code\",\"outer_field_type\":\"Integer\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":786,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"desc\",\"field_name\":\"描述\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.desc\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":787,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"sign\",\"field_name\":\"数字签名\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.sign\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":788,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"key\",\"field_name\":\"加密秘钥\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.key\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":789,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"timestamp\",\"field_name\":\"时间戳\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.timestamp\",\"outer_field_type\":\"Long\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"},{\"id\":790,\"channel\":\"HTJR\",\"interface_code\":\"queryCredit\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"data\",\"field_name\":\"业务参数\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data\",\"outer_field_type\":\"Object\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"id\":19,\"channel\":\"HTJR\",\"interface_name\":\"查询授信结果\",\"interface_code\":\"queryCredit\",\"method_field\":\"$.method\",\"method_value\":\"credit.apply.result\",\"service_type\":\"queryCredit\",\"use_config\":1,\"interface_type\":\"HTTP_IN\",\"gateway\":null,\"url\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 16:05:09\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 16:05:09\",\"update_by\":\"SYSTEM\"}";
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

                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setRepayConfig(repayConfig);
                    channelConfig.setCreditConfig(creditConfig);

                    return channelConfig;
                });
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, HTJR.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.QUERY_CREDIT);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.QUERY_CREDIT);
        String requestStr = "{\"method\":\"credit.apply.result\",\"params\":{\"applyNo\":\"cDd3bfbe-0ddA-AaAe-daef-Df563fbcC7ED\",\"userId\":\"F24eDaCF-4a41-3a44-BbD2-dfaB6b9CBA06\"}}";
        Request request = configConvert.convertorToRequest(requestStr, QueryCreditRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, HTJR.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.QUERY_CREDIT);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.QUERY_CREDIT);
        String requestStr = "{\"method\":\"credit.apply.result\",\"params\":{\"applyNo\":\"cDd3bfbe-0ddA-AaAe-daef-Df563fbcC7ED\",\"userId\":\"F24eDaCF-4a41-3a44-BbD2-dfaB6b9CBA06\"}}";
        Request request = configConvert.convertorToRequest(requestStr, CreditApplyRequest.class);
        System.out.println(JSON.toJSONString(request));

        DefaultResponseBody defaultResponseBody = new DefaultResponseBody();
        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());

        Object o = configConvert.convertToDto(defaultResponseBody);
        System.out.println(JSON.toJSONString(o));

        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_F.getCode());
        defaultResponseBody.setReasonMsg("存量户");

        o = configConvert.convertToDto(defaultResponseBody);
        System.out.println(JSON.toJSONString(o));
    }

}
