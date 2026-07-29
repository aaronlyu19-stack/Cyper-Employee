package cn.caijiajia.hbloandeal.service.function;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.ExceptionCommonService;
import cn.caijiajia.hbloandeal.service.MagicService;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MagicQueryFunctionsTest {

    @Mock
    private MagicQueryApiService mockMagicQueryApiService;
    @Mock
    private ExceptionCommonService mockExceptionCommonService;
    @Mock
    private MagicService mockMagicService;
    @Mock
    private Configs mockConfigs;

    @InjectMocks
    private MagicQueryFunctions magicQueryFunctionsUnderTest;

    @Test
    void testUserDataByMagic() {
        // Setup
        when(mockConfigs.getMagicQueryGrayConfig()).thenReturn(0);
        when(mockMagicService.getMagicDataV2("uid", Arrays.asList("value"))).thenReturn(new HashMap<>());

        // Configure MagicQueryApiService.getValuesV2(...).
        final CommonResponseV2 commonResponseV2 = new CommonResponseV2(0, "message", new HashMap<>());
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>()))
                .thenReturn(commonResponseV2);

        // Run the test
        final Boolean result = magicQueryFunctionsUnderTest.userDataByMagic("uid", "key");

        // Verify the results
        assertThat(result).isFalse();
        verify(mockExceptionCommonService).dealMagicResp(new CommonResponseV2(0, "message", new HashMap<>()));
    }

    @Test
    void testUserDataByMagic_MagicQueryApiServiceReturnsNull() {
        // Setup
        when(mockConfigs.getMagicQueryGrayConfig()).thenReturn(0);
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(null);

        // Run the test
        final Boolean result = magicQueryFunctionsUnderTest.userDataByMagic("uid", "key");

        // Verify the results
        assertThat(result).isFalse();
    }

    @Test
    void testUserDataByMagicV2() {
        // Setup
        when(mockMagicService.getMagicDataV2("uid", Arrays.asList("value"))).thenReturn(new HashMap<>());

        // Run the test
        final Boolean result = magicQueryFunctionsUnderTest.userDataByMagicV2("uid", "key");

        // Verify the results
        assertThat(result).isFalse();
    }
}
