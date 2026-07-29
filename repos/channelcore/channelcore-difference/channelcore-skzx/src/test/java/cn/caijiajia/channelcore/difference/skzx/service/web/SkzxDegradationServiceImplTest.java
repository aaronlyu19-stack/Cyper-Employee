package cn.caijiajia.channelcore.difference.skzx.service.web;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.service.bo.degradation.ApiDegradationRequest;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxDegradationServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxDegradationServiceImpl service;
    @Mock
    private ConfigsUtil configsUtil;

    @Test
    public void test() throws Exception {
        when(configsUtil,"isDegradation",any(),any()).thenReturn(true);
        service.serviceId();
        service.channel();
        service.checkDegradation(new ApiDegradationRequest());
    }
}