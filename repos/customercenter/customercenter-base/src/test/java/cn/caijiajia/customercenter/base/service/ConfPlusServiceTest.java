package cn.caijiajia.customercenter.base.service;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.confplus.starter.global.ConfVersionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

/**
 * ConfPlusService 的单元测试
 */
@ExtendWith(MockitoExtension.class)
public class ConfPlusServiceTest {

    @Mock
    private ConfClient confClient;

    @InjectMocks
    private ConfPlusService confPlusService;

    @Test
    public void testSendConfig_Success() {
        // Given
        String keyName = "testKey";
        String value = "testValue";
        ConfVersionType confVersionType = ConfVersionType.STRING;

        // When
        confPlusService.sendConfig(keyName, value, confVersionType);

        // Then
        verify(confClient, times(1)).saveAppConfig(eq("customercenter"), eq(keyName), anyList());
    }

    @Test
    public void testSendConfig_ExceptionHandling() {
        // Given
        String keyName = "testKey";
        String value = "testValue";
        ConfVersionType confVersionType = ConfVersionType.STRING;

        doThrow(new RuntimeException("Mocked exception"))
                .when(confClient)
                .saveAppConfig(anyString(), anyString(), anyList());

        // When
        confPlusService.sendConfig(keyName, value, confVersionType);

        // Then
        verify(confClient, times(1)).saveAppConfig(eq("customercenter"), eq(keyName), anyList());
    }
}