package cn.caijiajia.lendengine.service.impl.route;

import cn.caijiajia.adlink.common.req.DspTraceReq;
import cn.caijiajia.adlink.common.resp.DspClickRecordResp;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.req.GetLendParamReq;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.bankgateway.common.resp.GetLendParamResp;
import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.FeeRate;
import cn.caijiajia.lendengine.client.delegator.AdLinkRpc;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.client.delegator.UserDelegator;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.StageOrderStatus;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.InputKeysService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.safetyrpc.CommonOrderQueryInput;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.GetItemValueReq;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.realrisk.feignclient.LoanAuditFeignClient;
import cn.caijiajia.user.common.resp.GetAppChannelResp;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * AbstractRoute单元测试
 */
public class AbstractRouteTest extends BaseMockTest {

    @Mock
    protected SafetyRpc safetyRpc;

    @Mock
    protected LendengineFunctions lendengineFunctions;

    @Mock
    protected Configs configs;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private UserDelegator userDelegator;

    @Mock
    private AdLinkRpc adLinkRpc;

    @Mock
    private LoanWrapperService loanWrapperService;

    @Mock
    private LoanAuditFeignClient loanAuditFeignClient;

    @Mock
    private RiskBizCoreService riskBizCoreService;

    @Mock
    private BankgatewayRpc bankgatewayRpc;

    @Mock
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Mock
    private ThreadPoolTaskExecutor executor;

    @Mock
    private DecisionClientService decisionClientService;

    @Mock
    private InputKeysService inputKeysService;

    @Mock
    private TcInputMySqlSalveService tcInputMySqlSalveService;

    private AbstractRoute abstractRoute;

