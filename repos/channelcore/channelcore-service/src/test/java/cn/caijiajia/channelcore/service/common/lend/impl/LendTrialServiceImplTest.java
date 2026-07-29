package cn.caijiajia.channelcore.service.common.lend.impl;

import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.entity.config.LendRouteConfig;
import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendTrialStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialInBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialReq;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquitySubItem;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.domain.equity.EquityLendTrialBO;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;

/**
 * LendTrialServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-10-27
 */
public class LendTrialServiceImplTest {

    @InjectMocks
    private LendTrialServiceImpl lendTrialService;

    @Mock
    private LendTrailLogMapper lendTrailLogMapper;

    @Mock
    private LendTrackingService lendTrackingService;

    @Mock
    private EquityServiceProxy equityServiceProxy;

    @Mock
    private Configs configs;

    @Mock
    private ChannelConfigService channelConfigService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        // Mock channelConfigService.getLendConfig 方法
        Mockito.when(channelConfigService.getLendConfig(Mockito.anyString()))
                .thenReturn(createMockLendConfig());

        // Mock configs
        Map<String, LendRouteConfig> lendRouteConfigMap = new HashMap<>();
        LendRouteConfig lendRouteConfig = new LendRouteConfig();
        lendRouteConfigMap.put("TEST_CHANNEL", lendRouteConfig);
        Mockito.when(configs.getLendRouteConfig()).thenReturn(lendRouteConfigMap);
    }

    /**
     * 测试正常的借款试算流程 - 不包含权益
     */
    @Test
    public void testLendTrial_WithoutEquity() {
        // 准备测试数据
        LendTrialReq lendTrialReq = createMockLendTrialReq();
        UserTradBusineTypeOutBo userTradBusType = new UserTradBusineTypeOutBo();

        // Mock 权益判断
        Mockito.when(equityServiceProxy.canUseEquityLend(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(),
                Mockito.any(LendConfig.class)))
                .thenReturn(Indicator.N);

        // Mock 借款路由
        LendRouteOutBo lendRouteOutBo = createMockLendRouteOutBo();
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_ROUTE),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendRouteOutBo);

        // Mock 借款试算
        LendSchemeTrailResp lendSchemeTrailResp = createMockLendSchemeTrailResp();
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_REPAYPLAN),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendSchemeTrailResp);

        // Mock 插入日志
        Mockito.when(lendTrailLogMapper.insertSelective(any(LendTrailLog.class))).thenReturn(1);

        // 执行测试
        LendTrialResp result = lendTrialService.lendTrial(lendTrialReq, userTradBusType);

        // 验证结果
        assertNotNull(result);
        assertEquals(Integer.valueOf(300000), result.getTotalLendAmount());
        assertEquals(Integer.valueOf(310000), result.getTotalRepayAmount());
        assertEquals(Integer.valueOf(5000), result.getTotalFee());
        assertEquals(Integer.valueOf(5000), result.getTotalWarrantyFee());
        assertEquals(Integer.valueOf(1000), result.getTotalAmcFee());
        assertEquals("ICBC", result.getAssetBank());
        assertEquals(3, result.getPlanResps().size());
        assertNull(result.getEquityLendTrialInfo()); // 不包含权益信息

        // 验证 lendTrailLogMapper 被调用
        Mockito.verify(lendTrailLogMapper, Mockito.times(1)).insertSelective(any(LendTrailLog.class));

        System.out.println("测试结果: " + JSON.toJSONString(result));
    }

    /**
     * 测试借款试算 - 包含权益
     */
    @Test
    public void testLendTrial_WithEquity() {
        // 准备测试数据
        LendTrialReq lendTrialReq = createMockLendTrialReq();
        UserTradBusineTypeOutBo userTradBusType = new UserTradBusineTypeOutBo();

        // Mock 权益判断 - 可以使用权益
        Mockito.when(equityServiceProxy.canUseEquityLend(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(),
                Mockito.any(LendConfig.class)))
                .thenReturn(Indicator.Y);

        // Mock 借款路由 - 支持权益
        LendRouteOutBo lendRouteOutBo = createMockLendRouteOutBo();
        lendRouteOutBo.setCanUseEquity(Indicator.Y);
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_ROUTE),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendRouteOutBo);

        // Mock 借款试算
        LendSchemeTrailResp lendSchemeTrailResp = createMockLendSchemeTrailResp();
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_REPAYPLAN),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendSchemeTrailResp);

        // Mock 权益试算结果
        EquityLendTrialBO equityLendTrialBO = createMockEquityLendTrialBO();
        Mockito.when(equityServiceProxy.getEquityLendTrialBO(
                any(LendTrialReq.class),
                any(LendConfig.class),
                any(LendRouteOutBo.class)))
                .thenReturn(equityLendTrialBO);

        // Mock 插入日志
        Mockito.when(lendTrailLogMapper.insertSelective(any(LendTrailLog.class))).thenReturn(1);

        // 执行测试
        LendTrialResp result = lendTrialService.lendTrial(lendTrialReq, userTradBusType);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getEquityLendTrialInfo()); // 包含权益信息
        assertNotNull(result.getEquityLendTrialInfo().getEquityInfo());

        // 验证权益信息
        EquityLendTrialVO equityInfo = result.getEquityLendTrialInfo();
        assertNotNull(equityInfo.getEquityInfo());
        assertEquals("TEST_EQUITY_TOKEN", equityInfo.getEquityInfo().getEquityToken());
        assertEquals("PRODUCT_001", equityInfo.getEquityInfo().getProductCode());

        // 验证 lendTrailLogMapper 被调用，并且记录了权益信息
        ArgumentCaptor<LendTrailLog> captor = ArgumentCaptor.forClass(LendTrailLog.class);
        Mockito.verify(lendTrailLogMapper, Mockito.times(1)).insertSelective(captor.capture());
        LendTrailLog capturedLog = captor.getValue();
        assertEquals("TEST_EQUITY_TOKEN", capturedLog.getEquityToken());
        assertEquals("PRODUCT_001", capturedLog.getProductCode());
        assertEquals("EQUITY_CODE_001", capturedLog.getEquityCode());
        assertEquals(LendTrialStatusEnum.SUCCESS.name(), capturedLog.getStatus());

        System.out.println("测试结果（含权益）: " + JSON.toJSONString(result));
    }

    /**
     * 测试借款试算 - 权益信息为null
     */
    @Test
    public void testLendTrial_WithNullEquityInfo() {
        // 准备测试数据
        LendTrialReq lendTrialReq = createMockLendTrialReq();
        UserTradBusineTypeOutBo userTradBusType = new UserTradBusineTypeOutBo();

        // Mock 权益判断 - 可以使用权益
        Mockito.when(equityServiceProxy.canUseEquityLend(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(),
                Mockito.any(LendConfig.class)))
                .thenReturn(Indicator.Y);

        // Mock 借款路由 - 支持权益
        LendRouteOutBo lendRouteOutBo = createMockLendRouteOutBo();
        lendRouteOutBo.setCanUseEquity(Indicator.Y);
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_ROUTE),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendRouteOutBo);

        // Mock 借款试算
        LendSchemeTrailResp lendSchemeTrailResp = createMockLendSchemeTrailResp();
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_REPAYPLAN),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendSchemeTrailResp);

        // Mock 权益试算结果返回 null
        Mockito.when(equityServiceProxy.getEquityLendTrialBO(
                any(LendTrialReq.class),
                any(LendConfig.class),
                any(LendRouteOutBo.class)))
                .thenReturn(null);

        // Mock 插入日志
        Mockito.when(lendTrailLogMapper.insertSelective(any(LendTrailLog.class))).thenReturn(1);

        // 执行测试
        LendTrialResp result = lendTrialService.lendTrial(lendTrialReq, userTradBusType);

        // 验证结果
        assertNotNull(result);
        assertNull(result.getEquityLendTrialInfo()); // 权益信息为空

        System.out.println("测试结果（权益为null）: " + JSON.toJSONString(result));
    }

    /**
     * 测试借款试算 - 抛出ServiceException异常
     */
    @Test
    public void testLendTrial_WithServiceException() {
        // 准备测试数据
        LendTrialReq lendTrialReq = createMockLendTrialReq();
        UserTradBusineTypeOutBo userTradBusType = new UserTradBusineTypeOutBo();

        // Mock 权益判断
        Mockito.when(equityServiceProxy.canUseEquityLend(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(),
                Mockito.any(LendConfig.class)))
                .thenReturn(Indicator.N);

        // Mock 借款路由抛出 ServiceException
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_ROUTE),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenThrow(new ServiceException("10001", "借款路由失败"));

        // Mock 插入日志
        Mockito.when(lendTrailLogMapper.insertSelective(any(LendTrailLog.class))).thenReturn(1);

        // 执行测试 - 应该抛出异常
        try {
            lendTrialService.lendTrial(lendTrialReq, userTradBusType);
            fail("应该抛出 ServiceException");
        } catch (ServiceException e) {
            assertEquals("借款路由失败", e.getMessage());
        }

        // 验证日志被记录，状态为FAIL
        ArgumentCaptor<LendTrailLog> captor = ArgumentCaptor.forClass(LendTrailLog.class);
        Mockito.verify(lendTrailLogMapper, Mockito.times(1)).insertSelective(captor.capture());
        LendTrailLog capturedLog = captor.getValue();
        assertEquals(LendTrialStatusEnum.FAIL.name(), capturedLog.getStatus());
        assertEquals("借款路由失败", capturedLog.getMessage());

        System.out.println("测试结果（ServiceException）: 异常被正确捕获和记录");
    }

    /**
     * 测试借款试算 - 抛出普通异常
     */
    @Test
    public void testLendTrial_WithRuntimeException() {
        // 准备测试数据
        LendTrialReq lendTrialReq = createMockLendTrialReq();
        UserTradBusineTypeOutBo userTradBusType = new UserTradBusineTypeOutBo();

        // Mock 权益判断
        Mockito.when(equityServiceProxy.canUseEquityLend(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(),
                Mockito.any(LendConfig.class)))
                .thenReturn(Indicator.N);

        // Mock 借款路由抛出 RuntimeException
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_ROUTE),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenThrow(new RuntimeException("系统异常"));

        // Mock 插入日志
        Mockito.when(lendTrailLogMapper.insertSelective(any(LendTrailLog.class))).thenReturn(1);

        // 执行测试 - 应该抛出异常
        try {
            lendTrialService.lendTrial(lendTrialReq, userTradBusType);
            fail("应该抛出 RuntimeException");
        } catch (RuntimeException e) {
            assertEquals("系统异常", e.getMessage());
        }

        // 验证日志被记录，状态为FAIL
        ArgumentCaptor<LendTrailLog> captor = ArgumentCaptor.forClass(LendTrailLog.class);
        Mockito.verify(lendTrailLogMapper, Mockito.times(1)).insertSelective(captor.capture());
        LendTrailLog capturedLog = captor.getValue();
        assertEquals(LendTrialStatusEnum.FAIL.name(), capturedLog.getStatus());
        assertEquals("系统异常", capturedLog.getMessage());

        System.out.println("测试结果（RuntimeException）: 异常被正确捕获和记录");
    }

    /**
     * 测试借款试算 - 验证还款计划转换
     */
    @Test
    public void testLendTrial_RepayPlanConversion() {
        // 准备测试数据
        LendTrialReq lendTrialReq = createMockLendTrialReq();
        UserTradBusineTypeOutBo userTradBusType = new UserTradBusineTypeOutBo();

        // Mock 权益判断
        Mockito.when(equityServiceProxy.canUseEquityLend(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(),
                Mockito.any(LendConfig.class)))
                .thenReturn(Indicator.N);

        // Mock 借款路由
        LendRouteOutBo lendRouteOutBo = createMockLendRouteOutBo();
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_ROUTE),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendRouteOutBo);

        // Mock 借款试算
        LendSchemeTrailResp lendSchemeTrailResp = createMockLendSchemeTrailResp();
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_REPAYPLAN),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendSchemeTrailResp);

        // Mock 插入日志
        Mockito.when(lendTrailLogMapper.insertSelective(any(LendTrailLog.class))).thenReturn(1);

        // 执行测试
        LendTrialResp result = lendTrialService.lendTrial(lendTrialReq, userTradBusType);

        // 验证还款计划转换正确
        assertNotNull(result.getPlanResps());
        assertEquals(3, result.getPlanResps().size());

        // 验证第一期
        LendTrialResp.PlanResp plan1 = result.getPlanResps().get(0);
        assertEquals(Integer.valueOf(1), plan1.getPeriod());
        assertEquals(Integer.valueOf(103333), plan1.getAmount());
        assertEquals(Integer.valueOf(100000), plan1.getPrincipal());
        assertEquals(Integer.valueOf(1667), plan1.getFee());
        assertEquals(Integer.valueOf(1666), plan1.getWarrantyFee());
        assertEquals(Integer.valueOf(333), plan1.getAmcFee());
        assertNotNull(plan1.getRepaymentDate());

        System.out.println("测试结果（还款计划转换）: " + JSON.toJSONString(result.getPlanResps()));
    }

    /**
     * 测试借款试算 - 验证日志记录完整性
     */
    @Test
    public void testLendTrial_LogCompleteness() {
        // 准备测试数据
        LendTrialReq lendTrialReq = createMockLendTrialReq();
        UserTradBusineTypeOutBo userTradBusType = new UserTradBusineTypeOutBo();

        // Mock 权益判断
        Mockito.when(equityServiceProxy.canUseEquityLend(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(),
                Mockito.any(LendConfig.class)))
                .thenReturn(Indicator.N);

        // Mock 借款路由
        LendRouteOutBo lendRouteOutBo = createMockLendRouteOutBo();
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_ROUTE),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendRouteOutBo);

        // Mock 借款试算
        LendSchemeTrailResp lendSchemeTrailResp = createMockLendSchemeTrailResp();
        Mockito.when(lendTrackingService.tracking(
                any(LendTrialInBo.class),
                Mockito.any(Function.class),
                eq(LendBizActionCode.TRADE_APILEND_TRIAL_REPAYPLAN),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()))
                .thenReturn(lendSchemeTrailResp);

        // Mock 插入日志
        Mockito.when(lendTrailLogMapper.insertSelective(any(LendTrailLog.class))).thenReturn(1);

        // 执行测试
        lendTrialService.lendTrial(lendTrialReq, userTradBusType);

        // 验证日志记录的完整性
        ArgumentCaptor<LendTrailLog> captor = ArgumentCaptor.forClass(LendTrailLog.class);
        Mockito.verify(lendTrailLogMapper, Mockito.times(1)).insertSelective(captor.capture());
        LendTrailLog capturedLog = captor.getValue();

        // 验证基本信息
        assertEquals("SERIAL-001", capturedLog.getSerial());
        assertEquals("TEST_CHANNEL", capturedLog.getChannel());
        assertEquals("test-uid-001", capturedLog.getUid());
        assertEquals("test-cuid-001", capturedLog.getCuid());
        assertEquals(Long.valueOf(300000L), capturedLog.getAmount());
        assertEquals(Integer.valueOf(3), capturedLog.getStage());

        // 验证路由信息
        assertEquals("ICBC", capturedLog.getBank());
        assertEquals("ASSET-001", capturedLog.getAssetId());
        assertNotNull(capturedLog.getLendRoute());

        // 验证状态
        assertEquals(LendTrialStatusEnum.SUCCESS.name(), capturedLog.getStatus());
        assertEquals(LendTrialStatusEnum.SUCCESS.getDescribe(), capturedLog.getMessage());

        System.out.println("测试结果（日志完整性）: 日志记录完整");
    }

    /**
     * 辅助方法：创建 Mock 的 LendTrialReq
     */
    private LendTrialReq createMockLendTrialReq() {
        LendTrialReq req = new LendTrialReq();
        req.setSerial("SERIAL-001");
        req.setChannel("TEST_CHANNEL");
        req.setUid("test-uid-001");
        req.setCuid("test-cuid-001");
        req.setAmount(300000);
        req.setStage(3);
        req.setLoanLifeToken("TOKEN-001");
        req.setChannelSupportEquityLend(Indicator.Y);
        req.setExtInfo("{}");
        return req;
    }

    /**
     * 辅助方法：创建 Mock 的 LendConfig
     */
    private LendConfig createMockLendConfig() {
        return new LendConfig();
    }

    /**
     * 辅助方法：创建 Mock 的 LendRouteOutBo
     */
    private LendRouteOutBo createMockLendRouteOutBo() {
        LendRouteOutBo bo = new LendRouteOutBo();
        bo.setAssetBank("ICBC");
        bo.setAssetProductId("ASSET-001");
        bo.setCanUseEquity(Indicator.N);
        return bo;
    }

    /**
     * 辅助方法：创建 Mock 的 LendSchemeTrailResp
     */
    private LendSchemeTrailResp createMockLendSchemeTrailResp() {
        LendSchemeTrailResp resp = new LendSchemeTrailResp();
        resp.setTotalLendAmount(300000);
        resp.setTotalRepayAmount(310000);
        resp.setTotalFee(5000);
        resp.setTotalWarrantyFee(5000);
        resp.setTotalAmcFee(1000);
        resp.setFeeType("EQUAL_PRINCIPAL");
        resp.setCustomerIRR(new BigDecimal("0.12"));
        resp.setRealAnnualFeeRate(new BigDecimal("0.18"));
        resp.setActualAnnualFeeRate(new BigDecimal("0.185"));
        resp.setCapitalIRRPreposition(new BigDecimal("0.10"));

        // 创建还款计划
        List<RepayPlanBo> repayPlans = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            RepayPlanBo plan = new RepayPlanBo();
            plan.setStageIdx(i);
            plan.setRepayAmount(103333);
            plan.setLendAmount(100000);
            plan.setFee(1667);
            plan.setWarrantyFee(1666);
            plan.setAmcFee(333);
            plan.setPreferential(0);
            plan.setOriginalAmcFee(333);
            plan.setCouponAmcFee(0);
            plan.setRepayDate(new Date(System.currentTimeMillis() + 86400000L * 30 * i));
            repayPlans.add(plan);
        }
        resp.setRepayPlans(repayPlans);

        return resp;
    }

    /**
     * 辅助方法：创建 Mock 的 EquityLendTrialBO
     */
    private EquityLendTrialBO createMockEquityLendTrialBO() {
        EquityLendTrialBO bo = new EquityLendTrialBO();

        EquityInfoBO equityInfoBO = new EquityInfoBO();
        equityInfoBO.setEquityToken("TEST_EQUITY_TOKEN");
        equityInfoBO.setProductCode("PRODUCT_001");

        EquitySubItem equitySubItem = new EquitySubItem();
        equitySubItem.setEquityCode("EQUITY_CODE_001");

        equityInfoBO.setChannelEquitySubItem(equitySubItem);
        bo.setEquityInfo(equityInfoBO);

        return bo;
    }
}
