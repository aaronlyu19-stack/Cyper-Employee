package cn.caijiajia.channelcore.difference.yqg.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgQueryLimitResponse;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.difference.yqg.service.credit.YqgCreditService;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.YqgQuotaChangeNotifySwitchConfig;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.Configs;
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
 * @date 2024/8/5 16:40
 */
public class YqgQuotaChangeRabbitMqHandlerTest {

    @InjectMocks
    private YqgQuotaChangeRabbitMqHandler yqgQuotaChangeRabbitMqHandler;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private YqgNotifyService yqgNotifyService;

    @Mock
    private Configs configs;

    @Mock
    private ICreditQueryService creditQueryService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private YqgCreditService yqgCreditService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ChannelConfig channelConfig = new ChannelConfig();

                    ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
                    channelConfig.setChannelBaseConfig(channelBaseConfig);

                    CreditConfig creditConfig = new CreditConfig();
                    channelConfig.setCreditConfig(creditConfig);

                    return channelConfig;
                });

        Mockito.when(configs.getYqgQuotaChangeNotifySwitchConfig())
                .thenAnswer(invocationOnMock -> {
                    YqgQuotaChangeNotifySwitchConfig yqgQuotaChangeNotifySwitchConfig = new YqgQuotaChangeNotifySwitchConfig();
                    yqgQuotaChangeNotifySwitchConfig.setOpenSwitch(true);
                    return yqgQuotaChangeNotifySwitchConfig;
                }).thenAnswer(invocationOnMock -> {
                    YqgQuotaChangeNotifySwitchConfig yqgQuotaChangeNotifySwitchConfig = new YqgQuotaChangeNotifySwitchConfig();
                    yqgQuotaChangeNotifySwitchConfig.setOpenSwitch(false);
                    return yqgQuotaChangeNotifySwitchConfig;
                });

        Mockito.when(creditQueryService.creditQuery(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"1022704862536\",\"applyTime\":1718960881000,\"approvalTime\":1722914708000,\"expiryTime\":1724169600000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0171,\"stage\":12}],\"identificationNo\":\"140925200307245015\",\"lawId\":\"bf3204ac-2c15-4f06-bbe4-7935cc9b425c\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,5.0E-4],\"loanRate\":[0.2399,0.2399,0.3599],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"uid\":\"e8333dc3-cf22-43be-a5fc-4899765b15b5\",\"userApplyPrimaryId\":41090,\"userId\":\"17449847\"}";

                   return JSON.parseObject(str,QueryCreditResponse.class);
                });

        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"assetAccountExpireDate\":1724169600000,\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"YQG\",\"createdAt\":1718960881000,\"creditLimit\":10000000,\"cuid\":\"17449847\",\"firstBusType\":\"API_ASSET\",\"id\":41090,\"lawid\":\"bf3204ac-2c15-4f06-bbe4-7935cc9b425c\",\"lightLimit\":0,\"outerRiskCode\":\"shuhe_api\",\"serial\":\"1022704862536\",\"status\":\"ACCEPTED\",\"uid\":\"e8333dc3-cf22-43be-a5fc-4899765b15b5\",\"updatedAt\":1722914708000}";

                    return JSON.parseObject(str,UserApply.class);
                });

        Mockito.when(yqgCreditService.queryLimit(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"credit_no\":\"1022704862536\",\"status\":1,\"terms\":[{\"loan_term_option\":[12,6,3],\"max_loan_amount\":\"50000.00\",\"min_loan_amount\":\"500.00\",\"range_amount\":500}]}";
                    return JSON.parseObject(str,YqgQueryLimitResponse.class);
                });
    }

    @Test
    public void sendMessageSwitch() {

        AvailableQuotaChangeRabbitMqRequest request = JSON.parseObject("{\"uid\":\"e8333dc3-cf22-43be-a5fc-4899765b15b5\",\"adjustLimitList\":{\"changeType\":\"CHANGE_LIMIT_UP\",\"adjustCode\":\"08/06/2024 00:00:00\",\"limit\":10000000,\"adjustReason\":\"API_ASSET_YQG_exp_adj\",\"expireDate\":32503564800000,\"businessType\":\"API_ASSET_YQG\"},\"channel\":\"YQG\",\"mq_request_id\":\"0c0987e7-9083-4116-bd4a-7793bcdfa632\"}",AvailableQuotaChangeRabbitMqRequest.class);

        yqgQuotaChangeRabbitMqHandler.handle(request);

        yqgQuotaChangeRabbitMqHandler.handle(request);

    }
}