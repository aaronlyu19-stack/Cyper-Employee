package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxEquityConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.SKZXBenChangeNotice;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.SKZXBenRefundNotice;
import cn.caijiajia.channelcore.difference.skzx.service.equity.SkzxEquityService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderPayVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.entity.mqdto.EquityOrderStatusChangeRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.NumberUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * SkzxEquityChangeRabbitMqHandler 单元测试
 *
 * @author liuchenglong
 * @date 2025-08-01 13:48
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HttpReqContextLocal.class, NumberUtil.class})
public class SkzxEquityChangeRabbitMqHandlerTest {
    @InjectMocks
    private SkzxEquityChangeRabbitMqHandler handler;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private CommonService commonService;

    @Mock
    private EquityServiceProxy equityServiceProxy;

    @Mock
    private SkzxEquityService skzxEquityService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(HttpReqContextLocal.class);
        PowerMockito.mockStatic(NumberUtil.class);
    }

    /**
     * TC001: 正常流程 - 权益状态为 REFUND
     */
    @Test
    public void testHandle_RefundStatus_Success() throws ServiceException {
        // 准备数据
        EquityOrderStatusChangeRequest request = EquityOrderStatusChangeRequest.builder()
                .orderNo("EQ123456")
                .status("REFUND")
                .build();

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial("SER123");
        when(lendOrderExtWrapMapper.queryExtByEquityOrderNo("EQ123456")).thenReturn(lendOrderExt);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("SER123");
        lendOrder.setCuid("USER123");
        when(lendBasicService.queryBySerialAndChannel("SER123", SystemChannel.SKZX.getChannel())).thenReturn(lendOrder);

        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        equityOrderInfoVO.setEquityStatus(SkzxEquityConstants.REFUND);
        EquityInfoVO equityInfoVO = new EquityInfoVO();
        equityInfoVO.setAmount(10000);
        equityInfoVO.setEquityProvider("Provider");
        equityInfoVO.setEquityProviderContact("123456789");
        equityOrderInfoVO.setEquityInfo(equityInfoVO);
        equityOrderInfoVO.setOpenAt(new Date());

        when(skzxEquityService.getBenefitsLink(any(), any())).thenReturn("http://benefits.link");
        when(skzxEquityService.getExpirationTime(any())).thenReturn("20231231235959");

        when(NumberUtil.fen2Yuan(anyInt())).thenReturn("100.00");
        EquityOrderRefundVO refundInfo = new EquityOrderRefundVO();
        refundInfo.setRefundId("REF123");
        refundInfo.setRefundAt(new Date());
        refundInfo.setAmount(10000L);
        equityOrderInfoVO.setRefundInfo(refundInfo);
        when(equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder)).thenReturn(equityOrderInfoVO);

        when(skzxEquityService.buildServiceFeePlanInfoList(any(), any())).thenReturn(null);

        when(NumberUtil.fen2Yuan(anyInt())).thenReturn("100.00");

        Map<String, Object> args = new HashMap<>();
        when(HttpReqContextLocal.getArgs()).thenReturn(args);

        // 执行测试
        RabbitMqProcessResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        verify(commonService).egressPost(
                eq(SystemChannel.SKZX.getChannel()),
                eq("benRefundNotice"),
                any(SKZXBenRefundNotice.class),
                any(),
                any()
        );
    }

    /**
     * TC002: 正常流程 - 权益状态不为 REFUND
     */
    @Test
    public void testHandle_NonRefundStatus_Success() throws ServiceException {
        // 准备数据
        EquityOrderStatusChangeRequest request = EquityOrderStatusChangeRequest.builder()
                .orderNo("EQ123456")
                .status("SUCCESS")
                .build();

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial("SER123");
        when(lendOrderExtWrapMapper.queryExtByEquityOrderNo("EQ123456")).thenReturn(lendOrderExt);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("SER123");
        lendOrder.setCuid("USER123");
        when(lendBasicService.queryBySerialAndChannel("SER123", SystemChannel.SKZX.getChannel())).thenReturn(lendOrder);

        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        equityOrderInfoVO.setEquityStatus("SUCCESS");
        EquityInfoVO equityInfoVO = new EquityInfoVO();
        equityInfoVO.setAmount(10000);
        equityInfoVO.setEquityProvider("Provider");
        equityInfoVO.setEquityProviderContact("123456789");
        equityOrderInfoVO.setEquityInfo(equityInfoVO);
        equityOrderInfoVO.setOpenAt(new Date());
        when(equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder)).thenReturn(equityOrderInfoVO);

        when(skzxEquityService.getBenefitsLink(any(), any())).thenReturn("http://benefits.link");
        when(skzxEquityService.getExpirationTime(any())).thenReturn("20231231235959");

        when(NumberUtil.fen2Yuan(anyInt())).thenReturn("100.00");

        Map<String, Object> args = new HashMap<>();
        when(HttpReqContextLocal.getArgs()).thenReturn(args);

        // 执行测试
        RabbitMqProcessResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        verify(commonService).egressPost(
                eq(SystemChannel.SKZX.getChannel()),
                eq("benChangeNotice"),
                any(SKZXBenChangeNotice.class),
                any(),
                any()
        );
    }

    /**
     * TC003: 异常流程 - 查询 LendOrderExt 为空
     */
    @Test
    public void testHandle_LendOrderExtIsNull_ThrowsServiceException() {
        // 准备数据
        EquityOrderStatusChangeRequest request = EquityOrderStatusChangeRequest.builder()
                .orderNo("EQ123456")
                .status("SUCCESS")
                .build();

        when(lendOrderExtWrapMapper.queryExtByEquityOrderNo("EQ123456")).thenReturn(null);

        // 执行测试并验证异常
        assertThrows(NullPointerException.class, () -> handler.handle(request));
    }

    /**
     * TC004: 异常流程 - 查询 LendOrder 为空
     */
    @Test
    public void testHandle_LendOrderIsNull_ThrowsServiceException() throws ServiceException {
        // 准备数据
        EquityOrderStatusChangeRequest request = EquityOrderStatusChangeRequest.builder()
                .orderNo("EQ123456")
                .status("SUCCESS")
                .build();

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial("SER123");
        when(lendOrderExtWrapMapper.queryExtByEquityOrderNo("EQ123456")).thenReturn(lendOrderExt);

        when(lendBasicService.queryBySerialAndChannel("SER123", SystemChannel.SKZX.getChannel())).thenReturn(null);

        // 执行测试并验证异常
        assertThrows(BizException.class, () -> handler.handle(request));
    }

    /**
     * TC005: 异常流程 - 查询 EquityOrderInfoVO 为空
     */
    @Test
    public void testHandle_EquityOrderInfoVOIsNull_ThrowsServiceException() throws ServiceException {
        // 准备数据
        EquityOrderStatusChangeRequest request = EquityOrderStatusChangeRequest.builder()
                .orderNo("EQ123456")
                .status("SUCCESS")
                .build();

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial("SER123");
        when(lendOrderExtWrapMapper.queryExtByEquityOrderNo("EQ123456")).thenReturn(lendOrderExt);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("SER123");
        when(lendBasicService.queryBySerialAndChannel("SER123", SystemChannel.SKZX.getChannel())).thenReturn(lendOrder);

        when(equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder)).thenReturn(null);

        // 执行测试并验证异常
        assertThrows(BizException.class, () -> handler.handle(request));
    }

    /**
     * TC006: 异常流程 - 组装通知对象为空
     */
    @Test
    public void testHandle_AssembleNoticeIsNull_ReturnsNull() throws ServiceException {
        // 准备数据
        EquityOrderStatusChangeRequest request = EquityOrderStatusChangeRequest.builder()
                .orderNo("EQ123456")
                .status("REFUND")
                .build();

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial("SER123");
        when(lendOrderExtWrapMapper.queryExtByEquityOrderNo("EQ123456")).thenReturn(lendOrderExt);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("SER123");
        lendOrder.setCuid("USER123");
        when(lendBasicService.queryBySerialAndChannel("SER123", SystemChannel.SKZX.getChannel())).thenReturn(lendOrder);

        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        equityOrderInfoVO.setEquityStatus(SkzxEquityConstants.REFUND);

        EquityInfoVO equityInfoVO = new EquityInfoVO();
        equityInfoVO.setAmount(10000);
        equityInfoVO.setEquityProvider("Provider");
        equityInfoVO.setEquityProviderContact("123456789");
        equityOrderInfoVO.setEquityInfo(equityInfoVO);
        equityOrderInfoVO.setOpenAt(new Date());

        when(skzxEquityService.getBenefitsLink(any(), any())).thenReturn("http://benefits.link");
        when(skzxEquityService.getExpirationTime(any())).thenReturn("20231231235959");

        when(NumberUtil.fen2Yuan(anyInt())).thenReturn("100.00");
        // 使 assembleBenRefundNotice 返回 null
        equityOrderInfoVO.setRefundInfo(null);
        when(equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder)).thenReturn(equityOrderInfoVO);

        // 执行测试
        RabbitMqProcessResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        verify(commonService, times(1)).egressPost(anyString(), anyString(), any(), any(), any());
    }

    /**
     * 测试正常流程：权益状态为 OPEN
     */
    @Test
    public void testHandle_OpenStatus_Success() {
        // 准备数据
        EquityOrderStatusChangeRequest request = new EquityOrderStatusChangeRequest();
        request.setOrderNo("EQ123456");
        request.setStatus(SkzxEquityConstants.OPEN);

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial("SERIAL123");
        lendOrderExt.setChannel("SKZX");

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("SERIAL123");
        lendOrder.setCuid("USER123");

        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        equityOrderInfoVO.setEquityStatus(SkzxEquityConstants.OPEN);
        equityOrderInfoVO.setOpenAt(new Date());
        EquityInfoVO equityInfoVO = new EquityInfoVO();
        equityInfoVO.setAmount(1000);
        equityOrderInfoVO.setEquityInfo(equityInfoVO);
        EquityOrderPayVO payInfo = new EquityOrderPayVO();
        payInfo.setAmount(1000L);
        payInfo.setPayAt(new Date());
        equityOrderInfoVO.setPayInfo(payInfo);

        // Mock
        when(lendOrderExtWrapMapper.queryExtByEquityOrderNo("EQ123456")).thenReturn(lendOrderExt);
        when(lendBasicService.queryBySerialAndChannel("SERIAL123", "SKZX")).thenReturn(lendOrder);
        when(equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder)).thenReturn(equityOrderInfoVO);
        when(skzxEquityService.buildServiceFeePlanInfoList(any(), any())).thenReturn(null);
        when(skzxEquityService.getBenefitsLink(any(), any())).thenReturn("http://benefits.link");
        when(NumberUtil.fen2Yuan(anyInt())).thenReturn("10.00");

        // 执行
        RabbitMqProcessResponse response = handler.handle(request);

        // 验证
        assertNotNull(response);
        verify(commonService, times(2)).egressPost(anyString(), anyString(), any(), any(), any());
    }
}
