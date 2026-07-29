package cn.caijiajia.repayfront.client;

import cn.caijiajia.assemble.element.domainobj.channelcore.ChannelPartnerElementObject;
import cn.caijiajia.assemble.element.domainobj.channelcore.RepayConfigElementObject;
import cn.caijiajia.channelcoreconfig.common.resp.ChannelConfigQueryListResp;
import cn.caijiajia.channelcoreconfig.common.resp.ChannelPartnerQueryResp;
import cn.caijiajia.channelcoreconfig.feignclient.ChannelCoreConfigFeignClient;
import cn.caijiajia.repayfront.configuration.Configs;
import com.google.common.collect.Lists;
import org.assertj.core.util.Maps;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/22 13:46
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class ChannelCoreConfigClientTest {

    @InjectMocks
    private ChannelCoreConfigClient channelCoreConfigClient;
    @Mock
    private ChannelCoreConfigFeignClient channelCoreConfigFeignClient;
    @Mock
    private Configs configs;

    @Test
    public void jTest() {
        Mockito.when(configs.getChannelcoreApiConfigMap()).thenReturn(null);
        channelCoreConfigClient.queryChannelRepayConfig("");
        Mockito.when(configs.getChannelcoreApiConfigMap()).thenReturn(Maps.newHashMap("channel","channel"));
        channelCoreConfigClient.queryChannelRepayConfig("str");

        Mockito.when(channelCoreConfigFeignClient.queryChannelConfigList(Mockito.any())).thenReturn(ChannelConfigQueryListResp.builder().repayConfig(new RepayConfigElementObject()).build());
        channelCoreConfigClient.queryChannelRepayConfig("channel");
        Mockito.when(channelCoreConfigFeignClient.queryChannelConfigList(Mockito.any())).thenReturn(ChannelConfigQueryListResp.builder().build());
        channelCoreConfigClient.queryChannelRepayConfig("channel");

        Mockito.when(channelCoreConfigFeignClient.queryChannelConfigList(Mockito.any())).thenReturn(null);
        channelCoreConfigClient.queryChannelRepayConfig("channel");

        Mockito.when(channelCoreConfigFeignClient.queryChannelPartner(Mockito.any())).thenReturn(null);
        channelCoreConfigClient.queryAPIChannelList();

        ChannelPartnerQueryResp channelPartnerQueryResp = new ChannelPartnerQueryResp();
        channelPartnerQueryResp.setTotalPages(0);

        Mockito.when(channelCoreConfigFeignClient.queryChannelPartner(Mockito.any())).thenReturn(channelPartnerQueryResp);
        channelCoreConfigClient.queryAPIChannelList();

        channelPartnerQueryResp.setTotalPages(0);
        ChannelPartnerElementObject channelPartnerElementObject = new ChannelPartnerElementObject();
        channelPartnerElementObject.setChannelCode("TCJR");
        channelPartnerElementObject.setChannelName("甜橙金额");
        channelPartnerQueryResp.setChannelPartnerList(Lists.newArrayList(channelPartnerElementObject));

        Mockito.when(channelCoreConfigFeignClient.queryChannelPartner(Mockito.any())).thenReturn(channelPartnerQueryResp);
        channelCoreConfigClient.queryAPIChannelList();
    }
}
