package cn.caijiajia.lendengine.rpcservice.vipship;

import cn.caijiajia.lendengine.rpcservice.vipship.po.EquityCreateInput;
import cn.caijiajia.lendengine.rpcservice.vipship.po.EquityCreateResult;
import cn.caijiajia.vipship.common.req.VipTyingOpenReq;
import cn.caijiajia.vipship.common.resp.VIPResultDescResp;
import cn.caijiajia.vipship.feignclient.VipEquityCardOrderFeignClient;
import cn.caijiajia.vipship.feignclient.VipTyingFeignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquitySystemRpcServiceTest {

    @Mock
    private VipTyingFeignClient vipTyingFeignClient;

    @Mock
    private VipEquityCardOrderFeignClient vipEquityCardOrderFeignClient;

    @InjectMocks
    private EquitySystemRpcService equitySystemRpcService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateEquityOrder_Success() {
        // Arrange
        EquityCreateInput input = new EquityCreateInput();
        input.setBizSerial("BIZ123");
        input.setUid("UID123");
        input.setOrderNo("ORDER123");
        input.setEquityProductCd("PRODUCT_CD");
        input.setEquityToken("TOKEN");
        input.setBank("BANK");

        VIPResultDescResp mockResponse = new VIPResultDescResp();
        mockResponse.setOrderNo("ORDER456");
        mockResponse.setTitle("TITLE");
        mockResponse.setOrderAmount(100);
        mockResponse.setDesc("DESC");
        mockResponse.setProductCode("PROD123");
        mockResponse.setProductClass("CLASS123");

        when(vipTyingFeignClient.vipTyingOpen(any(VipTyingOpenReq.class))).thenReturn(mockResponse);

        // Act
        EquityCreateResult result = equitySystemRpcService.createEquityOrder(input);

        // Assert
        assertNotNull(result);
        assertEquals("ORDER456", result.getEquityOrderNo());
        assertEquals("TITLE", result.getEquityTitle());
        assertEquals(100, result.getEquityAmount());
        assertEquals("DESC", result.getEquityDesc());
        assertEquals("PROD123", result.getEquityProductCode());
        assertEquals("CLASS123", result.getEquityProductClass());
    }

    @Test
    void testCreateEquityOrder_Failure_NullResponse() {
        // Arrange
        EquityCreateInput input = new EquityCreateInput();
        input.setBizSerial("BIZ123");
        input.setUid("UID123");

        when(vipTyingFeignClient.vipTyingOpen(any(VipTyingOpenReq.class))).thenReturn(null);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> equitySystemRpcService.createEquityOrder(input));

        assertTrue(exception.getMessage().contains("权益生成失败"));
    }

    @Test
    void testCancelEquityOrder() {
        // Arrange
        String uid = "UID123";
        String bizSerial = "BIZ123";

        // Act
        equitySystemRpcService.cancelEquityOrder(uid, bizSerial);

        // Assert
        verify(vipEquityCardOrderFeignClient, times(1)).cancelOrder(any());
    }

    @Test
    void testBuildVipTyingOpenReq() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        // Arrange
        EquityCreateInput input = new EquityCreateInput();
        input.setBizSerial("BIZ123");
        input.setUid("UID123");
        input.setOrderNo("ORDER123");
        input.setEquityProductCd("PRODUCT_CD");
        input.setEquityToken("TOKEN");
        input.setBank("BANK");

        Method buildVipTyingOpenReq = EquitySystemRpcService.class.getDeclaredMethod("buildVipTyingOpenReq", EquityCreateInput.class);
        buildVipTyingOpenReq.setAccessible(true);
        // Act
        VipTyingOpenReq result = (VipTyingOpenReq) buildVipTyingOpenReq.invoke(equitySystemRpcService, input);

        // Assert
        assertNotNull(result);
        assertEquals("APP_NEW", result.getChannel());
        assertEquals("LOAN", result.getScene());
        assertEquals("BIZ123", result.getRequestId());
        assertEquals("UID123", result.getUid());
        assertEquals("ORDER123", result.getLoanOrderNo());
        assertEquals("PRODUCT_CD", result.getVipProduct());
        assertEquals("TOKEN", result.getToken());
        assertEquals("BANK", result.getAssetBank());
    }

}
