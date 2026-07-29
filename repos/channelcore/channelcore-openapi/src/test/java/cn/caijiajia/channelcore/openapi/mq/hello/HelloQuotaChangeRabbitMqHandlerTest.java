package cn.caijiajia.channelcore.openapi.mq.hello;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.handle.credit.QueryCreditV2HandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/10/17 16:04
 */
public class HelloQuotaChangeRabbitMqHandlerTest {
    @InjectMocks
    private HelloQuotaChangeRabbitMqHandler helloQuotaChangeRabbitMqHandler;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ConfigNotifyService configNotifyService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private QueryCreditV2HandlerService queryCreditV2HandlerService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e -> {
                    ChannelConfig channelConfig = JSON.parseObject("{\"accessConfig\":{\"accessFactor\":\"MD5_MOBILE_CERTIFICATE_NO\",\"accessStrategy\":false,\"accessTimeOut\":5000,\"accessTypeList\":[\"AUDIT_CORE\"],\"accessWhiteList\":{},\"checkAccessReject\":false,\"checkAccessRejectDays\":30},\"cardConfig\":{\"cardFunction\":\"HELLO\",\"cardNoNeedBindAsset\":false,\"lendBindCardImmediately\":false,\"repayBindCardImmediately\":false,\"signAndLendSubmit\":false,\"signAndRepaySubmit\":false,\"signedAndSendCode\":true},\"channel\":\"HELLO\",\"channelBaseConfig\":{\"appBindCardShow\":true,\"appContractShow\":true,\"appOrderInfoShow\":true,\"businessType\":\"API_ASSET\",\"channelName\":\"哈啰\",\"egressAlias\":\"egress_api_hello\",\"productId\":\"HB\",\"publicKey\":\"1\"},\"contractConfig\":{\"bindCard\":\"BINDCARD_STEP\",\"contractMap\":{\"BIND_CARD\":\"BINDCARD_STEP\",\"CREDIT_APPLY\":\"APPLY_STEP\",\"FILTER_CREDIT_APPLY_CODE\":\"\",\"LEND\":\"LOAN_STEP\",\"FILTER_LEND_CODE\":\"\",\"FILTER_BIND_CARD_CODE\":\"\"},\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"creditApply\":\"APPLY_STEP\",\"filterBindCardCode\":\"\",\"filterCreditApplyCode\":\"\",\"filterLendCode\":\"\",\"forcePopupContractList\":[],\"lend\":\"LOAN_STEP\",\"sceneCodes\":[\"LOAN_STEP\",\"APPLY_STEP\",\"BINDCARD_STEP\"],\"signUrlPrefix\":\"https://c.sit.lattebank.com\"},\"creditConfig\":{\"apiAssetLightWhiteList\":[],\"applyChannel\":\"HELLO\",\"availableQuotaChangeNotify\":\"/v1/credit/amountModifyResult\",\"creditAccessFeatures\":[],\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"creditResultNotify\":\"/v1/credit/creditResultPush\",\"creditStrategy\":false,\"creditTemplate\":\"HELLO_APPLY\",\"newContract\":true,\"supplier\":\"TC\"},\"lendConfig\":{\"againRoute\":false,\"lendAgainSubmit\":false,\"lendAuditResultNotify\":\"/v1/loan/loanResultPush\",\"lendProduct\":\"API_ASSET_SELF\",\"lendResultNotify\":\"/v1/loan/loanResultPush\",\"lendSource\":\"API_HELLO\",\"stageList\":[12]},\"repayConfig\":{\"canPrepay\":0,\"earlyRepay\":false,\"exceedRepay\":true,\"expireRepay\":true,\"repayResultNotify\":\"/v1/repay/repayOffline\"}}",ChannelConfig.class);
                    return channelConfig;
                });

        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApply userApply = JSON.parseObject("{\"assetAccountExpireDate\":1731600000000,\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":11000000,\"channel\":\"HELLO\",\"createdAt\":1729070281000,\"creditLimit\":11000000,\"cuid\":\"-VCHNTntdXmpQEXk82Sleq3D_l7Quz_7\",\"firstBusType\":\"API_ASSET\",\"id\":41494,\"lawid\":\"87fe1bd1-3641-413b-ad6b-a89cbf3a7b68\",\"lightLimit\":0,\"outerRiskCode\":\"shuhe_api\",\"serial\":\"7276502097993859081\",\"status\":\"ACCEPTED\",\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"updatedAt\":1729158402000}",UserApply.class);
                    return userApply;
                });

        Mockito.when(queryCreditV2HandlerService.handle(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    QueryCreditResponse queryCreditResponse = JSON.parseObject("{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"7276502097993859081\",\"applyTime\":1729070281000,\"approvalTime\":1729158402000,\"creditAccountStatus\":\"ACCEPTED\",\"expiryTime\":1731600000000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0171,\"stage\":12}],\"identificationNo\":\"310103199410243063\",\"lawId\":\"87fe1bd1-3641-413b-ad6b-a89cbf3a7b68\",\"limit\":11000000,\"loanDayRate\":[5.0E-4],\"loanRate\":[0.3599],\"loanTerm\":[12],\"loanUnit\":2,\"maxAmount\":10770884,\"maxLoanRate\":0.3599,\"minAmount\":50000,\"minLoanRate\":0.3599,\"rangeAmount\":100,\"result\":\"S\",\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"userApplyPrimaryId\":41494,\"userId\":\"-VCHNTntdXmpQEXk82Sleq3D_l7Quz_7\"}",QueryCreditResponse.class);
                    return queryCreditResponse;
                });
    }

    @Test
    public void handle() {
        String request = "{\"uid\":\"04f5afbb-0513-4e9c-897c-e1d87223390c\",\"adjustLimitList\":{\"changeType\":\"CHANGE_LIMIT_UP\",\"adjustCode\":\"10/16/2024 00:00:00\",\"limit\":2000000,\"adjustReason\":\"JDJQ_exp_adj\",\"expireDate\":32503564800000,\"businessType\":\"API_ASSET_JDJQ\"},\"channel\":\"JDJQ\",\"mq_request_id\":\"8e32c97b-dbd5-4147-8f09-c817c6dd3443\"}";
        AvailableQuotaChangeRabbitMqRequest availableQuotaChangeRabbitMqRequest = JSON.parseObject(request,AvailableQuotaChangeRabbitMqRequest.class);
        helloQuotaChangeRabbitMqHandler.handle(availableQuotaChangeRabbitMqRequest);
    }
}