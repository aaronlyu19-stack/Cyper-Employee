package cn.caijiajia.lendengine.service.impl.function;

import cn.caijiajia.bankgateway.common.bo.OrderStatusBo;
import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.FeeRate;
import cn.caijiajia.lendengine.bo.LendAmountConfig;
import cn.caijiajia.lendengine.bo.SplitResultBo;
import cn.caijiajia.lendengine.client.delegator.CouponRpc;
import cn.caijiajia.lendengine.configuration.CalcLendCashConfig;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.safetyrpc.CommonOrderQueryInput;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.bgconfplus.BankgatewayConfplusService;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.cache.CacheService;
import cn.caijiajia.lendengine.service.impl.querycard.CardQueryServiceImpl;
import cn.caijiajia.lendengine.service.lightasset.LightAssetCommonService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * LendengineFunctions单元测试
 */
public class LendengineFunctionsTest extends BaseMockTest {

    @InjectMocks
    private LendengineFunctions lendengineFunctions;

    @Mock
    private Configs configs;

    @Mock
    private SafetyRpc safetyRpc;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private DecisionClientService decisionClientService;

    @Mock
    private CardQueryServiceImpl cardQueryService;

    @Mock
    private CardFeignClient cardFeignClient;

    @Mock
    private CouponRpc couponRpc;

    @Mock
    private BankgatewayRpc bankgatewayRpc;

    @Mock
    private CacheService cacheService;

    @Mock
    private LightAssetCommonService lightAssetCommonService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private FundConfigService fundConfigService;

    @Mock
    private LoanWrapperService loanWrapperService;

    @Mock
    private BankgatewayConfplusService bankgatewayConfplusService;

    @Mock
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Before
    public void setUp() {
        // 初始化配置
    }

    @Test
    public void testGetLimitForBosc_Normal() {
        // 准备测试数据
        JSONObject bankCreditLimit = new JSONObject();
        bankCreditLimit.put("creditTimes", 15);
        bankCreditLimit.put("minCreditLimit", 1000000);
        bankCreditLimit.put("maxCreditLimit", 3000000);
        when(configs.getBankCreditLimit()).thenReturn(bankCreditLimit);

        // 执行测试
        Integer result = lendengineFunctions.getLimitForBosc(100000);

        // 验证结果
        assertNotNull(result);
        assertEquals(Integer.valueOf(1500000), result);
    }

    @Test
    public void testGetLimitForBosc_ExceedsMax() {
        // 准备测试数据
        JSONObject bankCreditLimit = new JSONObject();
        bankCreditLimit.put("creditTimes", 15);
        bankCreditLimit.put("minCreditLimit", 1000000);
        bankCreditLimit.put("maxCreditLimit", 3000000);
        when(configs.getBankCreditLimit()).thenReturn(bankCreditLimit);

        // 执行测试
        Integer result = lendengineFunctions.getLimitForBosc(300000);

        // 验证结果
        assertEquals(Integer.valueOf(3000000), result);
    }

    @Test
    public void testIsErrorBank_ValidBank() {
        // 准备测试数据
        when(configs.getMappingBank()).thenReturn(new HashMap<>());

        // 执行测试
        boolean result = lendengineFunctions.isErrorBank("FENGJR_HEAVY", "test_product");

        // 验证结果
        assertFalse(result);
    }

