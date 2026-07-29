package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.bankgateway.common.bo.FirstLoanQuestion;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.req.GetFirstLoanQuestionReq;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.AssetBankBo;
import cn.caijiajia.lendengine.bo.CardDom;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.client.delegator.CouponDelegator;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.MaxLendAmountConfig;
import cn.caijiajia.lendengine.configuration.MinLendAmountConfig;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendAccountTypeCode;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.constant.StageOrderStatus;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.loancore.loanproxy.AccountIntegrationAdaptService;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.dto.BankSelectedResult;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FunctionService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitInput;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitOutput;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitService;
import cn.caijiajia.lendengine.service.bgconfplus.BankgatewayConfplusService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.bo.*;
import cn.caijiajia.lendengine.service.lend.v4.service.LendBizBlockService;
import cn.caijiajia.lendengine.service.networkproxy.NetworkProxyService;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeReq;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeResp;
import cn.caijiajia.lendengine.service.querycard.CardQueryOutput;
import cn.caijiajia.lendengine.service.querycard.ICardQueryService;
import cn.caijiajia.lendengine.service.route.IRouteService;
import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;
import cn.caijiajia.lendengine.service.route.bo.SeamlessRouteInput;
import cn.caijiajia.lendengine.service.stage.IStageService;
import cn.caijiajia.lendengine.service.stage.StageDom;
import cn.caijiajia.lendengine.service.stage.StageOutput;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AbstractCommonLendResolver单元测试
 */
public class AbstractCommonLendResolverTest extends BaseMockTest {

    @Mock
    private CouponDelegator couponRpc;

    @Mock
    private IAvailableLimitService availableLimitService;

    @Mock
    private BankgatewayConfplusService bankgatewayConfplusService;

    @Mock
    private FunctionService functionService;

    @Mock
    private AccountIntegrationAdaptService accountIntegrationAdaptService;

    @Mock
    private NetworkProxyService networkProxyService;

    @Mock
    private ProductConfigProvider productConfigProvider;

    @Mock
    private FacadeFundConfigClient facadeFundConfigClient;

    @Mock
    private LendBizBlockService lendBizBlockService;

    @Mock
    private LoanMapService loanMapService;

    @Mock
    private SafetyRpc safetyRpc;

    @Mock
    private IRouteService routeService;

    @Mock
    private Configs configs;

    @Mock
    private LendengineFunctions lendengineFunctions;

    @Mock
    protected ICardQueryService cardQueryService;

    @Mock
    private IStageService stageService;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private FundConfigService fundConfigService;

    @Mock
    private ModelMapper modelMapper;

    private AbstractCommonLendResolver resolver;

