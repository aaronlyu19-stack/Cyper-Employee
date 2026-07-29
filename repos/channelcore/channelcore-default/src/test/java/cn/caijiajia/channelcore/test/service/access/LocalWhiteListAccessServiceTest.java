package cn.caijiajia.channelcore.test.service.access;

import cn.caijiajia.channelcore.service.common.access.impl.LocalWhiteListAccessServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class LocalWhiteListAccessServiceTest extends PowerMockBaseTest {
@InjectMocks
private LocalWhiteListAccessServiceImpl localWhiteListAccessServiceImpl;

    @Mock
    private ConfigsUtil configsUtil;
    @Test
    public void access() throws Exception {
    localWhiteListAccessServiceImpl.access("","","");
    }
    @Test
    public void accessType() throws Exception {
    localWhiteListAccessServiceImpl.accessType();
    }
}

