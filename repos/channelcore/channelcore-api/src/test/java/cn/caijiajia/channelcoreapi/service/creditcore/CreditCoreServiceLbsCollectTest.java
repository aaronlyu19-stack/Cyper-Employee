package cn.caijiajia.channelcoreapi.service.creditcore;

import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.LbsInfo;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.creditcore.ICreditCoreDelegator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CreditCoreService#lbsCollect 方法单元测试
 *
 * @author liuchenglong
 * @date 2025/11/04
 */
@RunWith(MockitoJUnitRunner.class)
public class CreditCoreServiceLbsCollectTest {

    @InjectMocks
    private CreditCoreService creditCoreService;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private ICreditCoreDelegator creditCoreDelegator;

    private CreditApplyBO creditApplyBO;
    private LbsInfo lbsInfo;

    @Before
    public void setUp() {
        creditApplyBO = new CreditApplyBO();
        creditApplyBO.setUid("test_uid_001");
        creditApplyBO.setChannel("test_channel");
        creditApplyBO.setApplySerial("test_apply_serial_001");

        lbsInfo = new LbsInfo();
        creditApplyBO.setLbsInfo(lbsInfo);

        when(delegatorFactory.getDelegator(ICreditCoreDelegator.class)).thenReturn(creditCoreDelegator);
    }

    /**
     * 测试场景1：lbsInfo 为 null
     * 预期：直接返回 null
     */
    @Test
    public void testLbsCollect_WhenLbsInfoIsNull_ShouldReturnNull() {
        // Given
        creditApplyBO.setLbsInfo(null);

        // When
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Then
        assertNull(result);
        verify(delegatorFactory, never()).getDelegator(any());
    }

    /**
     * 测试场景2：经纬度信息完整（都不为空）
     * 预期：不需要进行地址采集，返回 null
     */
    @Test
    public void testLbsCollect_WhenMeridianAndParallelAreComplete_ShouldReturnNull() {
        // Given
        lbsInfo.setMeridian("116.404");
        lbsInfo.setParallel("39.915");

        // When
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Then
        assertNull(result);
        verify(delegatorFactory, never()).getDelegator(any());
    }

    /**
     * 测试场景3：经度为空，需要地址采集，但地址信息全为空
     * 预期：返回 null，不调用采集接口
     */
    @Test
    public void testLbsCollect_WhenAddressInfoIsAllEmpty_ShouldReturnNull() {
        // Given
        lbsInfo.setMeridian(null);
        lbsInfo.setParallel("39.915");
        lbsInfo.setProvince(null);
        lbsInfo.setCity(null);
        lbsInfo.setCountryTown(null);
        lbsInfo.setDetailAddress(null);


        // When
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Then
        assertNull(result);
        verify(delegatorFactory, never()).getDelegator(any());
    }

    /**
     * 测试场景4：正常场景 - 有完整的地址信息
     * 预期：调用采集接口并返回结果
     */
    @Test
    public void testLbsCollect_WhenAddressInfoIsComplete_ShouldCallDelegatorAndReturnResult() {
        // Given
        lbsInfo.setMeridian(null);
        lbsInfo.setParallel("39.915");
        lbsInfo.setProvince("北京市");
        lbsInfo.setCity("北京市");
        lbsInfo.setCountryTown("朝阳区");
        lbsInfo.setDetailAddress("望京SOHO");


        LbsCreditBO expectedResult = new LbsCreditBO();
        expectedResult.setProvince("北京市");
        when(creditCoreDelegator.lbsCollect(
                eq("test_channel"),
                eq("test_uid_001"),
                any(LbsCreditBO.class)
        )).thenReturn(expectedResult);

        // When
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Then
        assertNotNull(result);
        assertEquals("北京市", result.getProvince());
        verify(creditCoreDelegator).lbsCollect(
                eq("test_channel"),
                eq("test_uid_001"),
                any(LbsCreditBO.class)
        );
    }