    @Before
    public void setUp() {
        // 创建AbstractCommonLendResolver的匿名实现类用于测试
        resolver = new AbstractCommonLendResolver() {
            @Override
            protected cn.caijiajia.lendengine.constant.BizTypeCode getBizType(String bizType) {
                return BizTypeCode.CASH;
            }
        };

        // 使用反射注入Mock对象
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "couponRpc", couponRpc);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "availableLimitService", availableLimitService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "bankgatewayConfplusService", bankgatewayConfplusService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "functionService", functionService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "accountIntegrationAdaptService", accountIntegrationAdaptService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "networkProxyService", networkProxyService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "productConfigProvider", productConfigProvider);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "facadeFundConfigClient", facadeFundConfigClient);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "lendBizBlockService", lendBizBlockService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "loanMapService", loanMapService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "safetyRpc", safetyRpc);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "routeService", routeService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "configs", configs);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "lendengineFunctions", lendengineFunctions);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "cardQueryService", cardQueryService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "stageService", stageService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "bankGatewayProxyService", bankGatewayProxyService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "fundConfigService", fundConfigService);
        org.springframework.test.util.ReflectionTestUtils.setField(resolver, "functions", lendengineFunctions);
    }

    @Test
    public void testGetUserLendData_Success_LightAsset() {
        // 准备测试数据
        UserLendDataInput input = new UserLendDataInput();
        input.setUid("test_uid");
        input.setBizType(BizTypeCode.CASH);
        input.setLendSource("APP");
        input.setFirstLend(false);

        AssetBankBo assetBankBo = new AssetBankBo();
        assetBankBo.setAssetBank("TEST_BANK");
        assetBankBo.setAssetProductId("TEST_PRODUCT");
        assetBankBo.setBlocked(false);

        AvailableLimitOutput availableLimitOutput = new AvailableLimitOutput();
        availableLimitOutput.setAvailableLimit(100000);
        availableLimitOutput.setAssetAvailableLimit(100000);

        StageOutput stageOutput = new StageOutput();
        stageOutput.setStageList(Lists.newArrayList(new StageDom()));

        when(functionService.getProductFormTagPlatform(anyString(), anyString())).thenReturn("TEST_PRODUCT");
        when(routeService.seamlessRoute(any(SeamlessRouteInput.class))).thenReturn(assetBankBo);
        when(lendengineFunctions.calcActualAccType(anyString(), anyString(), anyString(), anyString())).thenReturn("API_LIGHT");
        when(availableLimitService.calcAvailableLimit(any(AvailableLimitInput.class))).thenReturn(availableLimitOutput);
        when(lendengineFunctions.getLendPurpose(anyString())).thenReturn(Lists.newArrayList());
        when(stageService.calcStageList(any())).thenReturn(stageOutput);
        when(configs.getQuestionPageAnnouncement()).thenReturn(new HashMap<>());

        // 执行测试
        UserLendData result = resolver.getUserLendData(input);

        // 验证结果
        assertNotNull(result);
        assertEquals("TEST_BANK", result.getAssetBank());
        assertEquals("TEST_PRODUCT", result.getAssetProductId());
        assertEquals(LendAccountTypeCode.TT_CREDITED, result.getLendAccType());
        assertEquals(100000, result.getAvailableLimit().intValue());
        assertFalse(result.isBlocked());
    }

    @Test
    public void testGetUserLendData_Success_HeavyAsset() {
        // 准备测试数据
        UserLendDataInput input = new UserLendDataInput();
        input.setUid("test_uid");
        input.setBizType(BizTypeCode.CASH);
        input.setLendSource("APP");
        input.setFirstLend(false);

        Account account = new Account();
        account.setUid("test_uid");
        account.setAvailableLimit(100000);

        AvailableLimitOutput availableLimitOutput = new AvailableLimitOutput();
        availableLimitOutput.setAvailableLimit(100000);
        availableLimitOutput.setAssetAvailableLimit(100000);

        StageOutput stageOutput = new StageOutput();
        stageOutput.setStageList(Lists.newArrayList(new StageDom()));

        when(functionService.getProductFormTagPlatform(anyString(), anyString())).thenReturn("TEST_PRODUCT");
        when(routeService.seamlessRoute(any(SeamlessRouteInput.class))).thenReturn(null);
        when(safetyRpc.getAccount(anyString(), anyString())).thenReturn(account);
        when(lendengineFunctions.calcActualAccType(anyString(), anyString(), isNull(), isNull())).thenReturn("CASH");
        when(availableLimitService.calcAvailableLimit(any(AvailableLimitInput.class))).thenReturn(availableLimitOutput);
        when(lendengineFunctions.getLendPurpose(isNull())).thenReturn(Lists.newArrayList());
        when(stageService.calcStageList(any())).thenReturn(stageOutput);

        // 执行测试
        UserLendData result = resolver.getUserLendData(input);

        // 验证结果
        assertNotNull(result);
        assertEquals(LendAccountTypeCode.BT, result.getLendAccType());
        assertEquals(100000, result.getAvailableLimit().intValue());
        assertFalse(result.isBlocked());
    }

    @Test(expected = CjjClientException.class)
    public void testGetUserLendData_Blocked() {
        // 准备测试数据
        UserLendDataInput input = new UserLendDataInput();
        input.setUid("test_uid");
        input.setBizType(BizTypeCode.CASH);
        input.setLendSource("APP");

        AssetBankBo assetBankBo = new AssetBankBo();
        assetBankBo.setAssetBank("TEST_BANK");
        assetBankBo.setAssetProductId("TEST_PRODUCT");
        assetBankBo.setBlocked(true);

        when(functionService.getProductFormTagPlatform(anyString(), anyString())).thenReturn("TEST_PRODUCT");
        when(routeService.seamlessRoute(any(SeamlessRouteInput.class))).thenReturn(assetBankBo);

        // 执行测试 - 应该抛异常
        resolver.getUserLendData(input);
    }

    @Test
    public void testGetUserCardData_Success() {
        // 准备测试数据
        UserCardDataInput input = new UserCardDataInput();
        input.setUid("test_uid");
        input.setBizType(BizTypeCode.CASH);
        input.setLendSource("APP");
        input.setAssetBank("TEST_BANK");
        input.setAssetProductId("TEST_PRODUCT");

        CardQueryOutput cardQueryOutput = new CardQueryOutput();
        cardQueryOutput.setCreditCards(Lists.newArrayList(new CardDom()));
        cardQueryOutput.setDebitCards(Lists.newArrayList(new CardDom()));

        when(cardQueryService.getBTCardList(any())).thenReturn(cardQueryOutput);

        // 执行测试
        UserCardData result = resolver.getUserCardData(input);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getCreditCardList().size());
        assertEquals(1, result.getDebitCardList().size());
    }

    @Test
    public void testGetUserCardData_NullOutput() {
        // 准备测试数据
        UserCardDataInput input = new UserCardDataInput();
        input.setUid("test_uid");
        input.setBizType(BizTypeCode.CASH);
        input.setLendSource("APP");

        when(cardQueryService.getBTCardList(any())).thenReturn(null);

        // 执行测试
        UserCardData result = resolver.getUserCardData(input);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.getCreditCardList().isEmpty());
        assertTrue(result.getDebitCardList().isEmpty());
    }

    @Test
    public void testSubmitLendApply_Success() {
        // 准备测试数据
        LendApplyInput input = new LendApplyInput();
        input.setUid("test_uid");
        input.setLendAmount(10000);
        input.setStage(3);
        input.setBizType(BizTypeCode.CASH);
        input.setAssetBank("TEST_BANK");
        input.setAssetProductId("TEST_PRODUCT");
        input.setLendCardId("card123");
        input.setRepayCardId("repay123");
        input.setBizSerial("biz123");
        input.setAccountType("CASH");
        input.setLendSource("APP");

        UserInfo userInfo = new UserInfo();
        userInfo.setMobile("13800138000");

        Account account = new Account();
        account.setLimit(100000);

        CardBo lendCard = new CardBo();
        CardBo repayCard = new CardBo();

        NetworkProxyCodeResp networkProxyCodeResp = new NetworkProxyCodeResp();

        when(lendengineFunctions.calcActualAccType(anyString(), anyString(), anyString(), anyString())).thenReturn("CASH");
        when(lendengineFunctions.calcBizType(anyString())).thenReturn("CASH");
        when(safetyRpc.getUserFromUserLoan(anyString(), any())).thenReturn(userInfo);
        when(safetyRpc.getCoupon(anyString())).thenReturn(null);
        when(safetyRpc.getCardByCardId(anyString())).thenReturn(lendCard);
        when(safetyRpc.getAccount(anyString(), anyString())).thenReturn(account);
        when(configs.getConfSwitch()).thenReturn(0);
        when(configs.getMinLendAmountConfig()).thenReturn(new MinLendAmountConfig());
        when(networkProxyService.fetchProxyCode(any(NetworkProxyCodeReq.class))).thenReturn(networkProxyCodeResp);
        when(lendBizBlockService.bizBlockForLendSubmit(any())).thenReturn(new cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit());

        // 执行测试
        LendApplyResult result = resolver.submitLendApply(input);

        // 验证结果
        assertNotNull(result);
        assertEquals("TEST_BANK", result.getAssetBank());
        assertEquals("TEST_PRODUCT", result.getAssetProductId());
        assertEquals("13800138000", result.getVcodeMobile());
    }

    @Test(expected = CjjClientException.class)
    public void testSubmitLendApply_MissingParams() {
        // 准备测试数据 - 缺少必要参数
        LendApplyInput input = new LendApplyInput();
        input.setUid("test_uid");
        // 缺少 lendAmount

        // 执行测试 - 应该抛异常
        resolver.submitLendApply(input);
    }

    @Test(expected = CjjClientException.class)
    public void testSubmitLendApply_AmountTooSmall() {
        // 准备测试数据
        LendApplyInput input = new LendApplyInput();
        input.setUid("test_uid");
        input.setLendAmount(100); // 金额太小
        input.setStage(3);
        input.setBizType(BizTypeCode.CASH);
        input.setAssetBank("TEST_BANK");
        input.setAssetProductId("TEST_PRODUCT");
        input.setLendCardId("card123");
        input.setRepayCardId("repay123");
        input.setBizSerial("biz123");
        input.setAccountType("CASH");

        UserInfo userInfo = new UserInfo();
        Account account = new Account();

        when(lendengineFunctions.calcActualAccType(anyString(), anyString(), anyString(), anyString())).thenReturn("CASH");
        when(lendengineFunctions.calcBizType(anyString())).thenReturn("CASH");
        when(safetyRpc.getUserFromUserLoan(anyString(), any())).thenReturn(userInfo);
        when(safetyRpc.getAccount(anyString(), anyString())).thenReturn(account);
        when(configs.getConfSwitch()).thenReturn(0);

        MinLendAmountConfig minConfig = new MinLendAmountConfig();
        when(configs.getMinLendAmountConfig()).thenReturn(minConfig);

        // Mock getMinLendAmountByAssetBank 返回较大值
        when(bankgatewayConfplusService.getMinLendAmount(any(), anyInt())).thenReturn(100000);

        // 执行测试 - 应该抛异常
        resolver.submitLendApply(input);
    }

    @Test
    public void testCheckStageAndLimitForCoupon_ValidCoupon() throws Exception {
        // 准备测试数据
        String couponId = "coupon123";
        Integer stage = 3;
        Integer lendAmount = 100000;

        CouponVo couponVo = new CouponVo();
        couponVo.setUseConditions("[{\"maxLoan\":200,\"minLoan\":50,\"maxStages\":6,\"minStages\":1}]");

        when(couponRpc.getCouponDetails(anyString())).thenReturn(couponVo);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = AbstractCommonLendResolver.class.getDeclaredMethod(
                "checkStageAndLimitForCoupon", String.class, Integer.class, Integer.class);
        method.setAccessible(true);

        // 执行测试 - 应该不抛异常
        method.invoke(resolver, couponId, stage, lendAmount);

        // 如果没有异常,测试通过
        assertTrue(true);
    }

    @Test(expected = Exception.class)
    public void testCheckStageAndLimitForCoupon_InvalidAmount() throws Throwable {
        // 准备测试数据
        String couponId = "coupon123";
        Integer stage = 3;
        Integer lendAmount = 30000000; // 超过限制

        CouponVo couponVo = new CouponVo();
        couponVo.setUseConditions("[{\"maxLoan\":200,\"minLoan\":50,\"maxStages\":6,\"minStages\":1}]");

        when(couponRpc.getCouponDetails(anyString())).thenReturn(couponVo);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = AbstractCommonLendResolver.class.getDeclaredMethod(
                "checkStageAndLimitForCoupon", String.class, Integer.class, Integer.class);
        method.setAccessible(true);

        try {
            // 执行测试 - 应该抛异常
            method.invoke(resolver, couponId, stage, lendAmount);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw e.getCause();
        }
    }



    @Test
    public void testCheckAvailableAmount_Sufficient() throws Exception {
        // 准备测试数据
        String uid = "test_uid";
        Integer availableLimit = 100000;
        String assetBank = "TEST_BANK";
        String assetProductId = "TEST_PRODUCT";

        when(fundConfigService.getLendConfig(anyString(), anyString())).thenReturn(null);
        when(configs.getConfSwitch()).thenReturn(0);

        MinLendAmountConfig minConfig = new MinLendAmountConfig();
        when(configs.getMinLendAmountConfig()).thenReturn(minConfig);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = AbstractCommonLendResolver.class.getDeclaredMethod(
                "checkAvailableAmount", String.class, Integer.class, String.class, String.class);
        method.setAccessible(true);

        // 执行测试
        String result = (String) method.invoke(resolver, uid, availableLimit, assetBank, assetProductId);

        // 验证结果 - 额度充足,不返回错误信息
        assertNull(result);
    }

    @Test
    public void testCheckAvailableAmount_Insufficient() throws Exception {
        // 准备测试数据
        String uid = "test_uid";
        Integer availableLimit = 0;
        String assetBank = "TEST_BANK";
        String assetProductId = "TEST_PRODUCT";

        List<OrdersInfo> orders = new ArrayList<>();
        OrdersInfo order = new OrdersInfo();
        order.setLendStatus(StageOrderStatus.LENDING.toString());
        orders.add(order);

        when(fundConfigService.getLendConfig(anyString(), anyString())).thenReturn(null);
        when(configs.getConfSwitch()).thenReturn(0);
        when(safetyRpc.getOrders(anyString(), anyList(), anyBoolean())).thenReturn(orders);

        MinLendAmountConfig minConfig = new MinLendAmountConfig();
        minConfig.setLendingTips("当前额度不足");
        when(configs.getMinLendAmountConfig()).thenReturn(minConfig);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = AbstractCommonLendResolver.class.getDeclaredMethod(
                "checkAvailableAmount", String.class, Integer.class, String.class, String.class);
        method.setAccessible(true);

        // 执行测试
        String result = (String) method.invoke(resolver, uid, availableLimit, assetBank, assetProductId);

        // 验证结果 - 额度不足,返回错误信息
        assertNotNull(result);
        assertEquals("当前额度不足", result);
    }

    @Test
    public void testSetAssetBankExtraInfo_WithQuestions() throws Exception {
        // 准备测试数据
        UserLendData userLendData = new UserLendData();
        userLendData.setAssetBank("TEST_BANK");
        userLendData.setAssetProductId("TEST_PRODUCT");

        UserLendDataInput input = new UserLendDataInput();
        input.setUid("test_uid");

        List<FirstLoanQuestion> questions = new ArrayList<>();
        FirstLoanQuestion question = new FirstLoanQuestion();
        question.setName("测试问题");
        questions.add(question);

        CreditAccountResp creditResp = new CreditAccountResp();
        creditResp.setExtraInfo("额外信息");

        when(configs.getLoanQuestionsBanks()).thenReturn(Lists.newArrayList("TEST_PRODUCT"));
        when(bankGatewayProxyService.getFirstLoanQuestions(any(GetFirstLoanQuestionReq.class))).thenReturn(questions);
        when(bankGatewayProxyService.getCreditAccountInfo(any(CreditAccountReq.class))).thenReturn(creditResp);
        when(configs.getQuestionPageAnnouncement()).thenReturn(new HashMap<>());
        when(modelMapper.map(any(), any())).thenReturn(new cn.caijiajia.lendengine.common.bo.LendQuestion());

        // 使用反射调用私有方法
        java.lang.reflect.Method method = AbstractCommonLendResolver.class.getDeclaredMethod(
                "setAssetBankExtraInfo", UserLendData.class, UserLendDataInput.class);
        method.setAccessible(true);

        // 执行测试
        method.invoke(resolver, userLendData, input);

        // 验证结果
        assertNotNull(userLendData.getLoanQuestions());
        assertEquals(1, userLendData.getLoanQuestions().size());
        assertEquals("额外信息", userLendData.getBankLoanPageText());
    }

    @Test
    public void testIsUseDebitCardSpecial_CashType() throws Exception {
        // 准备测试数据
        when(lendengineFunctions.isCashType(anyString())).thenReturn(true);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = AbstractCommonLendResolver.class.getDeclaredMethod(
                "isUseDebitCardSpecial", String.class, String.class, BizTypeCode.class);
        method.setAccessible(true);

        // 执行测试
        boolean result = (boolean) method.invoke(resolver, "TEST_BANK", "TEST_PRODUCT", BizTypeCode.CASH);

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testSetContract_WithConfig() throws Exception {
        // 准备测试数据
        LendApplyResult lendApplyResult = new LendApplyResult();
        String assetBank = "TEST_BANK";
        String assetProductId = "TEST_PRODUCT";

        Map<String, cn.caijiajia.lendengine.configuration.CashShowContractConfig> configMap = new HashMap<>();
        cn.caijiajia.lendengine.configuration.CashShowContractConfig config =
                new cn.caijiajia.lendengine.configuration.CashShowContractConfig();
        config.setNeedSelectContract(false);
        config.setNeedShowBank(false);
        configMap.put(assetProductId, config);

        when(configs.getCashShowContractConfigMap()).thenReturn(configMap);

        // 使用反射调用protected方法
        java.lang.reflect.Method method = AbstractCommonLendResolver.class.getDeclaredMethod(
                "setContract", LendApplyResult.class, String.class, String.class);
        method.setAccessible(true);

        // 执行测试
        method.invoke(resolver, lendApplyResult, assetBank, assetProductId);

    }

    @Test
    public void testBuildLendRouteInput_Success() throws Exception {
        // 准备测试数据
        LendApplyInput lendInput = new LendApplyInput();
        lendInput.setUid("test_uid");
        lendInput.setBizType(BizTypeCode.CASH);
        lendInput.setLendAmount(100000);
        lendInput.setStage(3);
        lendInput.setLendSource("APP");

        Account account = new Account();
        UserInfo userInfo = new UserInfo();
        CardBo lendCard = new CardBo();

        lendInput.setAccount(account);
        lendInput.setUserInfo(userInfo);
        lendInput.setLendCard(lendCard);

        // 使用反射调用私有静态方法
        java.lang.reflect.Method method = AbstractCommonLendResolver.class.getDeclaredMethod(
                "buildLendRouteInput", LendApplyInput.class);
        method.setAccessible(true);

        // 执行测试
        LendRouteInput result = (LendRouteInput) method.invoke(null, lendInput);

        // 验证结果
        assertNotNull(result);
        assertEquals("CASH", result.getBusinessType());
        assertEquals(100000, result.getLendAmount().intValue());
        assertEquals(3, result.getStage().intValue());
    }
}
