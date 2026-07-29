package cn.caijiajia.feecalculator.service;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.bo.config.CustomerIncomeConfig;
import cn.caijiajia.feecalculator.common.constant.RepaySceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.configs.FundWorkShopService;
import cn.caijiajia.feecalculator.service.configs.ProductConfigService;
import cn.caijiajia.feecalculator.service.configs.workshop.AccountBillClientProxy;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.OrderInfoEnhanceService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.RepayTrialFactory;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.TnqBillClientV2;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OrderInfoServiceTest {

    @InjectMocks
    private OrderInfoService orderInfoService;

    @Mock
    private TnqBillClientV2 tnqBillClientV2;

    @Mock
    private StmtQueryClient stmtQueryClient;

    @Mock
    private FundConfigsService fundConfigsService;

    @Mock
    private FundWorkShopService fundWorkShopService;

    @Mock
    private AccountBillClientProxy accountBillClientProxy;

    @Mock
    private Configs configs;

    @Mock
    private FeatureHubClient featureHubClient;

    @Mock
    private RepayTrialFactory repayTrialFactory;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private ProductConfigService productConfigService;

    @Mock
    private LoanCoreProxy loanCoreProxy;

    @Mock
    private OrderInfoEnhanceService orderInfoEnhanceService;

    @Mock
    private LogMonitorService logMonitorService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testIsGray_WhenAMCOrder_ShouldReturnTrue() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setWhetherAmc(true);
        List<TrialDeductBo> trialDeducts = new ArrayList<>();

        // When
        boolean result = orderInfoService.isGray(orderInfoBo, trialDeducts);

        // Then
        Assert.assertTrue(result);
    }

    @Test
    public void testIsGray_WhenBankExtConfigExistsAndEmptyGrayList_ShouldReturnTrue() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setWhetherAmc(false);
        orderInfoBo.setAssetId("asset123");
        orderInfoBo.setUid("user123");

        List<TrialDeductBo> trialDeducts = new ArrayList<>();

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig extConfig = new CustomerIncomeConfig.ExtConfig();
        extConfig.setGrayUidList(new ArrayList<>()); // Empty list
        bankExtConfigMap.put("asset123", extConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        boolean result = orderInfoService.isGray(orderInfoBo, trialDeducts);

        // Then
        Assert.assertTrue(result);
    }

    @Test
    public void testIsGray_WhenBankExtConfigExistsAndUidMatch_ShouldReturnTrue() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setWhetherAmc(false);
        orderInfoBo.setAssetId("asset123");
        orderInfoBo.setUid("user123");

        List<TrialDeductBo> trialDeducts = new ArrayList<>();

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig extConfig = new CustomerIncomeConfig.ExtConfig();
        extConfig.setGrayUidList(Lists.newArrayList("user")); // Prefix match
        bankExtConfigMap.put("asset123", extConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        boolean result = orderInfoService.isGray(orderInfoBo, trialDeducts);

        // Then
        Assert.assertTrue(result);
    }

    @Test
    public void testIsGray_WhenBankExtConfigExistsAndUidNotMatch_ShouldReturnFalse() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setWhetherAmc(false);
        orderInfoBo.setAssetId("asset123");
        orderInfoBo.setUid("user123");

        List<TrialDeductBo> trialDeducts = new ArrayList<>();

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig extConfig = new CustomerIncomeConfig.ExtConfig();
        extConfig.setGrayUidList(Lists.newArrayList("admin")); // No prefix match
        bankExtConfigMap.put("asset123", extConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        boolean result = orderInfoService.isGray(orderInfoBo, trialDeducts);

        // Then
        Assert.assertFalse(result);
    }

    // ============ Tests for getIncomeDirection ============

    /**
     * 场景一：扣款方式和还款场景都满足 → 纵向入账
     */
    @Test
    public void testGetIncomeDirection_WhenBothSceneAndDeductTypeMatch_ShouldReturnLongitudinal() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_A");
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        CustomerIncomeConfig.ExtConfig extConfig = new CustomerIncomeConfig.ExtConfig();
        extConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        extConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        incomeConfig.setLongitudinalIncomeByDeduct(extConfig);
        incomeConfig.setBankExtConfigMap(Maps.newHashMap());

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.EARLY_SETTLE, trialDeducts);

        // Then
        Assert.assertEquals("LONGITUDINAL", result);
    }

    /**
     * 场景二：还款场景不匹配 → 横向入账
     */
    @Test
    public void testGetIncomeDirection_WhenSceneNotMatch_ShouldReturnTransverse() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_A");
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        CustomerIncomeConfig.ExtConfig extConfig = new CustomerIncomeConfig.ExtConfig();
        // 只配置了EARLY_SETTLE，但传入的是DUE_REPAY
        extConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        extConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        incomeConfig.setLongitudinalIncomeByDeduct(extConfig);
        incomeConfig.setBankExtConfigMap(Maps.newHashMap());

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.DUE_REPAY, trialDeducts);

        // Then
        Assert.assertEquals("TRANSVERSE", result);
    }

    /**
     * 场景三：扣款方式不匹配 → 横向入账
     */
    @Test
    public void testGetIncomeDirection_WhenDeductTypeNotMatch_ShouldReturnTransverse() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        // 扣款方式是type_C，但配置中没有
        trialDeductBo.setDeductType("type_C");
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        CustomerIncomeConfig.ExtConfig extConfig = new CustomerIncomeConfig.ExtConfig();
        extConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        // 只配置了type_A和type_B
        extConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        incomeConfig.setLongitudinalIncomeByDeduct(extConfig);
        incomeConfig.setBankExtConfigMap(Maps.newHashMap());

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.EARLY_SETTLE, trialDeducts);

        // Then
        Assert.assertEquals("TRANSVERSE", result);
    }

    /**
     * 场景四：扣款方式列表为空时，跳过扣款方式检查，只判断还款场景（向后兼容）
     */
    @Test
    public void testGetIncomeDirection_WhenDeductTypesEmpty_ShouldSkipDeductTypeCheck() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("any_type");
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        CustomerIncomeConfig.ExtConfig extConfig = new CustomerIncomeConfig.ExtConfig();
        extConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        // 扣款方式列表为空，应该跳过检查
        extConfig.setDeductTypes(null);
        incomeConfig.setLongitudinalIncomeByDeduct(extConfig);
        incomeConfig.setBankExtConfigMap(Maps.newHashMap());

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.EARLY_SETTLE, trialDeducts);

        // Then
        Assert.assertEquals("LONGITUDINAL", result);
    }

    /**
     * 场景五：还款场景列表为空 → 横向入账
     */
    @Test
    public void testGetIncomeDirection_WhenLongitudinalScenesEmpty_ShouldReturnTransverse() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_A");
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        CustomerIncomeConfig.ExtConfig extConfig = new CustomerIncomeConfig.ExtConfig();
        // 还款场景列表为空
        extConfig.setLongitudinalScenes(null);
        extConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        incomeConfig.setLongitudinalIncomeByDeduct(extConfig);
        incomeConfig.setBankExtConfigMap(Maps.newHashMap());

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.EARLY_SETTLE, trialDeducts);

        // Then
        Assert.assertEquals("TRANSVERSE", result);
    }

    /**
     * 场景六：多个扣款单，至少有一个匹配扣款方式 → 纵向入账
     */
    @Test
    public void testGetIncomeDirection_WhenMultipleDeductsWithOneMatching_ShouldReturnLongitudinal() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");

        TrialDeductBo deduct1 = new TrialDeductBo();
        deduct1.setDeductType("type_C"); // 不匹配

        TrialDeductBo deduct2 = new TrialDeductBo();
        deduct2.setDeductType("type_A"); // 匹配

        List<TrialDeductBo> trialDeducts = Lists.newArrayList(deduct1, deduct2);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        CustomerIncomeConfig.ExtConfig extConfig = new CustomerIncomeConfig.ExtConfig();
        extConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        extConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        incomeConfig.setLongitudinalIncomeByDeduct(extConfig);
        incomeConfig.setBankExtConfigMap(Maps.newHashMap());

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.EARLY_SETTLE, trialDeducts);

        // Then
        Assert.assertEquals("LONGITUDINAL", result);
    }

    /**
     * 场景七：使用资金包维度特定配置（bankExtConfigMap优先级高）
     */
    @Test
    public void testGetIncomeDirection_WhenBankSpecificConfigExists_ShouldUseBankConfig() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_A");
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();

        // 全局默认配置
        CustomerIncomeConfig.ExtConfig defaultConfig = new CustomerIncomeConfig.ExtConfig();
        defaultConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        defaultConfig.setDeductTypes(Lists.newArrayList("type_X"));
        incomeConfig.setLongitudinalIncomeByDeduct(defaultConfig);

        // 资金包特定配置（优先使用）
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig bankConfig = new CustomerIncomeConfig.ExtConfig();
        bankConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        bankConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        bankExtConfigMap.put("asset123", bankConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.EARLY_SETTLE, trialDeducts);

        // Then
        // 应该使用bankConfig，而不是defaultConfig，所以应该是LONGITUDINAL
        Assert.assertEquals("LONGITUDINAL", result);
    }

    // ============ Tests for Specific Order Longitudinal Income (指定订单纵向入账) ============

    /**
     * 场景八：指定订单号走纵向入账（优先级最高）- 使用bankExtConfigMap配置
     * 即使场景和扣款方式不满足，只要订单号在白名单中，也应该返回纵向入账
     */
    @Test
    public void testGetIncomeDirection_WhenOrderNoInLongitudinalList_WithBankExtConfig_ShouldReturnLongitudinal() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");
        orderInfoBo.setOrderNo("ORDER_SPECIAL_001");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_C"); // 不匹配的扣款方式
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig bankConfig = new CustomerIncomeConfig.ExtConfig();
        bankConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE)); // 配置了提前结清
        bankConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B")); // 不包含type_C
        // 指定订单号列表（新功能：用于修数场景）
        bankConfig.setLongitudinalOrderNoList(Lists.newArrayList("ORDER_SPECIAL_001", "ORDER_SPECIAL_002"));
        bankExtConfigMap.put("asset123", bankConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When - 传入DUE_REPAY（到期还款），与配置的EARLY_SETTLE不匹配
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.DUE_REPAY, trialDeducts);

        // Then - 由于订单号在白名单中，应该返回纵向入账（优先级最高）
        Assert.assertEquals("LONGITUDINAL", result);
    }

    /**
     * 场景九：指定订单号走纵向入账（优先级最高）- 使用全局配置
     * 当订单的assetId没有特定配置时，使用全局的longitudinalIncomeByDeduct配置
     */
    @Test
    public void testGetIncomeDirection_WhenOrderNoInLongitudinalList_WithGlobalConfig_ShouldReturnLongitudinal() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset456"); // 没有特定配置的assetId
        orderInfoBo.setOrderNo("ORDER_SPECIAL_003");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_X"); // 不匹配的扣款方式
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        // 全局配置
        CustomerIncomeConfig.ExtConfig globalConfig = new CustomerIncomeConfig.ExtConfig();
        globalConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.OVERDUE_REPAY));
        globalConfig.setDeductTypes(Lists.newArrayList("type_A"));
        // 指定订单号列表
        globalConfig.setLongitudinalOrderNoList(Lists.newArrayList("ORDER_SPECIAL_003", "ORDER_SPECIAL_004"));
        incomeConfig.setLongitudinalIncomeByDeduct(globalConfig);
        incomeConfig.setBankExtConfigMap(Maps.newHashMap()); // 空的bankExtConfigMap

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When - 传入EARLY_SETTLE，与配置的OVERDUE_REPAY不匹配
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.EARLY_SETTLE, trialDeducts);

        // Then - 由于订单号在白名单中，应该返回纵向入账
        Assert.assertEquals("LONGITUDINAL", result);
    }

    /**
     * 场景十：订单号不在指定列表中，场景和扣款方式也不满足 → 横向入账
     */
    @Test
    public void testGetIncomeDirection_WhenOrderNoNotInList_AndConditionsNotMatch_ShouldReturnTransverse() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");
        orderInfoBo.setOrderNo("ORDER_NORMAL_001"); // 不在白名单中

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_C"); // 不匹配的扣款方式
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig bankConfig = new CustomerIncomeConfig.ExtConfig();
        bankConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        bankConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        bankConfig.setLongitudinalOrderNoList(Lists.newArrayList("ORDER_SPECIAL_001", "ORDER_SPECIAL_002"));
        bankExtConfigMap.put("asset123", bankConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When - 传入DUE_REPAY，场景不匹配，扣款方式不匹配，订单号也不在白名单
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.DUE_REPAY, trialDeducts);

        // Then - 应该返回横向入账
        Assert.assertEquals("TRANSVERSE", result);
    }

    /**
     * 场景十一：订单号在白名单中，即使其他条件都满足，也应该优先返回纵向入账
     * 验证指定订单号的优先级是最高的
     */
    @Test
    public void testGetIncomeDirection_WhenOrderNoInList_EvenIfOtherConditionsMatch_ShouldStillReturnLongitudinal() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");
        orderInfoBo.setOrderNo("ORDER_SPECIAL_005");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_A"); // 匹配的扣款方式
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig bankConfig = new CustomerIncomeConfig.ExtConfig();
        bankConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        bankConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        bankConfig.setLongitudinalOrderNoList(Lists.newArrayList("ORDER_SPECIAL_005"));
        bankExtConfigMap.put("asset123", bankConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When - 场景和扣款方式都匹配
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.EARLY_SETTLE, trialDeducts);

        // Then - 应该返回纵向入账（虽然其他条件也满足，但主要是因为订单号在白名单）
        Assert.assertEquals("LONGITUDINAL", result);
    }

    /**
     * 场景十二：longitudinalOrderNoList为null或空列表时，不影响原有逻辑
     */
    @Test
    public void testGetIncomeDirection_WhenOrderNoListIsEmpty_ShouldFollowNormalLogic() {
        // Given
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("asset123");
        orderInfoBo.setOrderNo("ORDER_ANY_001");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_A");
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig bankConfig = new CustomerIncomeConfig.ExtConfig();
        bankConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        bankConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        bankConfig.setLongitudinalOrderNoList(null); // 订单号列表为null
        bankExtConfigMap.put("asset123", bankConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When - 场景和扣款方式都匹配
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.EARLY_SETTLE, trialDeducts);

        // Then - 应该按照原有逻辑返回纵向入账（因为场景和扣款方式匹配）
        Assert.assertEquals("LONGITUDINAL", result);
    }

    /**
     * 场景十三：指定订单纵向入账 - 用于修数场景
     * 模拟真实的修数场景：某个订单需要特殊处理，走纵向入账
     */
    @Test
    public void testGetIncomeDirection_DataFixScenario_WithSpecificOrderNo() {
        // Given - 模拟修数场景
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId("zx_bank_001"); // 振兴银行
        orderInfoBo.setOrderNo("ZX20241217001"); // 需要修数的订单号

        TrialDeductBo deduct1 = new TrialDeductBo();
        deduct1.setDeductType("CUSTOMER_DEDUCT"); // 客账扣款
        TrialDeductBo deduct2 = new TrialDeductBo();
        deduct2.setDeductType("FUND_DEDUCT"); // 资方扣款
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(deduct1, deduct2);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig zxBankConfig = new CustomerIncomeConfig.ExtConfig();
        zxBankConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.OVERDUE_REPAY)); // 配置逾期场景
        zxBankConfig.setDeductTypes(Lists.newArrayList("FUND_DEDUCT"));
        // 修数场景：指定需要纵向入账的订单号
        zxBankConfig.setLongitudinalOrderNoList(Lists.newArrayList("ZX20241217001", "ZX20241217002", "ZX20241217003"));
        bankExtConfigMap.put("zx_bank_001", zxBankConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When - 传入正常还款场景（不是配置的逾期场景）
        String result = orderInfoService.getIncomeDirection(orderInfoBo, RepaySceneEnum.DUE_REPAY, trialDeducts);

        // Then - 由于订单号在修数白名单中，无论场景如何，都应该返回纵向入账
        Assert.assertEquals("LONGITUDINAL", result);
    }

    /**
     * 场景十四：指定订单纵向入账 - 多订单混合场景
     * 部分订单在白名单，部分不在，验证各自返回正确的入账方向
     */
    @Test
    public void testGetIncomeDirection_MixedOrdersScenario() {
        // 准备两个订单：一个在白名单，一个不在

        // 订单1：在白名单中
        OrderInfoBo order1 = new OrderInfoBo();
        order1.setAssetId("asset123");
        order1.setOrderNo("ORDER_WHITE_001");

        // 订单2：不在白名单中
        OrderInfoBo order2 = new OrderInfoBo();
        order2.setAssetId("asset123");
        order2.setOrderNo("ORDER_NORMAL_002");

        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setDeductType("type_C"); // 不匹配的扣款方式
        List<TrialDeductBo> trialDeducts = Lists.newArrayList(trialDeductBo);

        CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = Maps.newHashMap();
        CustomerIncomeConfig.ExtConfig bankConfig = new CustomerIncomeConfig.ExtConfig();
        bankConfig.setLongitudinalScenes(Lists.newArrayList(RepaySceneEnum.EARLY_SETTLE));
        bankConfig.setDeductTypes(Lists.newArrayList("type_A", "type_B"));
        bankConfig.setLongitudinalOrderNoList(Lists.newArrayList("ORDER_WHITE_001"));
        bankExtConfigMap.put("asset123", bankConfig);
        incomeConfig.setBankExtConfigMap(bankExtConfigMap);

        when(configs.getIncomeConfig()).thenReturn(incomeConfig);

        // When & Then - 订单1在白名单中，应该返回纵向入账
        String result1 = orderInfoService.getIncomeDirection(order1, RepaySceneEnum.DUE_REPAY, trialDeducts);
        Assert.assertEquals("LONGITUDINAL", result1);

        // When & Then - 订单2不在白名单中，且场景和扣款方式都不匹配，应该返回横向入账
        String result2 = orderInfoService.getIncomeDirection(order2, RepaySceneEnum.DUE_REPAY, trialDeducts);
        Assert.assertEquals("TRANSVERSE", result2);
    }

}