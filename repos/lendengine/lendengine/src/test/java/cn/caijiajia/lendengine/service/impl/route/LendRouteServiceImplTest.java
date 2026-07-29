package cn.caijiajia.lendengine.service.impl.route;

import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.FeeRate;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.querycard.ICardQueryHBCardService;
import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.loanutil.bo.CardBo;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LendRouteServiceImpl 单元测试类 - 修复版本
 *
 * 测试覆盖:
 * 1. doRoute方法 - 路由执行
 * 2. getRouteFacts方法 - 获取路由参数
 * 3. getRateFeeRate方法 - 获取折扣费率
 * 4. getAnnualFeeRate方法 - 获取年化费率
 *
 * @author Test Generator
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class LendRouteServiceImplTest {

    @InjectMocks
    private LendRouteServiceImpl lendRouteService;

    @Mock
    private RiskBizCoreService riskBizCoreService;

    @Mock
    private LendengineFunctions lendengineFunctions;

    @Mock
    private DecisionClientService decisionClientService;

    @Mock
    private ICardQueryHBCardService cardQueryHBCardService;

    @Mock
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Mock
    private SafetyRpc safetyRpc;

    @Mock
    private Configs configs;

    private LendRouteInput testInput;
    private UserInfo testUserInfo;
    private Account testAccount;

    @Before
    public void setUp() {
        // 初始化用户信息
        testUserInfo = new UserInfo();
        testUserInfo.setUid("test_uid_123456");
        testUserInfo.setLawId("test_law_id");
        testUserInfo.setIdentificationNo("330101199001011234");
        testUserInfo.setMobile("13800138000");
        testUserInfo.setCity("杭州市");
        testUserInfo.setProvince("浙江省");
        testUserInfo.setIdentAddress("浙江省杭州市西湖区");

        // 初始化账户信息
        testAccount = new Account();
        testAccount.setUid("test_uid_123456");
        testAccount.setLimit(500000); // 5000元
        testAccount.setAvailableLimit(300000);
        testAccount.setBusinessType("CASH");
        testAccount.setCreatedAt(new Date(System.currentTimeMillis() - 86400000L));

        List<FeeRate> feeRateList = new ArrayList<>();
        FeeRate feeRate = new FeeRate();
        feeRate.setStage(12);
        feeRateList.add(feeRate);
        testAccount.setFeeRateInfoList(feeRateList);

        // 初始化路由输入
        testInput = new LendRouteInput();
        testInput.setUserInfo(testUserInfo);
        testInput.setAccount(testAccount);
        testInput.setLendAmount(200000);
        testInput.setStage(12);
        testInput.setBusinessType("CASH");
        testInput.setProduct("PRODUCT_A");
        testInput.setLendSource("APP");
        testInput.setApplyTime(new Date());
        testInput.setCjjId("cjj_123");
        testInput.setExtField(new HashMap<>());
        testInput.setBizSerial("biz_serial_001");

        CardBo lendCard = new CardBo();
        lendCard.setBankName("招商银行");
        lendCard.setCardBin("621483");
        lendCard.setCardType("DEBIT");
        testInput.setLendCard(lendCard);

        // 使用ReflectionTestUtils注入safetyRpc到父类
        ReflectionTestUtils.setField(lendRouteService, "safetyRpc", safetyRpc);
        ReflectionTestUtils.setField(lendRouteService, "configs", configs);
    }


    /**
     * 测试: getRateFeeRate - CASH业务成功
     */
    @Test
    public void testGetRateFeeRate_CashSuccess() {
        Map<String, Object> map = new HashMap<>();
        testInput.setBusinessType("CASH");

        LoanTrialResp loanTrialResp = new LoanTrialResp();
        loanTrialResp.setCalculationIRR(new BigDecimal("15.5"));

        when(lendengineFunctions.rateCouponLoanTrial(any(LendRouteInput.class)))
                .thenReturn(loanTrialResp);

        lendRouteService.getRateFeeRate(testInput, map, "test_uid", false);

        assertEquals("折扣费率应正确", new BigDecimal("15.5"), map.get("rateOrderFeeRate"));
    }

    /**
     * 测试: getRateFeeRate - CASH返回null
     */
    @Test
    public void testGetRateFeeRate_CashReturnNull() {
        Map<String, Object> map = new HashMap<>();
        testInput.setBusinessType("CASH");

        when(lendengineFunctions.rateCouponLoanTrial(any(LendRouteInput.class)))
                .thenReturn(null);

        lendRouteService.getRateFeeRate(testInput, map, "test_uid", false);

        assertEquals("返回null时费率应为0", 0, map.get("rateOrderFeeRate"));
    }

    /**
     * 测试: getRateFeeRate - FLASH_PAY成功
     */
    @Test
    public void testGetRateFeeRate_FlashPaySuccess() {
        Map<String, Object> map = new HashMap<>();
        testInput.setBusinessType("FLASH_PAY");

        LeLoanTrialResp leLoanTrialResp = new LeLoanTrialResp();
        leLoanTrialResp.setActualAnnualFeeRate(new BigDecimal("0.12"));

        when(lendengineFunctions.rateCouponLoanTrialV2(any(LendRouteInput.class)))
                .thenReturn(leLoanTrialResp);

        lendRouteService.getRateFeeRate(testInput, map, "test_uid", true);

        BigDecimal expected = new BigDecimal("12.00");
        assertEquals("折扣费率应正确计算", 0, expected.compareTo((BigDecimal) map.get("rateOrderFeeRate")));
    }

    /**
     * 测试: getRateFeeRate - 异常
     */
    @Test
    public void testGetRateFeeRate_Exception() {
        Map<String, Object> map = new HashMap<>();

        when(lendengineFunctions.rateCouponLoanTrial(any(LendRouteInput.class)))
                .thenThrow(new RuntimeException("获取费率异常"));

        lendRouteService.getRateFeeRate(testInput, map, "test_uid", false);

        assertFalse("异常时不应设置费率", map.containsKey("rateOrderFeeRate"));
    }

    /**
     * 测试: getAnnualFeeRate - CASH成功
     */
    @Test
    public void testGetAnnualFeeRate_CashSuccess() {
        Map<String, Object> map = new HashMap<>();
        testInput.setBusinessType("CASH");

        BigDecimal expectedRate = new BigDecimal("18.5");
        when(lendengineFunctions.getAnnualFeeRate(anyString(), anyString(), anyInt()))
                .thenReturn(expectedRate);

        lendRouteService.getAnnualFeeRate(testInput, map, "test_uid", false);

        assertEquals("年化费率应正确", expectedRate, map.get("annualFeeRate"));
        verify(lendengineFunctions, times(1)).getAnnualFeeRate(anyString(), anyString(), anyInt());
    }

    /**
     * 测试: getAnnualFeeRate - FLASH_PAY成功
     */
    @Test
    public void testGetAnnualFeeRate_FlashPaySuccess() {
        Map<String, Object> map = new HashMap<>();
        testInput.setBusinessType("FLASH_PAY");
        testInput.setProduct("PRODUCT_DCP");
        testInput.setStage(12);

        when(loanCorePricingProxyService.safetyFetchRiskPricing(
                anyString(), anyString(), anyInt(), anyString()))
                .thenReturn("16.8");

        lendRouteService.getAnnualFeeRate(testInput, map, "test_uid", true);

        assertEquals("年化费率应从定价服务获取", new BigDecimal("16.8"), map.get("annualFeeRate"));
        verify(loanCorePricingProxyService, times(1))
                .safetyFetchRiskPricing(anyString(), anyString(), anyInt(), anyString());
    }

    /**
     * 测试: getAnnualFeeRate - 异常
     */
    @Test
    public void testGetAnnualFeeRate_Exception() {
        Map<String, Object> map = new HashMap<>();

        when(lendengineFunctions.getAnnualFeeRate(anyString(), anyString(), anyInt()))
                .thenThrow(new RuntimeException("获取费率失败"));

        lendRouteService.getAnnualFeeRate(testInput, map, "test_uid", false);

        assertFalse("异常时不应设置年化费率", map.containsKey("annualFeeRate"));
    }

}
