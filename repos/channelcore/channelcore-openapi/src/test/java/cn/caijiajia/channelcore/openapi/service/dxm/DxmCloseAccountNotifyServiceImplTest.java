package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.mqdto.ClosedAccountInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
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
 * @date 2024/9/20 17:21
 */
public class DxmCloseAccountNotifyServiceImplTest {

    @InjectMocks
    private DxmCloseAccountNotifyServiceImpl closeAccountNotifyService;

    @Mock
    private DxmCallBackService dxmCallBackService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private ICreditQueryService creditQueryService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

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

        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"0f814130c62b0f8e2e1dd26a8f060233\",\"approvalTime\":1693216895000,\"expiryTime\":1693670400000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0112,\"stage\":12}],\"lawId\":\"9ea20c8e-b790-43c2-9ec1-e5431153c289\",\"limit\":10000000,\"loanDayRate\":[3.0E-4],\"loanRate\":[0.2399],\"loanTerm\":[12],\"loanUnit\":2,\"maxAmount\":9900000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":40295,\"userId\":\"123456654214\"}";
                    return JSON.parseObject(str, QueryCreditResponse.class);
                });
    }

    @Test
    public void testNotify() {
        closeAccountNotifyService.notify(new ClosedAccountInfo(),new UserApply());
    }
}