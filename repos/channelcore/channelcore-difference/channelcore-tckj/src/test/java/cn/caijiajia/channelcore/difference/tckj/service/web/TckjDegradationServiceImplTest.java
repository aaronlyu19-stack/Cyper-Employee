package cn.caijiajia.channelcore.difference.tckj.service.web;

import cn.caijiajia.channelcore.service.bo.degradation.ApiDegradationRequest;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 19:38
 */
public class TckjDegradationServiceImplTest {

    @Mock
    private ConfigsUtil configsUtil;

    @InjectMocks
    private TckjDegradationServiceImpl tckjDegradationService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void checkDegradation() {
        // Arrange
        ApiDegradationRequest request = new ApiDegradationRequest();
        request.setRequestUri("/routeName/routeKey");

        Mockito.when(configsUtil.isDegradation(Mockito.anyString(), Mockito.anyString())).thenReturn(false);

        // Act
        tckjDegradationService.checkDegradation(request);
    }
}