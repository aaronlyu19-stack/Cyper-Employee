package cn.caijiajia.channelcore.difference.skzx.service.lend;

import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxQueryCreditService;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.account.IAccountDetailStrategy;
import cn.caijiajia.channelcore.service.common.account.impl.AccountApiAssetDetailStrategyImpl;
import cn.caijiajia.channelcore.service.common.account.impl.AccountApiLightDetailStrategyImpl;
import cn.caijiajia.channelcore.service.common.account.impl.AccountCashDetailStrategyImpl;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.defaults.IAssetAccountService;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.mockito.stubbing.Answer;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/2/8 14:32
 */
public class SkzxBlockCodeServiceImplTest {

    @InjectMocks
    private SkzxBlockCodeServiceImpl skzxBlockCodeService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Spy
    private SkzxQueryCreditService queryCreditService;

    @Spy
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private IAssetAccountService assetAccountService;

    @Spy
    private AccountServiceImpl accountService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private AssetAccountClient assetAccountClient;

    @Spy
    private AccountApiAssetDetailStrategyImpl accountApiAssetDetailStrategy;

    @Spy
    private AccountApiLightDetailStrategyImpl accountApiLightDetailStrategy;

    @Spy
    private AccountCashDetailStrategyImpl accountCashDetailStrategy;

    @Spy
    private List<IAccountDetailStrategy> iAccountDetailStrategys = Lists.newArrayList();

    @Spy
    private AccountServiceImpl accountServiceImpl;

    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;

    @Mock
    private PricingFeignClient pricingFeignClient;

    @Mock
    private LoanDelegator loanDelegator;

    @Mock
    private RiskAccountService riskAccountService;

    @Mock
    private CommonService commonService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        iAccountDetailStrategys.add(accountApiAssetDetailStrategy);
        iAccountDetailStrategys.add(accountApiLightDetailStrategy);
        iAccountDetailStrategys.add(accountCashDetailStrategy);

        ReflectionTestUtils.setField(queryCreditService, "creditQueryService", creditQueryService);
        ReflectionTestUtils.setField(queryCreditService, "userApplyLogWrapMapper", userApplyLogWrapMapper);
        ReflectionTestUtils.setField(queryCreditService, "assetAccountService", assetAccountService);
        ReflectionTestUtils.setField(queryCreditService, "userApplyWrapMapper", userApplyWrapMapper);

