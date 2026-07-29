package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.CreditApplyResultService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2024/8/15 10:31
 */
public class BairongCreditAssetResultRabbitMqHandlerTest {

    @InjectMocks
    private BairongCreditAssetResultRabbitMqHandler bairongCreditAssetResultRabbitMqHandler;
    @Spy
    private CreditApplyResultService creditApplyResultNotify;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private ICreditResultService creditResultService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private CommonService commonService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(creditApplyResultNotify, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(creditApplyResultNotify, "userApplyLogWrapMapper", userApplyLogWrapMapper);
        ReflectionTestUtils.setField(creditApplyResultNotify, "channelcoreProductImpl", channelcoreProductImpl);

        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApplyLog userApplyLog = new UserApplyLog();
                    return userApplyLog;
                });

        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApply userApply = new UserApply();
                    return userApply;
                });

        Mockito.when(creditResultService.auditResultMqProcess(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return new UserApiAccountOutBo();
                });

        Mockito.when(creditQueryService.creditQuery(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"2100016424\",\"applyTime\":1661851072000,\"approvalTime\":1661851087000,\"expiryTime\":4817524637000,\"feeRateInfoList\":[{\"annualFeeRate\":0.3599,\"dayFeeRate\":6.0E-4,\"feeRate\":0.0201,\"stage\":3},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0179,\"stage\":6},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0171,\"stage\":12}],\"identificationNo\":\"420101197101264868\",\"lawId\":\"d5247e24-d6ef-43e2-8715-13bccdb59ddb\",\"limit\":10000000,\"loanDayRate\":[6.0E-4,5.0E-4,5.0E-4],\"loanRate\":[0.3599,0.3599,0.3599],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"uid\":\"564fa68a-16d7-48f3-b1dd-ee642140bc88\",\"userApplyPrimaryId\":38304,\"userId\":\"a3ede3fb3e4b5ad0d81947a0f88a954a\"}";
                    QueryCreditResponse queryCreditResponse = JSON.parseObject(str, QueryCreditResponse.class);
                    return queryCreditResponse;
                })
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"2100016424\",\"applyTime\":1661851072000,\"approvalTime\":1661851087000,\"expiryTime\":4817524637000,\"feeRateInfoList\":[{\"annualFeeRate\":0.3599,\"dayFeeRate\":6.0E-4,\"feeRate\":0.0201,\"stage\":3},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0179,\"stage\":6},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0171,\"stage\":12}],\"identificationNo\":\"420101197101264868\",\"lawId\":\"d5247e24-d6ef-43e2-8715-13bccdb59ddb\",\"limit\":10000000,\"loanDayRate\":[6.0E-4,5.0E-4,5.0E-4],\"loanRate\":[0.3599,0.3599,0.3599],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"uid\":\"564fa68a-16d7-48f3-b1dd-ee642140bc88\",\"userApplyPrimaryId\":38304,\"userId\":\"a3ede3fb3e4b5ad0d81947a0f88a954a\"}";
                    QueryCreditResponse queryCreditResponse = JSON.parseObject(str, QueryCreditResponse.class);
                    queryCreditResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
                    return queryCreditResponse;
                });

        Mockito.when(configsUtil.getChannelParam(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("stageList","[3,6,12]");
                    return jsonObject;
                });

        Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    BairongNotifOutDTO notifOut = new BairongNotifOutDTO();
                    notifOut.setCode(50003);
                    return notifOut;
                });

        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByLawId(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApplyLog userApplyLog = new UserApplyLog();
                    return userApplyLog;
                });
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, BairongSystemConstant.RouteName_Code);
        ParameterThreadLocal.setRequestChannel(BairongSystemConstant.RouteName_Code);

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> true);

        String str = "{\"result\":\"DENIED\",\"uid\":\"140ec69a-5323-4931-a910-c1405e7d7390\",\"lawId\":\"80a38209-b682-4a92-8916-4a522e2a9c0e\",\"auditResultDetail\":[{\"bankCode\":null,\"assetId\":null,\"price\":null,\"limit\":null,\"assetType\":\"HEAVY_ASSET\",\"status\":\"DENIED\"}],\"limitDetailList\":null,\"_EVENT_TRACK_ID\":\"50dfc2af-2f2a-4d22-9930-bcde106c26bd\",\"channel\":\"BRYC\"}";
        bairongCreditAssetResultRabbitMqHandler.handle(JSON.parseObject(str, CreditAssetResultRabbitMqRequest.class));

        String str1 = "{\"result\":\"ACCEPTED\",\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"lawId\":\"8755b23a-8dcb-42d0-94c6-478d6f638bc5\",\"auditResultDetail\":[{\"bankCode\":null,\"assetId\":null,\"price\":null,\"limit\":null,\"assetType\":\"HEAVY_ASSET\",\"status\":\"ACCEPTED\"}],\"limitDetailList\":[{\"customerCreditAcl\":1580000,\"assetsType\":null,\"customerAvailableAcl\":1106306,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":1000000,\"frozen\":false,\"visibleCreditAcl\":1000000,\"riskAvailableAcl\":763153,\"limitType\":null,\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1691889102000,\"businessTypeName\":\"还呗客户层\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"HB_VIRTUAL\",\"visibleAvailableAcl\":763153,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"HB_LV0\"},{\"customerCreditAcl\":1000000,\"assetsType\":null,\"customerAvailableAcl\":763153,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":1000000,\"frozen\":false,\"visibleCreditAcl\":1000000,\"riskAvailableAcl\":763153,\"limitType\":null,\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1723689307000,\"businessTypeName\":\"API资产接入\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"HB_LV0\",\"visibleAvailableAcl\":763153,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"API_ASSET_LV1\"},{\"customerCreditAcl\":1000000,\"assetsType\":null,\"customerAvailableAcl\":763153,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":1000000,\"frozen\":false,\"visibleCreditAcl\":1000000,\"riskAvailableAcl\":763153,\"limitType\":null,\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1723689307000,\"businessTypeName\":\"API资产接入\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"API_ASSET_LV1\",\"visibleAvailableAcl\":763153,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"API_ASSET_LV2\"},{\"customerCreditAcl\":1000000,\"assetsType\":\"HEAVY\",\"customerAvailableAcl\":763153,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":1000000,\"frozen\":false,\"visibleCreditAcl\":1000000,\"riskAvailableAcl\":763153,\"limitType\":\"CYCLE\",\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1723689307000,\"businessTypeName\":\"API资产接入-重\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"API_ASSET_LV2\",\"visibleAvailableAcl\":763153,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"API_ASSET\"},{\"customerCreditAcl\":1000000,\"assetsType\":\"HEAVY\",\"customerAvailableAcl\":1000000,\"lightCreditAcl\":0,\"channel\":\"BRYC\",\"leafAccount\":true,\"riskCreditAcl\":1000000,\"frozen\":false,\"visibleCreditAcl\":1000000,\"riskAvailableAcl\":763153,\"limitType\":\"CYCLE\",\"accountStatus\":\"ACTIVE\",\"availableLimit\":1000000,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1723689307000,\"businessTypeName\":\"API资产接入-重-百融云创\",\"usedLimit\":0,\"lightAvailableAcl\":0,\"parentBusinessType\":\"API_ASSET\",\"visibleAvailableAcl\":763153,\"limit\":1000000,\"tempLimit\":null,\"expireDate\":1726243200000,\"businessType\":\"API_ASSET_BRYC\"},{\"customerCreditAcl\":580000,\"assetsType\":null,\"customerAvailableAcl\":343153,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":580000,\"frozen\":false,\"visibleCreditAcl\":580000,\"riskAvailableAcl\":343153,\"limitType\":null,\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1691889102000,\"businessTypeName\":\"小额信用贷\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"HB_LV0\",\"visibleAvailableAcl\":343153,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"HB_MICROCREDIT_LV1\"},{\"customerCreditAcl\":430000,\"assetsType\":null,\"customerAvailableAcl\":343153,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":430000,\"frozen\":false,\"visibleCreditAcl\":430000,\"riskAvailableAcl\":343153,\"limitType\":null,\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1691889102000,\"businessTypeName\":\"信用卡代还\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"HB_MICROCREDIT_LV1\",\"visibleAvailableAcl\":343153,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"BALANCE_TRANSFER_LV2\"},{\"customerCreditAcl\":430000,\"assetsType\":\"HEAVY\",\"customerAvailableAcl\":430000,\"lightCreditAcl\":0,\"channel\":\"weapp\",\"leafAccount\":true,\"riskCreditAcl\":430000,\"frozen\":false,\"visibleCreditAcl\":430000,\"riskAvailableAcl\":343153,\"limitType\":\"CYCLE\",\"accountStatus\":\"ACTIVE\",\"availableLimit\":430000,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1691889102000,\"businessTypeName\":\"信用卡代还-重\",\"usedLimit\":0,\"lightAvailableAcl\":0,\"parentBusinessType\":\"BALANCE_TRANSFER_LV2\",\"visibleAvailableAcl\":343153,\"limit\":430000,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"BALANCE_TRANSFER\"},{\"customerCreditAcl\":580000,\"assetsType\":null,\"customerAvailableAcl\":343153,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":580000,\"frozen\":false,\"visibleCreditAcl\":580000,\"riskAvailableAcl\":343153,\"limitType\":null,\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1691889102000,\"businessTypeName\":\"现金分期\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"HB_MICROCREDIT_LV1\",\"visibleAvailableAcl\":343153,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"CASH_LV2\"},{\"customerCreditAcl\":580000,\"assetsType\":\"HEAVY\",\"customerAvailableAcl\":343153,\"lightCreditAcl\":0,\"channel\":\"weapp\",\"leafAccount\":true,\"riskCreditAcl\":580000,\"frozen\":false,\"visibleCreditAcl\":580000,\"riskAvailableAcl\":343153,\"limitType\":\"CYCLE\",\"accountStatus\":\"ACTIVE\",\"availableLimit\":343153,\"uid\":\"95d2b325-5eb5-4133-aab7-09423ee2c3a6\",\"createdDate\":1691889102000,\"businessTypeName\":\"现金分期-重\",\"usedLimit\":236847,\"lightAvailableAcl\":0,\"parentBusinessType\":\"CASH_LV2\",\"visibleAvailableAcl\":343153,\"limit\":580000,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"CASH\"}],\"_EVENT_TRACK_ID\":\"374c4990-1b0a-4180-8e23-aedf47833cb9\",\"channel\":\"BRYC\"}";
        bairongCreditAssetResultRabbitMqHandler.handle(JSON.parseObject(str1, CreditAssetResultRabbitMqRequest.class));

    }
}