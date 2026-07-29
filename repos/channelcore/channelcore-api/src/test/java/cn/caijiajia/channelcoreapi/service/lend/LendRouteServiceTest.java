package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LeLendRouteResponseEnum;
import cn.caijiajia.channelcoreapi.domain.lend.LendRouteBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendRouteInfoBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * LendRouteService#lendRoute 测试类
 *
 * @author liuchenglong
 * @date 2025-07-24 17:11
 */
@ExtendWith(MockitoExtension.class)
class LendRouteServiceTest {
    @InjectMocks
    private LendRouteService lendRouteService;

    @Mock
    private LendEngineService lendEngineService;

    /**
     * 测试业务类型为 API_ASSET 的情况
     */
    @Test
    void testLendRoute_ApiAsset_Success() {
        // 构造输入参数
        LendRouteBO input = new LendRouteBO();
        input.setBusinessType(ApiBusinessTypeEnum.API_ASSET);
        input.setUid("user123");
        input.setCouponId("coupon456");
        input.setBizSerial("biz789");

        // 构造 mock 返回值
        LendRouteInfoBO mockResult = new LendRouteInfoBO();
        mockResult.setAssetBank("bankA");
        mockResult.setRespCode(LeLendRouteResponseEnum.SUCCESS.getCode());
        when(lendEngineService.lendRoute(input)).thenReturn(mockResult);

        // 调用被测方法
        LendRouteInfoBO result = lendRouteService.lendRoute(input);

        // 验证返回值
        assertNotNull(result);
        assertEquals("user123", result.getUid());
        assertEquals("coupon456", result.getCouponId());
        assertEquals("API_ASSET", result.getLendAccountType());
        assertEquals("biz789", result.getRouteBizSerial());
        assertEquals("bankA", result.getAssetBank());
    }

    /**
     * 测试业务类型为 API_LIGHT 的情况
     */
    @Test
    void testLendRoute_ApiLight_Success() {
        // 构造输入参数
        LendRouteBO input = new LendRouteBO();
        input.setBusinessType(ApiBusinessTypeEnum.API_LIGHT);
        input.setUid("user123");
        input.setCouponId("coupon456");

        // 调用被测方法
        LendRouteInfoBO result = lendRouteService.lendRoute(input);

        // 验证返回值
        assertNotNull(result);
        assertEquals("user123", result.getUid());
        assertEquals("coupon456", result.getCouponId());
        assertEquals("API_LIGHT", result.getLendAccountType());
        // API_LIGHT 不设置该字段
        assertNull(result.getRouteBizSerial());
    }

    /**
     * 测试不支持的业务类型，应抛出异常
     */
    @Test
    void testLendRoute_UnsupportedBusinessType_ThrowsException() {
        // 构造输入参数
        LendRouteBO input = new LendRouteBO();
        input.setBusinessType(null); // 或者使用一个不存在的枚举值

        // 调用并断言抛出异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> lendRouteService.lendRoute(input));

        assertEquals(ResponseEnum.LEND_ROUTE_ERROR.getCode(), exception.getErrorCode());
        assertEquals(ResponseEnum.LEND_ROUTE_ERROR.getMsg(), exception.getErrorMsg());
    }
}
