package cn.caijiajia.channelcore.service.common.delegator;

import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/8/19 16:17
 */
public class ApplyCenterDelegatorTest {

    @InjectMocks
    private ApplyCenterDelegator applyCenterDelegator;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private PersonasFeignClient personasFeignClient;

    @Mock
    private ApplycenterFeignClient applycenterFeignClient;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void saveUserApplyInfo() {

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return false;
                })
                .thenAnswer(invocationOnMock -> {
                    return true;
                });

        UserApplyInfoSaveReq userApplyInfoSaveReq = new UserApplyInfoSaveReq();
        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq,"test1");

        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq,"test1");

    }
}