    @Test
    public void testIsErrorBank_InvalidBank() {
        // 准备测试数据
        when(configs.getMappingBank()).thenReturn(new HashMap<>());

        // 执行测试
        boolean result = lendengineFunctions.isErrorBank("INVALID_BANK", "test_product");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testGetCurrentAccountType_Success() {
        // 准备测试数据
        DecisionRouteResp resp = new DecisionRouteResp();
        resp.setRouteResult("HEAVY_ASSET");
        when(decisionClientService.doRouteWithPathInfo(any(DecisionRouteReq.class))).thenReturn(resp);

        // 执行测试
        UserAccTypeCode result = lendengineFunctions.getCurrentAccountType("test_uid", "CASH");

        // 验证结果
        assertEquals("HEAVY_ASSET", result.getCaption());
    }

    @Test
    public void testGetCurrentAccountType_NullResponse() {
        // 准备测试数据
        when(decisionClientService.doRouteWithPathInfo(any(DecisionRouteReq.class))).thenReturn(null);

        // 执行测试
        UserAccTypeCode result = lendengineFunctions.getCurrentAccountType("test_uid", "CASH");

        // 验证结果
        assertEquals("HEAVY_ASSET",  result.getCaption());
    }

    @Test
    public void testIsTTCredited_True() {
        // 准备测试数据
        DecisionRouteResp resp = new DecisionRouteResp();
        resp.setRouteResult("true");
        when(decisionClientService.doRouteWithPathInfo(any(DecisionRouteReq.class))).thenReturn(resp);

        // 执行测试
        boolean result = lendengineFunctions.isTTCredited("test_uid");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testGetFeeRateAndDiscountFromLoan_Success() {
        // 准备测试数据
        Account account = new Account();
        account.setLimit(100000);
        account.setAvailableLimit(50000);
        List<FeeRate> feeRateList = new ArrayList<>();
        FeeRate feeRate = new FeeRate();
        feeRate.setStage(3);
        feeRate.setFeeRate(0.15F);
        feeRate.setDiscountRate(0.1F);
        feeRateList.add(feeRate);
        account.setFeeRateInfoList(feeRateList);

        when(lightAssetCommonService.calcLightAssetActualAccTypeV2(anyString(), anyString())).thenReturn("CASH");
        when(safetyRpc.getAccount(anyString(), anyString())).thenReturn(account);

        // 执行测试
        Map<String, Object> result = lendengineFunctions.getFeeRateAndDiscountFromLoan(
                "test_uid", BizTypeCode.CASH, 3, "TEST_BANK", "TEST_PRODUCT");

        // 验证结果
        assertNotNull(result);
        assertTrue(result.containsKey("feeRate"));
        assertTrue(result.containsKey("discountRate"));
    }

    @Test
    public void testIsAllStageOrderFailed_AllFailed() {
        // 准备测试数据
        List<OrderStatusBo> orderStatusList = new ArrayList<>();
        OrderStatusBo status1 = new OrderStatusBo();
        status1.setHbStatus("FAILED");
        OrderStatusBo status2 = new OrderStatusBo();
        status2.setHbStatus("FAILED");
        orderStatusList.add(status1);
        orderStatusList.add(status2);

        when(bankgatewayRpc.queryOrderStatus(anyString())).thenReturn(orderStatusList);

        // 执行测试
        boolean result = lendengineFunctions.isAllStageOrderFailed("test_order");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testIsAllStageOrderFailed_NotAllFailed() {
        // 准备测试数据
        List<OrderStatusBo> orderStatusList = new ArrayList<>();
        OrderStatusBo status1 = new OrderStatusBo();
        status1.setHbStatus("SUCCESS");
        OrderStatusBo status2 = new OrderStatusBo();
        status2.setHbStatus("FAILED");
        orderStatusList.add(status1);
        orderStatusList.add(status2);

        when(bankgatewayRpc.queryOrderStatus(anyString())).thenReturn(orderStatusList);

        // 执行测试
        boolean result = lendengineFunctions.isAllStageOrderFailed("test_order");

        // 验证结果
        assertFalse(result);
    }

    @Test
    public void testIsChannelCredited_Success() {
        // 准备测试数据
        CreditInfoMsg creditInfoMsg = new CreditInfoMsg();
        creditInfoMsg.setCreditStatus(CreditStatusEnum.SUCCESS.toString());
        when(bankGatewayProxyService.queryCreditInfo(any(CreditInfoDto.class))).thenReturn(creditInfoMsg);

        // 执行测试
        boolean result = lendengineFunctions.isChannelCredited("test_uid", BankEnum.FENGJR_HEAVY, "test_asset");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testCheckLendAmount_ValidAmount() {
        // 准备测试数据
        LendAmountConfig lendAmountConfig = new LendAmountConfig();
        when(configs.getLendAmountConfig()).thenReturn(lendAmountConfig);
        when(configs.getConfSwitch()).thenReturn(0);

        // 执行测试 - 应该不抛异常
        lendengineFunctions.checkLendAmount("TEST_BANK", "TEST_PRODUCT", 100000, null);

        // 如果没有异常,测试通过
        assertTrue(true);
    }

    @Test(expected = CjjClientException.class)
    public void testCheckLendAmount_InvalidAmount_RoundBai() {
        // 准备测试数据
        LendAmountConfig lendAmountConfig = new LendAmountConfig();
        lendAmountConfig.setRoundBaiList(Lists.newArrayList("TEST_PRODUCT"));
        lendAmountConfig.setRoundBaiErrorMsg("金额必须是1000的整数倍");
        when(configs.getLendAmountConfig()).thenReturn(lendAmountConfig);
        when(configs.getConfSwitch()).thenReturn(0);

        // 执行测试 - 应该抛异常
        lendengineFunctions.checkLendAmount("TEST_BANK", "TEST_PRODUCT", 100500, null);
    }

    @Test
    public void testSafeGetActualAccount_Success() {
        // 准备测试数据
        Account account = new Account();
        account.setUid("test_uid");
        account.setAvailableLimit(null);
        when(safetyRpc.getAccount(anyString(), anyString())).thenReturn(account);

        // 执行测试
        Account result = lendengineFunctions.safeGetActualAccount("test_uid", "CASH");

        // 验证结果
        assertNotNull(result);
        assertEquals(Integer.valueOf(0), result.getAvailableLimit());
    }

    @Test(expected = CjjClientException.class)
    public void testSafeGetActualAccount_AccountMiss() {
        // 准备测试数据
        when(safetyRpc.getAccount(anyString(), anyString())).thenReturn(null);

        // 执行测试 - 应该抛异常
        lendengineFunctions.safeGetActualAccount("test_uid", "CASH");
    }

    @Test
    public void testCalcActualAccType_ApiLight() {
        // 执行测试
        String result = lendengineFunctions.calcActualAccType("test_uid", "API_LIGHT", "TEST_BANK", "TEST_PRODUCT");

        // 验证结果
        assertEquals("API_LIGHT", result);
    }

    @Test
    public void testCalcActualAccType_EcomPay() {
        // 执行测试
        String result = lendengineFunctions.calcActualAccType("test_uid", "ECOM_PAY", "TEST_BANK", "TEST_PRODUCT");

        // 验证结果
        assertEquals("FUN_PAY", result);
    }

    @Test
    public void testCalcRewardAmount_Success() {
        // 准备测试数据
        CalcLendCashConfig calcConfig = new CalcLendCashConfig("0.1111", 100000);
        when(configs.getCalcRewardAmountConfig()).thenReturn(calcConfig);

        // 执行测试
        Integer result = lendengineFunctions.calcRewardAmount(
                new BigDecimal("0.20"), 10000, new BigDecimal("0.15"));

        // 验证结果
        assertNotNull(result);
        assertTrue(result > 0);
        assertTrue(result <= 100000);
    }

    @Test
    public void testGetUserAvailableCoupons_Success() {
        // 准备测试数据
        List<CouponVo> coupons = new ArrayList<>();
        CouponVo coupon = new CouponVo();
        coupon.setCouponId("test_coupon");
        coupon.setType(CouponType.INTEREST.name());
        coupons.add(coupon);
        when(couponRpc.internalGetUserAvailableCoupons(anyString(), anyString())).thenReturn(coupons);

        // 执行测试
        List<CouponVo> result = lendengineFunctions.getUserAvailableCoupons("test_uid", "INTEREST");

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testIsFirstLend_True() {
        // 准备测试数据
        when(configs.getFirstLendOptimize()).thenReturn(1);
        when(safetyRpc.queryOrderCount(any(CommonOrderQueryInput.class))).thenReturn(0L);

        // 执行测试
        Boolean result = lendengineFunctions.isFirstLend("test_uid");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testIsFirstLend_False() {
        // 准备测试数据
        when(configs.getFirstLendOptimize()).thenReturn(1);
        when(safetyRpc.queryOrderCount(any(CommonOrderQueryInput.class))).thenReturn(1L);

        // 执行测试
        Boolean result = lendengineFunctions.isFirstLend("test_uid");

        // 验证结果
        assertFalse(result);
    }

    @Test
    public void testIsCanUseHeavyAsset_True() {
        // 准备测试数据
        DecisionRouteResp resp = new DecisionRouteResp();
        resp.setRouteResult("true");
        when(decisionClientService.doRouteWithPathInfo(any(DecisionRouteReq.class))).thenReturn(resp);

        // 执行测试
        boolean result = lendengineFunctions.isCanUseHeavyAsset("test_uid");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testIsCashType_Cash() {
        // 执行测试
        boolean result = lendengineFunctions.isCashType("CASH");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testIsCashType_BalanceTransfer() {
        // 执行测试
        boolean result = lendengineFunctions.isCashType("BALANCE_TRANSFER");

        // 验证结果
        assertFalse(result);
    }

    @Test
    public void testGetSplitResultBo_FromCache() {
        // 准备测试数据
        SplitResultBo splitResultBo = new SplitResultBo();
        splitResultBo.setToken("test_token");
        when(cacheService.get(anyString())).thenReturn("{\"token\":\"test_token\"}");

        // 执行测试
        SplitResultBo result = lendengineFunctions.getSplitResultBo("test_token");

        // 验证结果
        assertNotNull(result);
    }

    @Test
    public void testGenerateOrderNo_Success() {
        // Mock依赖
        cn.caijiajia.lendengine.service.sequence.LeSequenceService leSequenceService = mock(cn.caijiajia.lendengine.service.sequence.LeSequenceService.class);
        when(leSequenceService.generateOrderNo(anyString())).thenReturn("TEST_ORDER_NO");

        // 注入mock对象
        org.springframework.test.util.ReflectionTestUtils.setField(lendengineFunctions, "leSequenceService", leSequenceService);

        // 执行测试
        String result = lendengineFunctions.generateOrderNo("CASH");

        // 验证结果
        assertNotNull(result);
    }

    @Test
    public void testNormalizeBizType_LargeLoan() {
        // 执行测试
        String result = lendengineFunctions.normalizeBizType("LARGE_LOAN");

        // 验证结果
        assertEquals("CASH", result);
    }

    @Test
    public void testNormalizeBizType_Other() {
        // 执行测试
        String result = lendengineFunctions.normalizeBizType("BALANCE_TRANSFER");

        // 验证结果
        assertEquals("BALANCE_TRANSFER", result);
    }

    @Test
    public void testIsEnjoyPay_True() {
        // 执行测试
        boolean result = lendengineFunctions.isEnjoyPay("ENJOY_PAY");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testIsEnjoyPay_FlashPay() {
        // 执行测试
        boolean result = lendengineFunctions.isEnjoyPay("FLASH_PAY");

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testGetActualAccount_Success() {
        // 准备测试数据
        Account account = new Account();
        account.setAvailableLimit(null);
        when(safetyRpc.getAccount(anyString(), anyString())).thenReturn(account);

        // 执行测试
        Account result = lendengineFunctions.getActualAccount("test_uid", "CASH");

        // 验证结果
        assertNotNull(result);
        assertEquals(Integer.valueOf(0), result.getAvailableLimit());
    }

    @Test
    public void testGetActualAccount_Null() {
        // 准备测试数据
        when(safetyRpc.getAccount(anyString(), anyString())).thenReturn(null);

        // 执行测试
        Account result = lendengineFunctions.getActualAccount("test_uid", "CASH");

        // 验证结果
        assertNull(result);
    }

    @Test
    public void testGetActualAccounts_Success() {
        // 准备测试数据
        List<Account> accounts = new ArrayList<>();
        Account account = new Account();
        account.setAvailableLimit(null);
        accounts.add(account);
        when(safetyRpc.getAccounts(anyString(), anyList())).thenReturn(accounts);

        // 执行测试
        List<Account> result = lendengineFunctions.getActualAccounts("test_uid", Lists.newArrayList("CASH"));

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Integer.valueOf(0), result.get(0).getAvailableLimit());
    }

    @Test
    public void testCalcBizType_TrafficTransfer() {
        // 执行测试
        String result = lendengineFunctions.calcBizType("TRAFFIC_TRANSFER");

        // 验证结果
        assertEquals("BALANCE_TRANSFER", result);
    }

    @Test
    public void testCalcBizType_TtCash() {
        // 执行测试
        String result = lendengineFunctions.calcBizType("TT_CASH");

        // 验证结果
        assertEquals("CASH", result);
    }
}
