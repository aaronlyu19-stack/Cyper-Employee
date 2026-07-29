package cn.caijiajia.channelcore.components.servcice.operator;

import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.operation.OperationService;
import cn.caijiajia.channelcore.components.service.user.UserDbService;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.req.UserMappingQueryRequest;
import cn.caijiajia.channelcore.resp.OrderMappingInfo;
import cn.caijiajia.channelcore.resp.UserMappingQueryResponse;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class OperationServiceTest {

    @InjectMocks
    private OperationService operationService;

    @Mock
    private UserDbService userDbService;

    @Mock
    private LendDbService lendDbService;

    private UserMappingQueryRequest request;

    @Before
    public void setUp() {
        operationService = new OperationService();
        ReflectionTestUtils.setField(operationService, "userDbService", userDbService);
        ReflectionTestUtils.setField(operationService, "lendDbService", lendDbService);

        request = new UserMappingQueryRequest();
        request.setChannel("SHHB");
        request.setCuid("cuid123");
        request.setUid("uid123");
    }

    /**
     * TC001: 用户信息不存在，返回 null
     */
    @Test
    public void testQueryUserMapping_UserInfoIsNull_ReturnsNull() {
        // Arrange
        request.setQueryOrderMapping(Indicator.Y.name());
        when(userDbService.queryUserInfo(anyString(), anyString(), anyString())).thenReturn(null);

        // Act
        UserMappingQueryResponse response = operationService.queryUserMapping(request);

        // Assert
        assertNull(response);
    }

    /**
     * TC002: 用户信息存在，queryOrderMapping 为 Y，返回订单映射信息
     */
    @Test
    public void testQueryUserMapping_QueryOrderMappingIsY_ReturnsOrderMappingInfo() {
        // Arrange
        request.setQueryOrderMapping(Indicator.Y.name());

        UserInfo userInfo = new UserInfo();
        userInfo.setCuid("cuid123");
        userInfo.setUid("uid123");
        userInfo.setChannel("SHHB");

        when(userDbService.queryUserInfo(eq("SHHB"), eq("cuid123"), eq("uid123"))).thenReturn(userInfo);

        List<LendOrder> lendOrders = new ArrayList<>();
        LendOrder order1 = new LendOrder();
        order1.setOrderNo("order1");
        order1.setChannelOrderNo("channel_order1");
        lendOrders.add(order1);

        when(lendDbService.findAllByUid(eq("SHHB"), eq("uid123"))).thenReturn(lendOrders);

        // Act
        UserMappingQueryResponse response = operationService.queryUserMapping(request);

        // Assert
        assertNotNull(response);
        assertEquals("cuid123", response.getCuid());
        assertEquals("uid123", response.getUid());
        assertNotNull(response.getOrderMappingInfoList());
        assertEquals(1, response.getOrderMappingInfoList().size());
        OrderMappingInfo info = response.getOrderMappingInfoList().get(0);
        assertEquals("order1", info.getOrderNo());
        assertEquals("channel_order1", info.getChannelOrderNo());
    }

    /**
     * TC003: 用户信息存在，queryOrderMapping 为 N，不查询订单映射
     */
    @Test
    public void testQueryUserMapping_QueryOrderMappingIsN_ReturnsOnlyUserInfo() {
        // Arrange
        request.setQueryOrderMapping(Indicator.N.name());

        UserInfo userInfo = new UserInfo();
        userInfo.setCuid("cuid123");
        userInfo.setUid("uid123");
        userInfo.setChannel("SHHB");

        when(userDbService.queryUserInfo(eq("SHHB"), eq("cuid123"), eq("uid123"))).thenReturn(userInfo);

        // Act
        UserMappingQueryResponse response = operationService.queryUserMapping(request);

        // Assert
        assertNotNull(response);
        assertEquals("cuid123", response.getCuid());
        assertEquals("uid123", response.getUid());
        assertNull(response.getOrderMappingInfoList());
        verify(lendDbService, never()).findAllByUid(anyString(), anyString());
    }

    /**
     * TC004: 用户信息存在，queryOrderMapping 为 null，不查询订单映射
     */
    @Test
    public void testQueryUserMapping_QueryOrderMappingIsNull_ReturnsOnlyUserInfo() {
        // Arrange
        request.setQueryOrderMapping(null);

        UserInfo userInfo = new UserInfo();
        userInfo.setCuid("cuid123");
        userInfo.setUid("uid123");
        userInfo.setChannel("SHHB");

        when(userDbService.queryUserInfo(eq("SHHB"), eq("cuid123"), eq("uid123"))).thenReturn(userInfo);

        // Act
        UserMappingQueryResponse response = operationService.queryUserMapping(request);

        // Assert
        assertNotNull(response);
        assertEquals("cuid123", response.getCuid());
        assertEquals("uid123", response.getUid());
        assertNull(response.getOrderMappingInfoList());
        verify(lendDbService, never()).findAllByUid(anyString(), anyString());
    }
}
