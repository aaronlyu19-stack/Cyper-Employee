package cn.caijiajia.channelcore.openapi.service.xykd;

import cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.constant.xykd.LendStatus;
import cn.caijiajia.channelcore.openapi.constant.xykd.LoanFundMode;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdLendResultNotify;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.*;

/**
 * XykdLendResultServiceImpl 单元测试
 *
 * @author wuxiaoxing
 * @date 2023/6/19 16:05
 */
public class XykdLendResultServiceImplTest {

    @InjectMocks
    private XykdLendResultServiceImpl xykdLendResultService;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private LendFeignClient lendFeignClient;

    @Mock
    private ILendQueryService lendQueryService;

    @Mock
    private XykdNotifyService notifyService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private LendFieldHandleServiceImpl lendFieldHandleService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试正常的放款结果处理流程
     */
    @Test
    public void testDealLendResult_NormalCase() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        LendOrder lendOrder = createMockLendOrder();
        GetLendResultV2Resp getLendResultResp = createMockGetLendResultResp();
        OrdersInfo ordersInfo = createMockOrdersInfo();
        ChannelConfig channelConfig = createMockChannelConfig();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(getLendResultResp);
        Mockito.when(lendQueryService.lendQuery(any(LendQueryReq.class)))
                .thenReturn(ordersInfo);
        Mockito.when(configsUtil.fetchChannelConfigGray(anyString()))
                .thenReturn(channelConfig);
        Mockito.when(lendFieldHandleService.lendStatusConvert(any(LendFieldHandleVo.class)))
                .thenReturn(LendStatus.SUCCESS.name());

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 验证服务调用
        Mockito.verify(lendBasicService).dealLendResult(request);
        Mockito.verify(lendFeignClient).getLendResultV2(anyMapOf(String.class, String.class));
        Mockito.verify(lendQueryService).lendQuery(any(LendQueryReq.class));
        Mockito.verify(notifyService).notify(
                eq("TEST_CHANNEL"),
                eq("egress_alias"),
                eq("lendResultNotify"),
                anyString(),
                anyString(),
                any(XykdLendResultNotify.class)
        );

    }

    /**
     * 测试 lendOrder 为 null 的情况（API用户在还呗APP借款）
     */
    @Test
    public void testDealLendResult_LendOrderNull() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();

        // Mock 依赖服务 - 返回 null
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(null);

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 验证只调用了 lendBasicService，后续逻辑没有执行
        Mockito.verify(lendBasicService).dealLendResult(request);
        Mockito.verify(lendFeignClient, Mockito.never()).getLendResultV2(anyMapOf(String.class, String.class));
        Mockito.verify(notifyService, Mockito.never()).notify(
                anyString(), anyString(), anyString(), anyString(), anyString(), any()
        );

    }

    /**
     * 测试 getLendResultResp 为 null 的情况（没有借款提交记录）
     */
    @Test(expected = ServiceException.class)
    public void testDealLendResult_GetLendResultRespNull() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        LendOrder lendOrder = createMockLendOrder();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(null);

        // 执行测试 - 应该抛出 ServiceException
        xykdLendResultService.dealLendResult(request);
    }

    /**
     * 测试订单状态为 CREATED 的情况（不发送通知）
     */
    @Test
    public void testDealLendResult_StatusCreated() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.CREATED.name());
        GetLendResultV2Resp getLendResultResp = createMockGetLendResultResp();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(getLendResultResp);

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 验证没有调用通知相关服务
        Mockito.verify(lendQueryService, Mockito.never()).lendQuery(any(LendQueryReq.class));
        Mockito.verify(notifyService, Mockito.never()).notify(
                anyString(), anyString(), anyString(), anyString(), anyString(), any()
        );

    }

    /**
     * 测试订单状态为 PROCESSING 的情况（不发送通知）
     */
    @Test
    public void testDealLendResult_StatusProcessing() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.PROCESSING.name());
        GetLendResultV2Resp getLendResultResp = createMockGetLendResultResp();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(getLendResultResp);

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 验证没有调用通知相关服务
        Mockito.verify(lendQueryService, Mockito.never()).lendQuery(any(LendQueryReq.class));
        Mockito.verify(notifyService, Mockito.never()).notify(
                anyString(), anyString(), anyString(), anyString(), anyString(), any()
        );

    }

    /**
     * 测试 AMC 订单的通知（设置 loanFundMode）
     */
    @Test
    public void testDealLendResult_WithAmcOrder() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        LendOrder lendOrder = createMockLendOrder();
        GetLendResultV2Resp getLendResultResp = createMockGetLendResultResp();
        OrdersInfo ordersInfo = createMockOrdersInfo();
        ordersInfo.setWhetherAmc(Indicator.Y.name());
        ChannelConfig channelConfig = createMockChannelConfig();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(getLendResultResp);
        Mockito.when(lendQueryService.lendQuery(any(LendQueryReq.class)))
                .thenReturn(ordersInfo);
        Mockito.when(configsUtil.fetchChannelConfigGray(anyString()))
                .thenReturn(channelConfig);
        Mockito.when(lendFieldHandleService.lendStatusConvert(any(LendFieldHandleVo.class)))
                .thenReturn(LendStatus.SUCCESS.name());
        // Mock 开关为关闭状态
        Mockito.when(configsUtil.getChannelCoreSwitch(SystemConstant.XYKD_ROUTENAME, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE))
                .thenReturn(true);

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 捕获传递给 notifyService 的参数
        ArgumentCaptor<XykdLendResultNotify> captor = ArgumentCaptor.forClass(XykdLendResultNotify.class);
        Mockito.verify(notifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                captor.capture()
        );

        // 验证 AMC 订单设置了 loanFundMode
        XykdLendResultNotify notify = captor.getValue();
        assertEquals(LoanFundMode.AMC.name(), notify.getLoanFundMode());

    }

    /**
     * 测试 lendFeignClient 参数正确性
     */
    @Test
    public void testDealLendResult_VerifyLendFeignClientParams() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        request.setBizSerial("BIZ-SERIAL-001");
        LendOrder lendOrder = createMockLendOrder();
        GetLendResultV2Resp getLendResultResp = createMockGetLendResultResp();
        OrdersInfo ordersInfo = createMockOrdersInfo();
        ChannelConfig channelConfig = createMockChannelConfig();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(getLendResultResp);
        Mockito.when(lendQueryService.lendQuery(any(LendQueryReq.class)))
                .thenReturn(ordersInfo);
        Mockito.when(configsUtil.fetchChannelConfigGray(anyString()))
                .thenReturn(channelConfig);
        Mockito.when(lendFieldHandleService.lendStatusConvert(any(LendFieldHandleVo.class)))
                .thenReturn(LendStatus.SUCCESS.name());

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 捕获传递给 lendFeignClient 的参数
        ArgumentCaptor<Map> mapCaptor = ArgumentCaptor.forClass(Map.class);
        Mockito.verify(lendFeignClient).getLendResultV2(mapCaptor.capture());

        // 验证参数正确性
        Map<String, String> capturedMap = mapCaptor.getValue();
        assertEquals("BIZ-SERIAL-001", capturedMap.get("bizSerial"));
        assertEquals("BIZ-SERIAL-001", capturedMap.get("submitBizSerial"));

    }

    /**
     * 测试通知参数的正确性
     */
    @Test
    public void testDealLendResult_VerifyNotifyParams() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setAmount(300000L);
        lendOrder.setCuid("CUID-001");
        lendOrder.setSerial("SERIAL-001");
        lendOrder.setMessage("SUCCESS");
        GetLendResultV2Resp getLendResultResp = createMockGetLendResultResp();
        OrdersInfo ordersInfo = createMockOrdersInfo();
        ordersInfo.setAnnualFeeRate(new BigDecimal("35.99"));
        ChannelConfig channelConfig = createMockChannelConfig();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(getLendResultResp);
        Mockito.when(lendQueryService.lendQuery(any(LendQueryReq.class)))
                .thenReturn(ordersInfo);
        Mockito.when(configsUtil.fetchChannelConfigGray(anyString()))
                .thenReturn(channelConfig);
        Mockito.when(lendFieldHandleService.lendStatusConvert(any(LendFieldHandleVo.class)))
                .thenReturn(LendStatus.SUCCESS.name());

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 捕获传递给 notifyService 的参数
        ArgumentCaptor<XykdLendResultNotify> captor = ArgumentCaptor.forClass(XykdLendResultNotify.class);
        Mockito.verify(notifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                captor.capture()
        );

        // 验证通知参数
        XykdLendResultNotify notify = captor.getValue();
        assertEquals("CUID-001", notify.getXyUserId());
        assertEquals("SERIAL-001", notify.getLoanOrderId());
        assertEquals("SERIAL-001", notify.getOrderNo());
        assertEquals(Integer.valueOf(300000), notify.getLoanAmount());
        assertEquals(LendStatus.SUCCESS.name(), notify.getStatus());
        assertEquals("SUCCESS", notify.getMsg());
        assertNotNull(notify.getYearRate());
    }

    /**
     * 测试固定利率开关关闭且为AMC订单时，利率不变
     */
    @Test
    public void testDealLendResult_FixedInterestRateSwitch_Off_WithAmcOrder() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        LendOrder lendOrder = createMockLendOrder();
        GetLendResultV2Resp getLendResultResp = createMockGetLendResultResp();
        OrdersInfo ordersInfo = createMockOrdersInfo();
        ordersInfo.setWhetherAmc(Indicator.Y.name());
        ordersInfo.setAnnualFeeRate(new BigDecimal("35.99")); // 原始利率35.99%
        ChannelConfig channelConfig = createMockChannelConfig();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(getLendResultResp);
        Mockito.when(lendQueryService.lendQuery(any(LendQueryReq.class)))
                .thenReturn(ordersInfo);
        Mockito.when(configsUtil.fetchChannelConfigGray(anyString()))
                .thenReturn(channelConfig);
        Mockito.when(lendFieldHandleService.lendStatusConvert(any(LendFieldHandleVo.class)))
                .thenReturn(LendStatus.SUCCESS.name());
        // Mock 开关为关闭状态
        Mockito.when(configsUtil.getChannelCoreSwitch(anyString(), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE)))
                .thenReturn(false);

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 捕获传递给 notifyService 的参数
        ArgumentCaptor<XykdLendResultNotify> captor = ArgumentCaptor.forClass(XykdLendResultNotify.class);
        Mockito.verify(notifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                captor.capture()
        );

        // 验证结果
        XykdLendResultNotify notify = captor.getValue();
        // AMC订单无论开关状态都会设置loanFundMode
        assertEquals(LoanFundMode.AMC.name(), notify.getLoanFundMode());
        // 验证利率保持原值（开关关闭时不使用固定利率）
        assertEquals(new BigDecimal("0.3599"), notify.getYearRate());
    }

    /**
     * 测试固定利率开关开启且为AMC订单时，利率被修改为0.2399并设置loanFundMode
     */
    @Test
    public void testDealLendResult_FixedInterestRateSwitch_On_WithAmcOrder() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        LendOrder lendOrder = createMockLendOrder();
        GetLendResultV2Resp getLendResultResp = createMockGetLendResultResp();
        OrdersInfo ordersInfo = createMockOrdersInfo();
        ordersInfo.setWhetherAmc(Indicator.Y.name());
        ordersInfo.setAnnualFeeRate(new BigDecimal("35.99")); // 原始利率35.99%
        ChannelConfig channelConfig = createMockChannelConfig();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(getLendResultResp);
        Mockito.when(lendQueryService.lendQuery(any(LendQueryReq.class)))
                .thenReturn(ordersInfo);
        Mockito.when(configsUtil.fetchChannelConfigGray(anyString()))
                .thenReturn(channelConfig);
        Mockito.when(lendFieldHandleService.lendStatusConvert(any(LendFieldHandleVo.class)))
                .thenReturn(LendStatus.SUCCESS.name());
        // Mock 开关为开启状态
        Mockito.when(configsUtil.getChannelCoreSwitch(anyString(), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE)))
                .thenReturn(true);

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 捕获传递给 notifyService 的参数
        ArgumentCaptor<XykdLendResultNotify> captor = ArgumentCaptor.forClass(XykdLendResultNotify.class);
        Mockito.verify(notifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                captor.capture()
        );

        // 验证结果
        XykdLendResultNotify notify = captor.getValue();
        // 验证loanFundMode被设置为AMC
        assertEquals(LoanFundMode.AMC.name(), notify.getLoanFundMode());
        // 验证利率被修改为固定值0.2399
        assertEquals(new BigDecimal("0.2399"), notify.getYearRate());

        // 验证开关被调用
        Mockito.verify(configsUtil).getChannelCoreSwitch(anyString(), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE));
    }

    /**
     * 测试固定利率开关开启但非AMC订单时，利率不变且loanFundMode不设置
     */
    @Test
    public void testDealLendResult_FixedInterestRateSwitch_On_WithoutAmcOrder() {
        // 准备测试数据
        LendResultRabbitMqRequest request = createMockLendResultRequest();
        LendOrder lendOrder = createMockLendOrder();
        GetLendResultV2Resp getLendResultResp = createMockGetLendResultResp();
        OrdersInfo ordersInfo = createMockOrdersInfo();
        ordersInfo.setWhetherAmc(Indicator.N.name()); // 非AMC订单
        ordersInfo.setAnnualFeeRate(new BigDecimal("35.99"));
        ChannelConfig channelConfig = createMockChannelConfig();

        // Mock 依赖服务
        Mockito.when(lendBasicService.dealLendResult(any(LendResultRabbitMqRequest.class)))
                .thenReturn(lendOrder);
        Mockito.when(lendFeignClient.getLendResultV2(anyMapOf(String.class, String.class)))
                .thenReturn(getLendResultResp);
        Mockito.when(lendQueryService.lendQuery(any(LendQueryReq.class)))
                .thenReturn(ordersInfo);
        Mockito.when(configsUtil.fetchChannelConfigGray(anyString()))
                .thenReturn(channelConfig);
        Mockito.when(lendFieldHandleService.lendStatusConvert(any(LendFieldHandleVo.class)))
                .thenReturn(LendStatus.SUCCESS.name());
        // Mock 开关为开启状态
        Mockito.when(configsUtil.getChannelCoreSwitch(anyString(), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE)))
                .thenReturn(true);

        // 执行测试
        xykdLendResultService.dealLendResult(request);

        // 捕获传递给 notifyService 的参数
        ArgumentCaptor<XykdLendResultNotify> captor = ArgumentCaptor.forClass(XykdLendResultNotify.class);
        Mockito.verify(notifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                captor.capture()
        );

        // 验证结果
        XykdLendResultNotify notify = captor.getValue();
        // 验证loanFundMode不应该被设置
        assertEquals(null, notify.getLoanFundMode());
        // 验证利率保持原值，因为不是AMC订单
        assertEquals(new BigDecimal("0.3599"), notify.getYearRate());
    }

    /**
     * 辅助方法：创建 Mock 的 LendResultRabbitMqRequest
     */
    private LendResultRabbitMqRequest createMockLendResultRequest() {
        LendResultRabbitMqRequest request = new LendResultRabbitMqRequest();
        request.setBizSerial("BIZ-SERIAL-001");
        request.setInnerSerial("INNER-SERIAL-001");
        request.setOrderNo("ORDER-001");
        request.setUid("UID-001");
        return request;
    }

    /**
     * 辅助方法：创建 Mock 的 LendOrder
     */
    private LendOrder createMockLendOrder() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("ORDER-001");
        lendOrder.setUid("UID-001");
        lendOrder.setChannel("TEST_CHANNEL");
        lendOrder.setSerial("SERIAL-001");
        lendOrder.setCuid("CUID-001");
        lendOrder.setAmount(300000L);
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setLentTime(new Date());
        lendOrder.setMessage("放款成功");
        return lendOrder;
    }

    /**
     * 辅助方法：创建 Mock 的 GetLendResultV2Resp
     */
    private GetLendResultV2Resp createMockGetLendResultResp() {
        GetLendResultV2Resp resp = new GetLendResultV2Resp();
        resp.setSubmitBizSerial("BIZ-SERIAL-001");
        resp.setOrderNo("ORDER-001");
        return resp;
    }

    /**
     * 辅助方法：创建 Mock 的 OrdersInfo
     */
    private OrdersInfo createMockOrdersInfo() {
        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setOrderNo("ORDER-001");
        ordersInfo.setUid("UID-001");
        ordersInfo.setAnnualFeeRate(new BigDecimal("35.99"));
        ordersInfo.setWhetherAmc(Indicator.N.name());
        return ordersInfo;
    }

    /**
     * 辅助方法：创建 Mock 的 ChannelConfig
     */
    private ChannelConfig createMockChannelConfig() {
        ChannelConfig channelConfig = new ChannelConfig();

        ChannelBaseConfig baseConfig = new ChannelBaseConfig();
        baseConfig.setEgressAlias("egress_alias");
        baseConfig.setAppId("APP_ID_001");
        channelConfig.setChannelBaseConfig(baseConfig);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setLendResultNotify("http://notify.url");
        channelConfig.setLendConfig(lendConfig);

        return channelConfig;
    }
}
