package cn.caijiajia.channelcore.difference.tcfq.service.web;

import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqPublicParamCheckServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqPublicParamCheckServiceImpl service;
    @Mock
    private ConfigsUtil configsUtil;

    @Test
    public void test() throws Exception {
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.getChannelBaseConfig().setAppId("abc");
        when(configsUtil,"fetchChannelConfig",any()).thenReturn(channelConfig);
        service.serviceId();
        service.channel();
        service.checkPublicParam("{\"partner\":\"abc\",\"requestTime\":111232}");
    }
}