    /**
     * 测试场景5：市辖区场景 - 市和区相同（如"北京市-北京市"）
     * 预期：归一化后，市和区字段被置为 null
     */
    @Test
    public void testLbsCollect_WhenCityAndCountryTownAreSame_ShouldNormalize() {
        // Given
        lbsInfo.setMeridian(null);
        lbsInfo.setParallel(null);
        lbsInfo.setProvince("北京市");
        lbsInfo.setCity("北京市");
        lbsInfo.setCountryTown("北京市"); // 市和区相同
        lbsInfo.setDetailAddress("长安街1号");


        LbsCreditBO expectedResult = new LbsCreditBO();
        when(creditCoreDelegator.lbsCollect(
                anyString(),
                anyString(),
                any(LbsCreditBO.class)
        )).thenAnswer(invocation -> {
            LbsCreditBO passedBO = invocation.getArgument(2);
            // 验证归一化逻辑生效
            assertNull("市字段应该被置为null", passedBO.getCity());
            assertNull("区字段应该被置为null", passedBO.getCountryTown());
            assertEquals("省字段应该保留", "北京市", passedBO.getProvince());
            assertEquals("详细地址应该保留", "长安街1号", passedBO.getAddress());
            return expectedResult;
        });

        // When
        creditCoreService.lbsCollect(creditApplyBO);

        // Then
        verify(creditCoreDelegator).lbsCollect(anyString(), anyString(), any(LbsCreditBO.class));
    }

    /**
     * 测试场景6：只有省和详细地址
     * 预期：正常调用采集接口
     */
    @Test
    public void testLbsCollect_WhenOnlyProvinceAndAddress_ShouldCallDelegator() {
        // Given
        lbsInfo.setMeridian(null);
        lbsInfo.setParallel(null);
        lbsInfo.setProvince("广东省");
        lbsInfo.setCity(null);
        lbsInfo.setCountryTown(null);
        lbsInfo.setDetailAddress("天河区珠江新城");


        LbsCreditBO expectedResult = new LbsCreditBO();
        when(creditCoreDelegator.lbsCollect(anyString(), anyString(), any(LbsCreditBO.class)))
                .thenReturn(expectedResult);

        // When
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Then
        assertNotNull(result);
        verify(creditCoreDelegator).lbsCollect(anyString(), anyString(), any(LbsCreditBO.class));
    }

    /**
     * 测试场景7：纬度为空但经度有值
     * 预期：经纬度不完整，需要进行地址采集
     */
    @Test
    public void testLbsCollect_WhenParallelIsNullButMeridianHasValue_ShouldCollect() {
        // Given
        lbsInfo.setMeridian("116.404");
        lbsInfo.setParallel(null); // 纬度为空
        lbsInfo.setProvince("北京市");
        lbsInfo.setDetailAddress("测试地址");


        LbsCreditBO expectedResult = new LbsCreditBO();
        when(creditCoreDelegator.lbsCollect(anyString(), anyString(), any(LbsCreditBO.class)))
                .thenReturn(expectedResult);

        // When
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Then
        assertNotNull(result);
        verify(creditCoreDelegator).lbsCollect(anyString(), anyString(), any(LbsCreditBO.class));
    }

    /**
     * 测试场景8：市和区不相同
     * 预期：不进行归一化，保留原值
     */
    @Test
    public void testLbsCollect_WhenCityAndCountryTownAreDifferent_ShouldNotNormalize() {
        // Given
        lbsInfo.setMeridian(null);
        lbsInfo.setParallel(null);
        lbsInfo.setProvince("广东省");
        lbsInfo.setCity("广州市");
        lbsInfo.setCountryTown("天河区"); // 市和区不同
        lbsInfo.setDetailAddress("珠江新城");


        when(creditCoreDelegator.lbsCollect(anyString(), anyString(), any(LbsCreditBO.class)))
                .thenAnswer(invocation -> {
                    LbsCreditBO passedBO = invocation.getArgument(2);
                    // 验证不进行归一化
                    assertEquals("市字段应该保留", "广州市", passedBO.getCity());
                    assertEquals("区字段应该保留", "天河区", passedBO.getCountryTown());
                    return new LbsCreditBO();
                });

        // When
        creditCoreService.lbsCollect(creditApplyBO);

        // Then
        verify(creditCoreDelegator).lbsCollect(anyString(), anyString(), any(LbsCreditBO.class));
    }
}