package cn.caijiajia.channelcore.difference.defaults.handle.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.UserInfoChangeRequest;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/8/20 10:19
 */
public class UserInfoChangeHandlerServiceTest {

    @InjectMocks
    private UserInfoChangeHandlerService userInfoChangeHandlerService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private ApplyCenterDelegator applyCenterDelegator;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApply userApply = new UserApply();

                    return userApply;
                });
    }

    @Test
    public void handle() {
        UserInfoChangeRequest userInfoChangeRequest = new UserInfoChangeRequest();
        userInfoChangeRequest.setApplyNo("1111");
        userInfoChangeRequest.setUserId("123");
        userInfoChangeHandlerService.handle(userInfoChangeRequest);
    }
}