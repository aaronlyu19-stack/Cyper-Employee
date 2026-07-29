package cn.caijiajia.channelcore.openapi.mq.dxm;

import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmCallBackService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/3/12 17:35
 */
@Ignore
public class DxmQuotaChangeRabbitMqHandlerTest {

    @InjectMocks
    private DxmQuotaChangeRabbitMqHandler handler;

    @Mock
    private ICreditQueryService creditQueryService;

    @Mock
    private DxmCallBackService dxmCallBackService;

    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.doNothing().when(dxmCallBackService).notifyNoConvert(Mockito.any(),Mockito.anyString(),Mockito.anyString(),Mockito.anyString());

        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"0f814130c62b0f8e2e1dd26a8f060233\",\"approvalTime\":1693216895000,\"expiryTime\":1693670400000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0112,\"stage\":12}],\"lawId\":\"9ea20c8e-b790-43c2-9ec1-e5431153c289\",\"limit\":10000000,\"loanDayRate\":[3.0E-4],\"loanRate\":[0.2399],\"loanTerm\":[12],\"loanUnit\":2,\"maxAmount\":9900000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":40295,\"userId\":\"123456654214\"}";
                    return JSON.parseObject(str, QueryCreditResponse.class);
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
    public void handle() {

        String msg = "{\"uid\":\"5c2fb97b-3f5c-4ff6-887c-82ac30f2cb7f\",\"adjustLimitList\":{\"changeType\":\"CHANGE_LIMIT_UP\",\"adjustCode\":\"03/12/2024 00:00:00\",\"limit\":300000,\"adjustReason\":\"API_ASSET_SKZX_exp_adj\",\"expireDate\":32503564800000,\"businessType\":\"API_ASSET_SKZX\"},\"channel\":\"SKZX\",\"mq_request_id\":\"6a4920dd-2be0-4bc6-a7a1-438b6c1b16cd\"}";
        handler.handle(JSON.parseObject(msg, AvailableQuotaChangeRabbitMqRequest.class));

    }
}