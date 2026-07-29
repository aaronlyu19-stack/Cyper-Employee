package cn.caijiajia.channelcore.test.service.access;

import cn.caijiajia.channelcore.service.common.access.impl.CloseAccessServiceImpl;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class CloseAccessServiceTest extends PowerMockBaseTest {
@InjectMocks
private CloseAccessServiceImpl closeAccessServiceImpl;

    @Test
    public void access() throws Exception {
    closeAccessServiceImpl.access("","","");
    }
    @Test
    public void accessType() throws Exception {
    closeAccessServiceImpl.accessType();
    }
}

