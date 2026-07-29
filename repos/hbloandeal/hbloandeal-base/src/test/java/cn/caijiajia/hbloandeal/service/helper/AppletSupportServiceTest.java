package cn.caijiajia.hbloandeal.service.helper;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/6/1 11:13 PM
 */
public class AppletSupportServiceTest extends BaseMockTest {
    @InjectMocks
    private AppletSupportService appletSupportService;

    @Test
    public void appletSupportService() {
        ParameterThreadLocal.setRequestChannel("weapp");
        boolean hitGray = appletSupportService.isHitGray();
        Assert.assertEquals(hitGray, false);
    }

    @Test
    public void appletSupportServiceV2() {
        ParameterThreadLocal.setRequestChannel(HbloandealCommonConstant.CHANNEL_NAME_APP);
        boolean hitGray = appletSupportService.isHitGray();
        Assert.assertFalse(hitGray);
    }
}
