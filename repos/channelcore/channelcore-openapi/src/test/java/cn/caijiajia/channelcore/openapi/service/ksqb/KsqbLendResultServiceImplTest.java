package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryHandlerService;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/5/16 17:58
 */
public class KsqbLendResultServiceImplTest {

    @InjectMocks
    private KsqbLendResultServiceImpl ksqbLendResultService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private LendQueryHandlerService lendQueryHandlerService;
    @Mock
    private ConfigNotifyService configNotifyService;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(lendBasicService.dealLendResult(Mockito.any()))
                .thenAnswer(e->{
                    LendOrder lendOrder = new LendOrder();
                    lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
                    return lendOrder;
                });

        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    LendOrder lendOrder = new LendOrder();
                    lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
                    return lendOrder;
                });

        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);
        CreditConfig creditConfig = new CreditConfig();
        channelConfig.setCreditConfig(creditConfig);
        LendConfig lendConfig = new LendConfig();
        channelConfig.setLendConfig(lendConfig);
        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);
    }

    @Test
    public void dealLendResult() {
        LendResultRabbitMqRequest lendResultRabbitMqRequest = new LendResultRabbitMqRequest();
        ksqbLendResultService.dealLendResult(lendResultRabbitMqRequest);
    }

    @Test
    public void testNotify() {
    }

    @Test
    public void lendAuditResultNotify() {
        ksqbLendResultService.lendAuditResultNotify("","");
    }

    @Test
    public void getAndDealLendResult() {
    }
}