package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.magicquery.pojo.ComputeInsideValueBo;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

public class MagicQueryFunctionServiceTest {

    @Mock
    private MagicQueryApiService mockMagicQueryApiService;
    @Mock
    private Configs mockConfigs;

    @InjectMocks
    private MagicQueryFunctionService magicQueryFunctionServiceUnderTest;

    @Test
    public void testUserDataByMagic() {
        // Setup
        ComputeInsideValueBo expectedResult = new ComputeInsideValueBo(0, "value", "message");
        when(mockConfigs.getWhiteListMagicTimeoutConfig()).thenReturn(0);

        // Configure MagicQueryApiService.getValuesV2(...).
        CommonResponseV2 commonResponseV2 = new CommonResponseV2(0, "message", new HashMap<>());
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>(), 0))
                .thenReturn(commonResponseV2);

        // Run the test
        ComputeInsideValueBo result = magicQueryFunctionServiceUnderTest.userDataByMagic(Mockito.any(), Mockito.any());

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void testUserDataByMagic_MagicQueryApiServiceReturnsNull() {
        // Setup
        final ComputeInsideValueBo expectedResult = new ComputeInsideValueBo(0, "value", "message");
        when(mockConfigs.getWhiteListMagicTimeoutConfig()).thenReturn(0);
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>(), 0)).thenReturn(null);

        // Run the test
        final ComputeInsideValueBo result = magicQueryFunctionServiceUnderTest.userDataByMagic("uid", "key");

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void testDealMagicResp() {
        // Setup
        final CommonResponseV2 response = new CommonResponseV2(0, "message", new HashMap<>());

        // Run the test
        magicQueryFunctionServiceUnderTest.dealMagicResp(response);

        // Verify the results
    }

    @Test
    public void testWhiteListCheck() {
        // Setup
        when(mockConfigs.getWhiteListMagicTimeoutConfig()).thenReturn(0);

        // Configure MagicQueryApiService.getValuesV2(...).
        final CommonResponseV2 commonResponseV2 = new CommonResponseV2(0, "message", new HashMap<>());
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>(), 0))
                .thenReturn(commonResponseV2);

        // Run the test
        final boolean result = magicQueryFunctionServiceUnderTest.whiteListCheck("uid");

        // Verify the results
        assertThat(result).isFalse();
    }

    @Test
    public void testWhiteListCheck_MagicQueryApiServiceReturnsNull() {
        // Setup
        when(mockConfigs.getWhiteListMagicTimeoutConfig()).thenReturn(0);
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>(), 0)).thenReturn(null);

        // Run the test
        final boolean result = magicQueryFunctionServiceUnderTest.whiteListCheck("uid");

        // Verify the results
        assertThat(result).isFalse();
    }
}
