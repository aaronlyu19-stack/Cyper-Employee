package cn.caijiajia.channelcore.difference.skzx.service.web;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxResponseWrapper;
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
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxPublicParamCheckServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private  SkzxPublicParamCheckServiceImpl service;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private SkzxResponseService skzxResponseService;

    @Test
    public void test() throws Exception {
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.getChannelBaseConfig().setAppId("abc");
        when(configsUtil,"fetchChannelConfig",any()).thenReturn(channelConfig);
        when(skzxResponseService,"buildResponse",any(),any()).thenReturn(new SkzxResponseWrapper());
        service.serviceId();
        service.channel();
        service.checkPublicParam("{\n" +
                "    \"method\": \"checkUser\",\n" +
                "    \"data\": \"PQgkN362IsLm0XbNzdUwXoq6yYIRtkbAccXiAUsQMNghQ4MbDu0Aek7nop1T/WGBzJ2WVjv9DmVFzcoi0VCk2A14cziY6zJA7BbHHFC6lDI6ka94NRoRX7puWIwLBPqUYDkndYkl15o3KA9rnW4Kp7icb/JNAsubYu1ANHGzucRY093RVvdxfI7LyV31ZF+MDfYl7ZQnP3EW79IE+k48ye3WYjbmcP2J5c8mTjHNLHfWq4Eo+6RHBmWua7K6JAqwtjhBiK3+UqjbKazY8f/nKy2x2Toyho9LCftj+awtv19Jk8p8g7l8Pw==\",\n" +
                "    \"cmp\": \"N\",\n" +
                "    \"sign\": \"cbJrSlvwavN2H/8bco+D3NkArSuyKuBWy0cVBqY2qQo914m07BSjJgozxNOtpG6W9BQmPGJvtpn4zF0DRGUdADTBndDQMO4fSuwbGJwOrzttqqk2mi8Cg/SkktNIMe6U1hmopL7ChTa7wmP6Ze0gZKyCDMzCwXfhbV+KIxdGsxpzmMgPuV6jhWHS/xWCKkJIfxp+xCyH1vFcWMkEwWEhfNKzWZLCmA/wiFb6TJBTeJwWxiZDVETxywk53FeNtuzyBxxfXK5sV8mRf9efc+B0iXb9tC9gPQQGrTtb2u242aCmaolzGYdg0gz5N0DziIaMsBbYrRYH81vLECoxbNkvtw==\",\n" +
                "    \"encKey\": \"K5SdlAY0p0Jh0sv2UTk+HqkbenGd+ZeG1c5frE6RLInuRvJIdDZJvF5jeedgkMrxtZ3Ht8Dt7+iJOGZHNhbOGimvrfkQv3Wak49tXnzUuA+uiPiBvl+nldvP85aAcVJpdvKCCmucRvdUPTDSiUr9kSmympp0vUYxIqX/vcykax0=\",\n" +
                "    \"encType\": \"DES\",\n" +
                "    \"ct\": \"1671705088000\",\n" +
                "    \"partner\": \"HuanBei\",\n" +
                "    \"encFlag\": \"Y\"\n" +
                "}");
    }
}