        ReflectionTestUtils.setField(creditQueryService, "userApplyWrapMapper", userApplyWrapMapper);
        ReflectionTestUtils.setField(creditQueryService, "accountService", accountService);
        ReflectionTestUtils.setField(creditQueryService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(accountService, "userApplyWrapMapper", userApplyWrapMapper);
        ReflectionTestUtils.setField(accountService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(accountService, "assetAccountClient", assetAccountClient);
        ReflectionTestUtils.setField(accountService, "iAccountDetailStrategys", iAccountDetailStrategys);

        ReflectionTestUtils.setField(accountServiceImpl, "userApplyWrapMapper", userApplyWrapMapper);
        ReflectionTestUtils.setField(accountServiceImpl, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(accountServiceImpl, "assetAccountClient", assetAccountClient);
        ReflectionTestUtils.setField(accountServiceImpl, "iAccountDetailStrategys", iAccountDetailStrategys);
        ReflectionTestUtils.setField(accountServiceImpl, "creditAccountFeignClient", creditAccountFeignClient);
        ReflectionTestUtils.setField(accountServiceImpl, "pricingFeignClient", pricingFeignClient);
        ReflectionTestUtils.setField(accountServiceImpl, "loanDelegator", loanDelegator);

        ReflectionTestUtils.setField(accountApiAssetDetailStrategy, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(accountApiAssetDetailStrategy, "accountServiceImpl", accountServiceImpl);

        Mockito.when(commonService.egressPost(Mockito.anyString(),Mockito.anyString(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer((Answer<Object>) invocationOnMock -> {
                    System.out.println(JSON.toJSONString(invocationOnMock.getArguments()[2]));
                    return null;
                });

        Mockito.when(riskAccountService.queryRiskAccountBlockCodeList(Mockito.anyString()))
                .thenAnswer((Answer<List<RiskAccountBlockCodeBO>>) invocationOnMock -> {
                    String result = "[{\n" +
                            "  \"blockCode\": \"BLK030-0\",\n" +
                            "  \"blockType\": \"blockType_bf26892c1a9f\",\n" +
                            "  \"remark\": \"remark_ca0df891c9ff\",\n" +
                            "  \"createdAt\": \"2025-11-21 10:47:47\",\n" +
                            "  \"updatedAt\": \"2025-11-21 10:47:47\",\n" +
                            "  \"scene\": \"scene_4c8856a9eaec\",\n" +
                            "  \"updatedName\": \"updatedName_1837d85c8237\",\n" +
                            "  \"reasonCode\": \"reasonCode_b710fa631fda\",\n" +
                            "  \"expireDate\": \"2025-11-21 10:47:47\",\n" +
                            "  \"businessType\": \"businessType_2deb6ad9c781\"\n" +
                            "}]";
                    return JSON.parseObject(result, new TypeReference<List<RiskAccountBlockCodeBO>>() {
                    });
                });

        Mockito.when(configsUtil.filterRiskPeriodChannels(Mockito.anyString()))
                .thenAnswer((Answer<Boolean>) invocationOnMock -> false);

        Mockito.when(loanDelegator.queryAccounts(Mockito.any()))
                .thenAnswer((Answer<List<AccountQueryResp>>) invocationOnMock -> {
                    String result = "[{\"accountNo\":\"01316160681601\",\"auditMobile\":\"18266768899\",\"businessType\":\"BALANCE_TRANSFER\",\"createdAt\":1655290481000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"limitType\":\"CYCLE\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681607\",\"auditMobile\":\"18266768899\",\"businessType\":\"TRAFFIC_TRANSFER\",\"createdAt\":1646205602000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681604\",\"auditMobile\":\"18266768899\",\"businessType\":\"CASH\",\"createdAt\":1623045977000,\"customerNo\":\"013162479353\",\"expiredAt\":1781712000000,\"identificationNo\":\"420101198202124623\",\"limitType\":\"CYCLE\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681611\",\"auditMobile\":\"18266768899\",\"businessType\":\"TT_CASH\",\"createdAt\":1627982291000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681603\",\"auditMobile\":\"18266768899\",\"businessType\":\"CREDIT_TRANSACTION\",\"createdAt\":1623045977000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"limitType\":\"CYCLE\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681614\",\"auditMobile\":\"18266768899\",\"businessType\":\"HUGE_LOAN\",\"createdAt\":1655880305000,\"customerNo\":\"013162479353\",\"expiredAt\":1750435200000,\"identificationNo\":\"420101198202124623\",\"limitType\":\"CYCLE\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681620\",\"auditMobile\":\"18266768899\",\"businessType\":\"HB_IMPREST\",\"createdAt\":1646186076000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"limitType\":\"CYCLE\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681615\",\"auditMobile\":\"18266768899\",\"businessType\":\"ENJOY_PAY\",\"createdAt\":1623045977000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"limitType\":\"CYCLE\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681621\",\"auditMobile\":\"18266768899\",\"businessType\":\"FUN_PAY\",\"createdAt\":1623045977000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"limitType\":\"CYCLE\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681622\",\"auditMobile\":\"18266768899\",\"businessType\":\"API_ASSET\",\"createdAt\":1622615312000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"limitType\":\"CYCLE\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"3f1f3bac-c97e-4e98-9b1d-8b5839a473c3\",\"auditMobile\":\"18266768899\",\"businessType\":\"API_LIGHT\",\"createdAt\":1655289935000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"},{\"accountNo\":\"01316160681618\",\"auditMobile\":\"18266768899\",\"businessType\":\"BUSINESS_LOAN\",\"createdAt\":1623045977000,\"customerNo\":\"013162479353\",\"identificationNo\":\"420101198202124623\",\"limitType\":\"CYCLE\",\"mobile\":\"18266768899\",\"name\":\"孔晨涛\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\"}]";
                    return JSON.parseArray(result,AccountQueryResp.class);
                });

        Mockito.when(pricingFeignClient.queryUserLevelPricing(Mockito.any()))
                .thenAnswer((Answer<List<UserLevelPricingBo>>) invocationOnMock -> {
                    String result = "[{\"channel\":\"SKZX\",\"marketing\":0.03,\"productCd\":\"API_ASSET_SELF\",\"stagePricingBoList\":[{\"feeType\":\"annualFeeRate\",\"feeValue\":0.2699,\"stageNo\":\"12\"},{\"feeType\":\"annualFeeRate\",\"feeValue\":0.2199,\"stageNo\":\"3\"},{\"feeType\":\"annualFeeRate\",\"feeValue\":0.2399,\"stageNo\":\"6\"},{\"feeType\":\"feeRate\",\"feeValue\":1.267E-4,\"stageNo\":\"12\"},{\"feeType\":\"feeRate\",\"feeValue\":1.229E-4,\"stageNo\":\"3\"},{\"feeType\":\"feeRate\",\"feeValue\":1.185E-4,\"stageNo\":\"6\"}],\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\",\"userLevel\":\"350000\"}]";
                    return JSON.parseArray(result,UserLevelPricingBo.class);
                });

        Mockito.when(creditAccountFeignClient.listLimitsV1(Mockito.any()))
                .thenAnswer((Answer<List<GetLimitResp>>) invocationOnMock -> {
                    String result = "[{\"accountExtendResp\":{},\"accountNo\":\"0131624793532213\",\"accountStatus\":\"ACTIVE\",\"assetsType\":\"HEAVY\",\"availableLimit\":10000000,\"businessType\":\"API_ASSET_SKZX\",\"businessTypeName\":\"API资产接入-重-360借条\",\"channel\":\"SKZX\",\"createdDate\":1672134729000,\"customerAvailableAcl\":10000000,\"customerCreditAcl\":10000000,\"frozen\":false,\"leafAccount\":true,\"lightAvailableAcl\":0,\"lightCreditAcl\":0,\"limit\":10000000,\"limitType\":\"CYCLE\",\"parentBusinessType\":\"API_ASSET\",\"riskAvailableAcl\":10000000,\"riskCreditAcl\":10000000,\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\",\"usedLimit\":0}]";
                    return JSON.parseArray(result,GetLimitResp.class);
                });

        Mockito.when(assetAccountClient.queryAssetAccount(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer((Answer<String>) invocationOnMock -> "API_ASSET_SKZX");

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenAnswer((Answer<JSONObject>) invocationOnMock -> {
                    String result = "{\"signUrlPrefix\":\"https://c.sit.lattebank.com\",\"appOrderinfoShow\":false,\"appContractShow\":false,\"stageList\":[3,6,12],\"signedAndSendCode\":true,\"checkAccessReject\":false,\"creditLink\":\"https://c.sit.lattebank.com/applyweb/api-info?supplementSource=common&businessScene=360&userId=%s&creditApplyNo=%s&productCode=%s\",\"lendSource\":[\"API_SKZX\"],\"sceneCodes\":[\"APPLY_STEP\",\"LOAN_STEP\",\"BINDCARD_STEP\"],\"creditTemplate\":\"SKZX_APPLY\",\"creditResultNotify\":\"/ice/gw/\",\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"availableQuotaChangeNotify\":\"/ice/gw/\",\"supplier\":\"TC\",\"appId\":\"ICE_HUANBEI_36\",\"accessTypeList\":[\"LOCAL_WHITELIST\",\"AUDIT_CORE\"],\"lendProduct\":\"API_ASSET_SELF\",\"isNewContract\":true,\"cardSystemCode\":\"SKZX\",\"egressAlias\":\"egress_api_skzx\",\"lendAuditResultNotify\":\"/ice/gw/\",\"accessFactor\":\"MD5_TYPE_CERTIFICATENO\",\"productId\":\"ICE_HUANBEI_36\",\"applyChannel\":\"SKZX\",\"canPrepay\":0,\"repayPlanNotify\":\"/ice/gw/\",\"creditSync\":\"/ice/gw/\",\"lendResultNotify\":\"/ice/gw/\",\"repayResultNotify\":\"/ice/gw/\",\"accessTimeOut\":1500,\"appBindCardShow\":false,\"checkAccessRejectDays\":30,\"channelName\":\"360数科智信\",\"businessType\":[\"API_ASSET\"],\"cardFunction\":\"SKZX\",\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"loanStatusNotify\":\"/ice/gw/\"}";
                    return JSON.parseObject(result);
                });

        Mockito.when(userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer((Answer<UserApplyLog>) invocationOnMock -> {
                    String result = "{\"applyInfo\":\"{\\\"applyNo\\\":\\\"C280E9F3-D1B7-7A81-c4b3-c8A85114C8ED4\\\",\\\"channel\\\":\\\"SKZX\\\",\\\"channelParams\\\":{\\\"api_append_access_outs\\\":{}},\\\"contactInfoBO\\\":{\\\"closeMobile\\\":\\\"18266768891\\\",\\\"closeName\\\":\\\"孔晨\\\",\\\"commonMobile\\\":\\\"18266768892\\\",\\\"commonName\\\":\\\"孔涛\\\",\\\"contactNameFst\\\":\\\"孔晨\\\",\\\"contactNameSec\\\":\\\"孔涛\\\",\\\"contactNbrFst\\\":\\\"18266768891\\\",\\\"contactNbrSec\\\":\\\"18266768892\\\",\\\"contactRelFst\\\":\\\"夫妻\\\",\\\"contactRelSec\\\":\\\"其他\\\"},\\\"cuid\\\":\\\"12cdw1xsds1111\\\",\\\"extendData\\\":{\\\"originRequest\\\":{\\\"linkmanInfo\\\":{\\\"relationshipB\\\":\\\"70\\\",\\\"relationshipA\\\":\\\"20\\\",\\\"phoneB\\\":\\\"18266768892\\\",\\\"nameB\\\":\\\"孔涛\\\",\\\"nameA\\\":\\\"孔晨\\\",\\\"phoneA\\\":\\\"18266768891\\\"},\\\"userInfo\\\":{\\\"education\\\":\\\"60\\\",\\\"province\\\":\\\"650000\\\",\\\"city\\\":\\\"659000\\\",\\\"marriage\\\":\\\"10\\\",\\\"district\\\":\\\"659010\\\",\\\"idCardNo\\\":\\\"420101198202124623\\\",\\\"addrDetail\\\":\\\"新疆维吾尔自治区阿勒泰地区胡杨河市\\\",\\\"mobile\\\":\\\"18266768899\\\",\\\"name\\\":\\\"孔晨涛\\\",\\\"workAddr\\\":\\\"新疆维吾尔自治区阿勒泰地区胡杨河市1111\\\",\\\"monthlyIncome\\\":\\\"2\\\"},\\\"agreementTime\\\":\\\"20221223155101\\\",\\\"bankCardInfo\\\":{\\\"bankCode\\\":\\\"0005\\\",\\\"bankCardNo\\\":\\\"327838290392033232323\\\",\\\"userMobile\\\":\\\"18266768899\\\",\\\"idCardNo\\\":\\\"420101198202124623\\\",\\\"userName\\\":\\\"孔晨涛\\\"},\\\"productCode\\\":\\\"huanbei\\\",\\\"idCardOcrInfo\\\":{},\\\"geoInfo\\\":{\\\"latitude\\\":\\\"17.0914633\\\",\\\"longitude\\\":\\\"21.150069\\\"},\\\"creditApplyNo\\\":\\\"C280E9F3-D1B7-7A81-c4b3-c8A85114C8ED4\\\",\\\"applyTime\\\":\\\"20221223155101\\\",\\\"faceInfo\\\":{\\\"assayType\\\":\\\"FACEAA\\\",\\\"assayTime\\\":\\\"20221223155101\\\"},\\\"userId\\\":\\\"12cdw1xsds1111\\\"},\\\"diversionFlag\\\":false},\\\"faceInfoBO\\\":{\\\"facePhoto\\\":{\\\"bucketName\\\":\\\"lattebank-applycenter-sit\\\",\\\"fileName\\\":\\\"f4398f7d-d9ac-4f60-8ff6-aa45093aa0a1\\\",\\\"filePath\\\":\\\"channelcore/DDJR/face/photo/\\\"},\\\"photo1\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo2\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo3\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"photo4\\\":{\\\"$ref\\\":\\\"$.faceInfoBO.facePhoto\\\"},\\\"supplier\\\":\\\"TC\\\"},\\\"identificationInfoBO\\\":{\\\"identificationAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"identificationNo\\\":\\\"420101198202124623\\\",\\\"issueGroup\\\":\\\"关南京市公安局江宁分局\\\",\\\"name\\\":\\\"孔晨涛\\\",\\\"nation\\\":\\\"汉\\\",\\\"validDate\\\":\\\"2010.04.05-2030.04.05\\\"},\\\"lawId\\\":\\\"973849d5-e0f1-4ff7-a479-8740f958d32b\\\",\\\"lbsInfoBO\\\":{\\\"city\\\":\\\"新疆维吾尔自治区自治区直辖县级行政区划\\\",\\\"countryTown\\\":\\\"新疆维吾尔自治区阿勒泰地区胡杨河市\\\",\\\"detailAddress\\\":\\\"新疆维吾尔自治区阿勒泰地区胡杨河市\\\",\\\"meridian\\\":\\\"21.150069\\\",\\\"parallel\\\":\\\"17.0914633\\\",\\\"province\\\":\\\"新疆维吾尔自治区\\\"},\\\"uid\\\":\\\"49a32204-fb29-446a-8ff5-0b0975b4c222\\\",\\\"userBaseInfoBO\\\":{\\\"auditMobile\\\":\\\"18266768899\\\",\\\"birthDay\\\":\\\"19820212\\\",\\\"educationEnum\\\":\\\"SENIOR_SCHOOL\\\",\\\"identificationNo\\\":\\\"420101198202124623\\\",\\\"marriageEnum\\\":\\\"MARRIAGED\\\",\\\"mobile\\\":\\\"18266768899\\\",\\\"name\\\":\\\"孔晨涛\\\",\\\"residenceAddress\\\":\\\"新疆维吾尔自治区阿勒泰地区胡杨河市\\\",\\\"sex\\\":\\\"女\\\",\\\"workType\\\":\\\"其他\\\"},\\\"userId\\\":\\\"12cdw1xsds1111\\\"}\",\"channel\":\"SKZX\",\"createdAt\":1672134661000,\"cuid\":\"12cdw1xsds1111\",\"extInfo\":\"null\",\"id\":4214,\"lawId\":\"973849d5-e0f1-4ff7-a479-8740f958d32b\",\"message\":\"提交成功\",\"serial\":\"C280E9F3-D1B7-7A81-c4b3-c8A85114C8ED4\",\"status\":\"SUBMIT_SUCCESS\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\",\"updatedAt\":1672134726000}";
                    return JSON.parseObject(result,UserApplyLog.class);
                });

        Mockito.when(userApplyWrapMapper.getUserApplyByCuidAndSerial(Mockito.anyString(),Mockito.anyString(),Mockito.anyString()))
                .thenAnswer((Answer<UserApply>) invocationOnMock -> {
                    String result = "{\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"SKZX\",\"createdAt\":1672134721000,\"creditLimit\":10000000,\"cuid\":\"12cdw1xsds1111\",\"firstBusType\":\"API_ASSET\",\"id\":39113,\"lawid\":\"973849d5-e0f1-4ff7-a479-8740f958d32b\",\"lightLimit\":0,\"serial\":\"C280E9F3-D1B7-7A81-c4b3-c8A85114C8ED4\",\"status\":\"ACCEPTED\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\",\"updatedAt\":1672134730000}";
                    return JSON.parseObject(result,UserApply.class);
                });

        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer((Answer<UserApply>) invocationOnMock -> {
                    String result = "{\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"SKZX\",\"createdAt\":1672134721000,\"creditLimit\":10000000,\"cuid\":\"12cdw1xsds1111\",\"firstBusType\":\"API_ASSET\",\"id\":39113,\"lawid\":\"973849d5-e0f1-4ff7-a479-8740f958d32b\",\"lightLimit\":0,\"serial\":\"C280E9F3-D1B7-7A81-c4b3-c8A85114C8ED4\",\"status\":\"ACCEPTED\",\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\",\"updatedAt\":1672134730000}";
                    return JSON.parseObject(result,UserApply.class);
                });
    }

    @Test
    public void blockCodeNotify() {
        skzxBlockCodeService.blockCodeNotify(JSON.parseObject("{\"uid\":\"49a32204-fb29-446a-8ff5-0b0975b4c222\",\"operateType\":\"ADD\",\"operateDate\":1675753314840,\"blockCode\":null,\"blockCodeNew\":\"BLK030-0\",\"remark\":\"管制动作\",\"blockCodeType\":\"FORBID\",\"blockReasonCode\":\"AFHL030\"}", BlockCodeRabbitMqRequest.class));
    }
}