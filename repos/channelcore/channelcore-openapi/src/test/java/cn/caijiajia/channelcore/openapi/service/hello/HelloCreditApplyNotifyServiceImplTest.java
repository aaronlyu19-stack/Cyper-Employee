package cn.caijiajia.channelcore.openapi.service.hello;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.defaults.handle.credit.QueryCreditV2HandlerService;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/10/17 14:12
 */
public class HelloCreditApplyNotifyServiceImplTest {

    @InjectMocks
    private HelloCreditApplyNotifyServiceImpl helloCreditApplyNotifyService;
    @Mock
    private QueryCreditV2HandlerService queryCreditV2HandlerService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ConfigNotifyService configNotifyService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);
        CreditConfig creditConfig = new CreditConfig();
        channelConfig.setCreditConfig(creditConfig);
        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);
    }

    @Test
    public void testNotify() {
        UserApiAccountOutBo userApiAccount = new UserApiAccountOutBo();
        UserApply userApply = new UserApply();
        UserApplyLog userApplylog = new UserApplyLog();
        helloCreditApplyNotifyService.notify(RespChannelCoreCode.STATUS_S.getCode(), userApiAccount, userApply, userApplylog);
    }
}