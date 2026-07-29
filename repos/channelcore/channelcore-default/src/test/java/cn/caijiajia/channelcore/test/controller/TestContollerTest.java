package cn.caijiajia.channelcore.test.controller;

import cn.caijiajia.channelcore.difference.defaults.controller.TestContoller;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.user.IUserService;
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
* @since 2020-11-12 11:00:08
*/
@Ignore
public class TestContollerTest extends PowerMockBaseTest {
@InjectMocks
private TestContoller testContoller;

    @Mock
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Mock
    private IUserService iUserService;
    @Test
    public void registerTest() throws Exception {
        testContoller.registerTest("","","","");
    }
    @Test
    public void getApiWebUserInfoRespByThirdOrderNo() throws Exception {
        testContoller.getApiWebUserInfoRespByThirdOrderNo("");
    }
}