    @Before
    public void setUp() {
        // 创建AbstractRoute的匿名实现类用于测试
        abstractRoute = new AbstractRoute() {};

        // 使用反射注入Mock对象
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "safetyRpc", safetyRpc);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "lendengineFunctions", lendengineFunctions);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "configs", configs);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "bankGatewayProxyService", bankGatewayProxyService);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "userDelegator", userDelegator);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "loanWrapperService", loanWrapperService);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "decisionClientService", decisionClientService);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "tcInputMySqlSalveService", tcInputMySqlSalveService);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "featureQueryServiceDelegator", featureQueryServiceDelegator);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "adLinkRpc", adLinkRpc);
        org.springframework.test.util.ReflectionTestUtils.setField(abstractRoute, "functions", lendengineFunctions);
    }

    @Test
    public void testGetUserChannelFacts_Success() throws Exception {
        // 准备测试数据
        GetAppChannelResp channelResp = new GetAppChannelResp();
        channelResp.setChannelPackageId("test_package");
        channelResp.setSpreadName("test_spread");

        DspClickRecordResp dspResp = new DspClickRecordResp();
        dspResp.setSource("test_source");
        dspResp.setDspName("test_dsp");

        when(userDelegator.getAppChannel(anyString(), anyString())).thenReturn(channelResp);
        when(adLinkRpc.getDspTraceByUidAndAppName(any(DspTraceReq.class))).thenReturn(dspResp);
        when(safetyRpc.queryOrderCount(any(CommonOrderQueryInput.class))).thenReturn(5L);
        when(configs.getInputKeySwitchConfig()).thenReturn(new HashMap<>());

        // 使用反射调用私有方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getUserChannelFacts", String.class, String.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(abstractRoute, "test_uid", "test_cjjid");

        // 验证结果
        assertNotNull(result);
        assertEquals("test_package", result.get("userChannelPackageId"));
        assertEquals("test_spread", result.get("userSpreadName"));
        assertEquals(5, result.get("orderCount"));
    }

    @Test
    public void testGetUserChannelFacts_Exception() throws Exception {
        // 准备测试数据
        when(userDelegator.getAppChannel(anyString(), anyString())).thenThrow(new RuntimeException("Test exception"));
        when(configs.getInputKeySwitchConfig()).thenReturn(new HashMap<>());

        // 使用反射调用私有方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getUserChannelFacts", String.class, String.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(abstractRoute, "test_uid", "test_cjjid");

        // 验证结果 - 异常被捕获,返回空map或部分数据
        assertNotNull(result);
    }

    @Test
    public void testGetLightAssetInputItemFacts_Success() throws Exception {
        // 准备测试数据
        Map<String, Object> drMap = new HashMap<>();
        drMap.put("bocWfCreditStatus", "SUCCESS");
        drMap.put("bocWfCreditLimit", 100000);

        CreditAccountResp creditResp = new CreditAccountResp();
        creditResp.setCanLendMaxAmount(50000);

        when(decisionClientService.getInputItemValues(any())).thenReturn(drMap);
        when(bankGatewayProxyService.getCreditAccountInfo(any(CreditAccountReq.class))).thenReturn(creditResp);
        when(configs.getInputKeySwitchConfig()).thenReturn(new HashMap<>());

        // 使用反射调用私有方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getLightAssetInputItemFacts", String.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(abstractRoute, "test_uid");

        // 验证结果
        assertNotNull(result);
        assertEquals("SUCCESS", result.get("BOCWFCREDITSTATUS"));
        assertEquals(100000, result.get("BOCWFCREDITLIMIT"));
        assertEquals(50000, result.get("BOCLD_CAN_LEND_MAX_AMOUNT"));
    }

    @Test
    public void testIsCanRepaymentAny_BalanceTransfer() throws Exception {
        // 准备测试数据
        when(featureQueryServiceDelegator.getFeatureValue(anyString(), anyString(), any())).thenReturn(true);

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("isCanRepaymentAny", String.class, String.class);
        method.setAccessible(true);

        // 执行测试
        boolean result = (boolean) method.invoke(abstractRoute, "test_uid", "BALANCE_TRANSFER");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testIsCanRepaymentAny_Cash() throws Exception {
        // 准备测试数据
        when(featureQueryServiceDelegator.getFeatureValue(anyString(), anyString(), any())).thenReturn(true);

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("isCanRepaymentAny", String.class, String.class);
        method.setAccessible(true);

        // 执行测试
        boolean result = (boolean) method.invoke(abstractRoute, "test_uid", "CASH");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testIsCanRepaymentAny_OtherType() throws Exception {
        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("isCanRepaymentAny", String.class, String.class);
        method.setAccessible(true);

        // 执行测试
        boolean result = (boolean) method.invoke(abstractRoute, "test_uid", "ENJOY_PAY");

        // 验证结果
        assertFalse(result);
    }

    @Test
    public void testGetUserStageOrder_Success() throws Exception {
        // 准备测试数据
        Set<String> statusSet = new HashSet<>();
        statusSet.add(StageOrderStatus.LENDING.toString());
        statusSet.add(StageOrderStatus.PAY_OFF.toString());

        List<OrdersInfo> orders = new ArrayList<>();
        OrdersInfo order1 = new OrdersInfo();
        order1.setOrderNo("order1");
        order1.setLendStatus(StageOrderStatus.LENDING.toString());
        OrdersInfo order2 = new OrdersInfo();
        order2.setOrderNo("order2");
        order2.setLendStatus(StageOrderStatus.EXCEED.toString());
        orders.add(order1);
        orders.add(order2);

        when(safetyRpc.getOrdersWithStatus(anyString(), any(), any(Boolean.class))).thenReturn(orders);

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getUserStageOrder", String.class, Set.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        List<OrdersInfo> result = (List<OrdersInfo>) method.invoke(abstractRoute, "test_uid", statusSet);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("order1", result.get(0).getOrderNo());
    }

    @Test
    public void testGetUserStageOrder_EmptyResult() throws Exception {
        // 准备测试数据
        Set<String> statusSet = new HashSet<>();
        statusSet.add(StageOrderStatus.LENDING.toString());

        when(safetyRpc.getOrdersWithStatus(anyString(), any(), any(Boolean.class))).thenReturn(new ArrayList<>());

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getUserStageOrder", String.class, Set.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        List<OrdersInfo> result = (List<OrdersInfo>) method.invoke(abstractRoute, "test_uid", statusSet);

        // 验证结果
        assertNull(result);
    }

    @Test
    public void testIsSupportLend_WithCoupons() throws Exception {
        // 准备测试数据
        List<CouponVo> coupons = new ArrayList<>();
        CouponVo coupon = new CouponVo();
        coupon.setType(CouponType.LEND_CASH_REWARD.name());
        coupon.setUseConditions("[{\"applyToBizTypes\":[\"BALANCE_TRANSFER\"]}]");
        coupons.add(coupon);

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("isSupportLend", List.class);
        method.setAccessible(true);

        // 执行测试
        boolean result = (boolean) method.invoke(abstractRoute, coupons);

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testIsSupportLend_EmptyList() throws Exception {
        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("isSupportLend", List.class);
        method.setAccessible(true);

        // 执行测试
        boolean result = (boolean) method.invoke(abstractRoute, new ArrayList<>());

        // 验证结果
        assertFalse(result);
    }

    @Test
    public void testGetCashFeeAnnualRateInfo_Success() throws Exception {
        // 准备测试数据
        Map<String, Object> feeRateInfo = new HashMap<>();
        feeRateInfo.put("rate", 0.15);
        when(featureQueryServiceDelegator.getFeatureValue(anyString(), anyString())).thenReturn(feeRateInfo);

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getCashFeeAnnualRateInfo", String.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(abstractRoute, "test_uid");

        // 验证结果
        assertNotNull(result);
        assertEquals(0.15, result.get("rate"));
    }

    @Test
    public void testGetAssetBankTodayValidLendAmount_Success() throws Exception {
        // 准备测试数据
        Map<String, Object> lendAmount = new HashMap<>();
        lendAmount.put("SSJtodayValidTotalLendAmountFromLE", 1000000);
        when(featureQueryServiceDelegator.getFeatureValue(anyString(), anyString(), any(Map.class))).thenReturn(lendAmount);

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getAssetBankTodayValidLendAmount", String.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(abstractRoute, "test_uid");

        // 验证结果
        assertNotNull(result);
        assertEquals(1000000, result.get("SSJtodayValidTotalLendAmountFromLE"));
    }

    @Test
    public void testGetLendInputParamsV3_Success() throws Exception {
        // 准备测试数据
        Map<String, Object> inputParams = new HashMap<>();
        inputParams.put("param1", "value1");
        when(tcInputMySqlSalveService.getTcInputUseSqlSalveByAssetId()).thenReturn(inputParams);

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getLendInputParamsV3", String.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(abstractRoute, "test_uid");

        // 验证结果
        assertNotNull(result);
        assertEquals("value1", result.get("param1"));
    }

    @Test
    public void testGetLendInputParamsV3_EmptyResult() throws Exception {
        // 准备测试数据
        when(tcInputMySqlSalveService.getTcInputUseSqlSalveByAssetId()).thenReturn(null);

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getLendInputParamsV3", String.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(abstractRoute, "test_uid");

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testAddCustomizedParams_Success() throws Exception {
        // 准备测试数据
        Map<String, Object> routeFacts = new HashMap<>();

        List<Account> accounts = new ArrayList<>();
        Account account = new Account();
        account.setBusinessType(BusinessTypeEnum.BALANCE_TRANSFER.name());
        List<FeeRate> feeRates = new ArrayList<>();
        FeeRate feeRate = new FeeRate();
        feeRate.setStage(3);
        feeRate.setAnnualFeeRate(0.15f);
        feeRates.add(feeRate);
        account.setFeeRateInfoList(feeRates);
        accounts.add(account);

        when(lendengineFunctions.getActualAccounts(anyString(), any())).thenReturn(accounts);
        when(lendengineFunctions.getAllUserAvailableCoupons(anyString())).thenReturn(new ArrayList<>());
        when(lendengineFunctions.isFirstLend(anyString())).thenReturn(true);
        when(lendengineFunctions.getUserAvailableAssetIdList(anyString(), any())).thenReturn(Lists.newArrayList("ASSET1", "ASSET2"));
        when(configs.getInputKeySwitchConfig()).thenReturn(new HashMap<>());

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("addCustomizedParams", Map.class, String.class, String.class, String.class, Boolean.class);
        method.setAccessible(true);

        // 执行测试
        method.invoke(abstractRoute, routeFacts, "test_uid", "CASH", "APP", true);

        // 验证结果
        assertNotNull(routeFacts);
        assertEquals("CASH", routeFacts.get("businessType"));
        assertEquals("APP", routeFacts.get("lendSource"));
        assertEquals("true", routeFacts.get("firstLend"));
        assertEquals("ASSET1,ASSET2", routeFacts.get("supportLightAssetIds"));
    }

    @Test
    public void testGetInputItemFacts_Success() throws Exception {
        // 准备测试数据
        Map<String, Object> itemValue = new HashMap<>();
        itemValue.put("firstLendToNowDayInterval", 30);
        itemValue.put("maxExceedDay", 5);

        when(loanWrapperService.getLendItemValues(any(GetItemValueReq.class))).thenReturn(itemValue);
        when(configs.getGetConfigKeysValueSwitch()).thenReturn(1);
        when(configs.getInputKeysConfig()).thenReturn(new HashMap<>());

        // 使用反射调用方法
        java.lang.reflect.Method method = AbstractRoute.class.getDeclaredMethod("getInputItemFacts", String.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(abstractRoute, "test_uid");

        // 验证结果
        assertNotNull(result);
        assertTrue(result.containsKey("FIRSTLENDTONOWDAYINTERVAL"));
        assertTrue(result.containsKey("firstLendToNowDayInterval"));
    }
}
