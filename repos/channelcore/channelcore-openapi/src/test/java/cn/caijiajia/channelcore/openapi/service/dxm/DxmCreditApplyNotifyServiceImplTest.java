package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.config.service.EncryptDecryptService;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmQueryCreditFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2023/8/29 16:51
 */
public class DxmCreditApplyNotifyServiceImplTest {

    @InjectMocks
    private DxmCreditApplyNotifyServiceImpl dxmCreditApplyNotifyService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Spy
    private DxmQueryCreditFieldHandleServiceImpl dxmQueryCreditFieldHandleService;
    @Spy
    private DxmCallBackService dxmCallBackService;
    @Spy
    private ConfigNotifyService configNotifyService;
    @Mock
    private EncryptDecryptService encryptDecryptService;
    @Mock
    private InterfaceService interfaceService;
    @Mock
    private HttpClientServiceTemplate httpClientServiceTemplate;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(dxmCallBackService, "configNotifyService", configNotifyService);
        ReflectionTestUtils.setField(dxmCallBackService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(configNotifyService, "encryptDecryptService", encryptDecryptService);
        ReflectionTestUtils.setField(configNotifyService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(configNotifyService, "httpClientServiceTemplate", httpClientServiceTemplate);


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

        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"0f814130c62b0f8e2e1dd26a8f060233\",\"approvalTime\":1693216895000,\"expiryTime\":1693670400000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0112,\"stage\":12}],\"lawId\":\"9ea20c8e-b790-43c2-9ec1-e5431153c289\",\"limit\":10000000,\"loanDayRate\":[3.0E-4],\"loanRate\":[0.2399],\"loanTerm\":[12],\"loanUnit\":2,\"maxAmount\":9900000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":40295,\"userId\":\"123456654214\"}";
                    return JSON.parseObject(str, QueryCreditResponse.class);
                });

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
    public void testNotify() {
        UserApply userApply = new UserApply();
        userApply.setUid("485238a2-d9f7-477d-bd08-308fea2251ac");
        userApply.setChannel("dxm");
        dxmCreditApplyNotifyService.notify("S",new UserApiAccountOutBo(),userApply,new UserApplyLog());

    }
}