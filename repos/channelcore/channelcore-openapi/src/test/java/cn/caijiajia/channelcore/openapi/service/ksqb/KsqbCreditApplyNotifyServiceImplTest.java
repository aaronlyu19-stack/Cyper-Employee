package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/5/16 17:35
 */
public class KsqbCreditApplyNotifyServiceImplTest {

    @InjectMocks
    private KsqbCreditApplyNotifyServiceImpl ksqbCreditApplyNotifyService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ConfigNotifyService configNotifyService;
    @Before
    public void setup() {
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
        UserApiAccountOutBo userApiAccountOutBo = new UserApiAccountOutBo();
        UserApply userApply = new UserApply();
        UserApplyLog userApplyLog = new UserApplyLog();
        ksqbCreditApplyNotifyService.notify(RespChannelCoreCode.STATUS_S.getCode(),userApiAccountOutBo,userApply,userApplyLog);
    }
}