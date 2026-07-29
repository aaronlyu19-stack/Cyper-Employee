package cn.caijiajia.channelcore.difference.tckj.service.web;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjRequestWrapper;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 19:38
 */
public class TckjPublicParamCheckServiceImplTest {

    @Mock
    private ConfigsUtil configsUtil;

    @InjectMocks
    private TckjPublicParamCheckServiceImpl tckjPublicParamCheckServiceImpl;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void checkPublicParam() {
        // Arrange

        ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
        channelBaseConfig.setAppId("testAppId");
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannelBaseConfig(channelBaseConfig);
        Mockito.when(configsUtil.fetchChannelConfigV1(SystemChannel.TCKJ.getChannel())).thenReturn(channelConfig);

        TckjRequestWrapper requestWrapper = new TckjRequestWrapper();
        requestWrapper.setAppId("testAppId");
        requestWrapper.set_t(new Date().getTime());
        requestWrapper.setUid("1111");
        // Act
        tckjPublicParamCheckServiceImpl.checkPublicParam(JSON.toJSONString(requestWrapper));
    }
}