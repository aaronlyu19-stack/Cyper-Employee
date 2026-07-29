package cn.caijiajia.channelcore.test.controller;

import cn.caijiajia.channelcore.difference.defaults.controller.UserInfoContoller;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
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
public class UserInfoContollerTest extends PowerMockBaseTest {
@InjectMocks
private UserInfoContoller userInfoContoller;

    @Mock
    private IUserService iUserService;
    @Mock
    private ICardBasicService iCardBasicService;
    @Test
    public void getApiWebUserInfoRespByThirdOrderNo() throws Exception {
    userInfoContoller.getApiWebUserInfoRespByThirdOrderNo("","");
    }
}

