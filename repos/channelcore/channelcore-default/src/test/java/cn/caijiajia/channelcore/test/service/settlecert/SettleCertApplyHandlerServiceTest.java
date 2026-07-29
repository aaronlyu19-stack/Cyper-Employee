package cn.caijiajia.channelcore.test.service.settlecert;

import cn.caijiajia.channelcore.constants.enums.SettleCertStatusEnum;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.settlecert.SettleCertApplyHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertApplyResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertExtendRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyResp;
import cn.caijiajia.channelcoreapi.api.handler.settlecert.SettleCertApplyApiHandlerImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 结清证明申请处理器服务单元测试
 *
 * @author liuchenglong
 * @date 2025-09-03 16:04
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HttpReqContextLocal.class})
public class SettleCertApplyHandlerServiceTest {

    @InjectMocks
    private SettleCertApplyHandlerService settleCertApplyHandlerService;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private SettleCertApplyApiHandlerImpl settleCertApplyApiHandler;


    @Before
    public void setUp() {
        PowerMockito.mockStatic(HttpReqContextLocal.class);
    }

    /**
     * 测试verifyParameter方法 - 正常情况：订单存在
     */
    @Test
    public void testVerifyParameter_OrderExists() {
        // 准备测试数据
        String channel = "testChannel";
        String channelLoanId = "testChannelLoanId";
        SettleCertApplyRequest request = new SettleCertApplyRequest();
        request.setChannelLoanId(channelLoanId);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("testOrderNo");
        lendOrder.setUid("testUid");
        lendOrder.setCuid("testCuid");

        // Mock行为
        PowerMockito.when(HttpReqContextLocal.getChannel()).thenReturn(channel);
        when(lendBasicService.queryBySerialAndChannel(channelLoanId, channel)).thenReturn(lendOrder);

        // 执行测试
        settleCertApplyHandlerService.verifyParameter(request);

        // 验证结果
        assertEquals("testOrderNo", request.getOrderNo());
        assertEquals("testUid", request.getUid());
        assertEquals("testCuid", request.getCuid());
        verify(lendBasicService).queryBySerialAndChannel(channelLoanId, channel);
    }

    /**
     * 测试verifyParameter方法 - 异常情况：订单不存在
     */
    @Test
    public void testVerifyParameter_OrderNotExists() {
        // 准备测试数据
        String channel = "testChannel";
        String channelLoanId = "testChannelLoanId";
        SettleCertApplyRequest request = new SettleCertApplyRequest();
        request.setChannelLoanId(channelLoanId);

        // Mock行为
        PowerMockito.when(HttpReqContextLocal.getChannel()).thenReturn(channel);
        when(lendBasicService.queryBySerialAndChannel(channelLoanId, channel)).thenReturn(null);

        // 执行测试并验证异常
        ServiceException exception = assertThrows(ServiceException.class, () -> settleCertApplyHandlerService.verifyParameter(request));

        // 验证异常信息
        assertEquals(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(), exception.getErrorCode());
        assertEquals(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg(), exception.getMessage());
        verify(lendBasicService).queryBySerialAndChannel(channelLoanId, channel);
    }

    /**
     * 测试handle方法 - 正常情况：请求处理成功，扩展信息为null
     */
    @Test
    public void testHandle_Success_ExtendInfoIsNull() {
        // 准备测试数据
        String channel = "testChannel";
        SettleCertApplyRequest request = new SettleCertApplyRequest();
        request.setApplySerial("testApplySerial");
        request.setChannelLoanId("testChannelLoanId");
        request.setCuid("testCuid");
        request.setUid("testUid");
        request.setExtendInfo(null);

        SettleCertApplyResp settleCertApplyResp = new SettleCertApplyResp();
        settleCertApplyResp.setSettleCertStatus(cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum.ISSUED);

        // Mock行为
        PowerMockito.when(HttpReqContextLocal.getChannel()).thenReturn(channel);
        when(settleCertApplyApiHandler.handle(any(SettleCertApplyReq.class))).thenReturn(settleCertApplyResp);

        // 执行测试
        SettleCertApplyResponse response = settleCertApplyHandlerService.handle(request);

        // 验证结果
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());
        assertEquals(SettleCertStatusEnum.ISSUED, response.getSettleCertStatus());
        verify(settleCertApplyApiHandler).handle(any(SettleCertApplyReq.class));
    }

    /**
     * 测试handle方法 - 正常情况：请求处理成功，扩展信息不为null
     */
    @Test
    public void testHandle_Success_ExtendInfoNotNull() {
        // 准备测试数据
        String channel = "testChannel";
        SettleCertApplyRequest request = new SettleCertApplyRequest();
        request.setApplySerial("testApplySerial");
        request.setChannelLoanId("testChannelLoanId");
        request.setCuid("testCuid");
        request.setUid("testUid");

        SettleCertExtendRequest extendRequest = new SettleCertExtendRequest();
        extendRequest.setTransType(cn.caijiajia.channelcore.constants.enums.SettleCertTransTypeEnum.SFTP);
        request.setExtendInfo(extendRequest);

        SettleCertApplyResp settleCertApplyResp = new SettleCertApplyResp();
        settleCertApplyResp.setSettleCertStatus(cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum.ISSUED);

        // Mock行为
        PowerMockito.when(HttpReqContextLocal.getChannel()).thenReturn(channel);
        when(settleCertApplyApiHandler.handle(any(SettleCertApplyReq.class))).thenReturn(settleCertApplyResp);

        // 执行测试
        SettleCertApplyResponse response = settleCertApplyHandlerService.handle(request);

        // 验证结果
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());
        assertEquals(SettleCertStatusEnum.ISSUED, response.getSettleCertStatus());
        verify(settleCertApplyApiHandler).handle(any(SettleCertApplyReq.class));
    }

    /**
     * 测试handle方法 - 边界情况：settleCertStatus为null
     */
    @Test
    public void testHandle_Success_SettleCertStatusIsNull() {
        // 准备测试数据
        String channel = "testChannel";
        SettleCertApplyRequest request = new SettleCertApplyRequest();
        request.setApplySerial("testApplySerial");
        request.setChannelLoanId("testChannelLoanId");
        request.setCuid("testCuid");
        request.setUid("testUid");
        request.setExtendInfo(null);

        SettleCertApplyResp settleCertApplyResp = new SettleCertApplyResp();
        settleCertApplyResp.setSettleCertStatus(null);

        // Mock行为
        PowerMockito.when(HttpReqContextLocal.getChannel()).thenReturn(channel);
        when(settleCertApplyApiHandler.handle(any(SettleCertApplyReq.class))).thenReturn(settleCertApplyResp);

        // 执行测试
        SettleCertApplyResponse response = settleCertApplyHandlerService.handle(request);

        // 验证结果
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());
        assertNull(response.getSettleCertStatus());
        verify(settleCertApplyApiHandler).handle(any(SettleCertApplyReq.class));
    }
}
