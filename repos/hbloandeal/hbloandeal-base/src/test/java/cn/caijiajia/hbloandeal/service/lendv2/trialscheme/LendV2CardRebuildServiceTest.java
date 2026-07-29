package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;


import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.customercenter.base.bo.CardBindRelationBo;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.hbloandeal.bo.TrialSchemeCardBuildParamBo;
import cn.caijiajia.hbloandeal.bo.card.CardNoTrailConfig;
import cn.caijiajia.hbloandeal.bo.card.OneKeyBindGuideBo;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.bo.configs.UserCardListConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.configuration.UserCardMsgConfig;
import cn.caijiajia.hbloandeal.lend.resp.CardInfoResp;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.card.QuerySupportCardList;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * LendV2CardRebuildService 单元测试
 * 重点测试 filterDefaultCardId 和 sortCardList 相关逻辑
 *
 * @author hh～～
 * @date 2024-11-25
 */
public class LendV2CardRebuildServiceTest extends BaseMockTest {

    @InjectMocks
    private LendV2CardRebuildService lendV2CardRebuildService;

    @Mock
    private LendV2CardService lendV2CardService;

    @Mock
    private CustomerCardFeignClient customerCardFeignClient;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private QuerySupportCardList querySupportCard;

    @Mock
    private LendSchemeConfigs lendSchemeConfigs;

    @Mock
    private Configs configs;

    @Mock
    private SwitchConfigService switchConfigService;

    @Before
    public void setUp() {
        super.init();
    }

    // ========== Mock 数据构建辅助方法 ==========

    /**
     * 构建通用的 Mock 配置
     * 包括配置服务、开关服务等基础设置
     */
    private void setupBasicMocks() throws Exception {
        // Mock: LendSchemeConfigs - 卡列表不试算配置
        CardNoTrailConfig cardNoTrailConfig = new CardNoTrailConfig();
        cardNoTrailConfig.setExchangeCardNoTrail(true);
        when(lendSchemeConfigs.getCardNoTrailConfig()).thenReturn(cardNoTrailConfig);

        // Mock: Configs - 页面配置
        LendV2PageBo lendV2PageBo = toObject("mockData/lendV2PageBo.json", LendV2PageBo.class);
        Map<String, LendV2PageBo> pageConfigMap = new HashMap<>();
        pageConfigMap.put("BALANCE_TRANSFER", lendV2PageBo);
        when(configs.getLendV2PageConfig()).thenReturn(pageConfigMap);

        // Mock: Configs - 银行 Logo 配置
        Map<String, Map<String, String>> bankPictureUrls = new HashMap<>();
        Map<String, String> icbcMap = new HashMap<>();
        icbcMap.put("DEBIT", "https://example.com/icbc.png");
        bankPictureUrls.put("工商银行", icbcMap);

        Map<String, String> ccbMap = new HashMap<>();
        ccbMap.put("DEBIT", "https://example.com/ccb.png");
        bankPictureUrls.put("建设银行", ccbMap);

        Map<String, String> abcMap = new HashMap<>();
        abcMap.put("DEBIT", "https://example.com/abc.png");
        bankPictureUrls.put("农业银行", abcMap);

        bankPictureUrls.put("default", Collections.singletonMap("default", "https://example.com/default.png"));
        when(configs.getBankPictureUrls()).thenReturn(bankPictureUrls);

        // Mock: Configs - 查询支持银行超时时间
        when(configs.getQuerySupportBankTimeOut()).thenReturn(300);

        // Mock: Configs - UserCardMsgConfig (用于卡过滤提示信息)
        UserCardMsgConfig userCardMsgConfig = UserCardMsgConfig.builder()
                .debitCardMsg("该卡不支持")
                .creditCardMsg("信用卡不支持")
                .build();
        when(configs.getUserCardMsgConfig()).thenReturn(userCardMsgConfig);

        // Mock: Configs - UserCardListConfig (用于卡列表配置)
        UserCardListConfig userCardListConfig = UserCardListConfig.builder()
                .unSupportDebitCardMsg("还呗不支持该银行")
                .build();
        when(configs.getUserCardListConfig()).thenReturn(userCardListConfig);

        // Mock: LendV2CardService - 一键绑卡引导
        OneKeyBindGuideBo oneKeyBindGuide = toObject("mockData/oneKeyBindGuide.json", OneKeyBindGuideBo.class);
        when(lendV2CardService.oneKeyBindGuideText(any())).thenReturn(oneKeyBindGuide);

        // Mock: SwitchConfigService - 灰度开关
        when(switchConfigService.trialSchemeOptimizeMainSwitch(any(), any())).thenReturn(false);
    }

    /**
     * Mock 客户中心返回的卡列表
     */
    private void mockCardBindRelationList(List<CardBindRelationBo> cardList) {
        ResponseData<List<CardBindRelationBo>> responseData = new ResponseData<>(200, "成功", cardList);
        when(customerCardFeignClient.queryCardBindRelation(any())).thenReturn(responseData);
    }

    /**
     * Mock 资方支持的银行列表
     */
    private void mockAssetSupportBank() {
        QuerySupportBankResp resp = toObject("mockData/assetSupportBankResp.json", QuerySupportBankResp.class);
        when(bankGatewayProxyService.querySupportBank(any())).thenReturn(resp);
    }

    /**
     * Mock 平台支持的银行列表
     *
     * 注意：不能直接 mock querySupportCard.get()，因为它会触发 ThreadLocal 的初始化
     * 解决方案：使用 doAnswer() 来避免方法被实际调用
     */
    private void mockPlatformSupportCardList() {
        // 先准备数据
        List<String> supportCardList = toList("mockData/supportCardList.json", String.class);

        // Mock void 方法
        doNothing().when(querySupportCard).initialize();
        doNothing().when(querySupportCard).clear();

        // 使用 doAnswer 替代 doReturn，完全控制方法行为
        doAnswer(invocation -> supportCardList)
                .when(querySupportCard)
                .get(any());
    }

    /**
     * Mock 平台支持的银行列表为空
     */
    private void mockPlatformSupportCardListEmpty() {
        // Mock void 方法
        doNothing().when(querySupportCard).initialize();
        doNothing().when(querySupportCard).clear();

        // 使用 doAnswer 替代 doReturn
        doAnswer(invocation -> Collections.emptyList())
                .when(querySupportCard)
                .get(any());
    }

    /**
     * Mock 默认卡信息
     */
    private void mockDefaultCardInfo() {
        CardInfoResp.CardInfo defaultCardInfo = toObject("mockData/defaultCardInfo.json",
                CardInfoResp.CardInfo.class);
        when(lendV2CardService.getDefaultCardInfo(any(), any(), any())).thenReturn(defaultCardInfo);
    }

    /**
     * Mock LendV2CardService 的二类户过滤方法（void 方法，不做任何处理）
     */
    private void mockHandleFilterCardByHengine() {
        doNothing().when(lendV2CardService).handleFilterCardByHengine(
                any(), any(), any(), any(), any(), any());
    }

    // ========== filterDefaultCardId 测试用例 ==========

    /**
     * 测试场景1：外部传入的 cardId 存在且可用，应该选择外部传入的卡
     */
    @Test
    public void testFilterDefaultCardId_withInputCardId() throws Exception {
        // 准备测试数据
        String cardListJson = toJsonString("mockData/cardInfoList.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });
        TrialSchemeCardBuildParamBo cardBuildParam = toObject("mockData/cardBuildParam_withInputCard.json",
                TrialSchemeCardBuildParamBo.class);

        // 执行私有方法
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("filterDefaultCardId",
                List.class, TrialSchemeCardBuildParamBo.class);
        method.setAccessible(true);
        String result = (String) method.invoke(lendV2CardRebuildService, cardInfoList, cardBuildParam);

        // 验证结果：应该选择外部传入的 cardId
        Assert.assertEquals("card_001", result);
    }

    /**
     * 测试场景2：外部未传入 cardId，存在资方默认卡且可用，应该选择资方默认卡
     */
    @Test
    public void testFilterDefaultCardId_withAssetDefaultCard() throws Exception {
        // 准备测试数据（cardInfoList 中 card_002 已标记为 assetDefault=true）
        String cardListJson = toJsonString("mockData/cardInfoList_withAssetDefault.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });
        TrialSchemeCardBuildParamBo cardBuildParam = toObject("mockData/cardBuildParam_noInputCard.json",
                TrialSchemeCardBuildParamBo.class);

        // 执行私有方法
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("filterDefaultCardId",
                List.class, TrialSchemeCardBuildParamBo.class);
        method.setAccessible(true);
        String result = (String) method.invoke(lendV2CardRebuildService, cardInfoList, cardBuildParam);

        // 验证结果：应该选择资方默认卡
        Assert.assertEquals("card_002", result);
    }

    /**
     * 测试场景3：不存在外部传入卡和资方默认卡，存在还呗默认卡且可用，应该选择还呗默认卡
     */
    @Test
    public void testFilterDefaultCardId_withHbDefaultCard() throws Exception {
        // 准备测试数据（cardInfoList 中 card_003 已标记为 hbDefaultCard=true）
        String cardListJson = toJsonString("mockData/cardInfoList_withHbDefault.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });
        TrialSchemeCardBuildParamBo cardBuildParam = toObject("mockData/cardBuildParam_noInputCard.json",
                TrialSchemeCardBuildParamBo.class);

        // 执行私有方法
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("filterDefaultCardId",
                List.class, TrialSchemeCardBuildParamBo.class);
        method.setAccessible(true);
        String result = (String) method.invoke(lendV2CardRebuildService, cardInfoList, cardBuildParam);

        // 验证结果：应该选择还呗默认卡
        Assert.assertEquals("card_003", result);
    }

    /**
     * 测试场景4：不存在任何默认卡，应该选择更新时间最近的可用卡
     */
    @Test
    public void testFilterDefaultCardId_withLatestCard() throws Exception {
        // 准备测试数据（cardInfoList 中 card_004 的 updatedAt 最新）
        String cardListJson = toJsonString("mockData/cardInfoList.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });
        TrialSchemeCardBuildParamBo cardBuildParam = toObject("mockData/cardBuildParam_noInputCard.json",
                TrialSchemeCardBuildParamBo.class);

        // 执行私有方法
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("filterDefaultCardId",
                List.class, TrialSchemeCardBuildParamBo.class);
        method.setAccessible(true);
        String result = (String) method.invoke(lendV2CardRebuildService, cardInfoList, cardBuildParam);

        // 验证结果：应该选择更新时间最近的可用卡（card_004）
        Assert.assertEquals("card_004", result);
    }

    /**
     * 测试场景5：外部传入的 cardId 不可用，应该降级到资方默认卡
     */
    @Test
    public void testFilterDefaultCardId_inputCardUnavailable() throws Exception {
        // 准备测试数据（card_005 不可用，card_002 为资方默认卡）
        String cardListJson = toJsonString("mockData/cardInfoList_withAssetDefault.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });
        TrialSchemeCardBuildParamBo cardBuildParam = toObject("mockData/cardBuildParam_withUnavailableInputCard.json",
                TrialSchemeCardBuildParamBo.class);

        // 执行私有方法
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("filterDefaultCardId",
                List.class, TrialSchemeCardBuildParamBo.class);
        method.setAccessible(true);
        String result = (String) method.invoke(lendV2CardRebuildService, cardInfoList, cardBuildParam);

        // 验证结果：外部传入的卡不可用，应该降级到资方默认卡
        Assert.assertEquals("card_002", result);
    }

    /**
     * 测试场景6：卡列表为空，方法应该返回 null
     */
    @Test
    public void testFilterDefaultCardId_emptyCardList() throws Exception {
        // 准备测试数据
        List<CardInfoResp.CardInfo> cardInfoList = new ArrayList<>();
        TrialSchemeCardBuildParamBo cardBuildParam = toObject("mockData/cardBuildParam_noInputCard.json",
                TrialSchemeCardBuildParamBo.class);

        // 执行私有方法
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("filterDefaultCardId",
                List.class, TrialSchemeCardBuildParamBo.class);
        method.setAccessible(true);
        String result = (String) method.invoke(lendV2CardRebuildService, cardInfoList, cardBuildParam);

        // 验证结果：应该返回 null
        Assert.assertNull(result);
    }

    /**
     * 测试场景7：所有卡都不可用，应该返回 null
     */
    @Test
    public void testFilterDefaultCardId_allCardsUnavailable() throws Exception {
        // 准备测试数据（所有卡都标记为不可用）
        String cardListJson = toJsonString("mockData/cardInfoList_allUnavailable.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });
        TrialSchemeCardBuildParamBo cardBuildParam = toObject("mockData/cardBuildParam_noInputCard.json",
                TrialSchemeCardBuildParamBo.class);

        // 执行私有方法
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("filterDefaultCardId",
                List.class, TrialSchemeCardBuildParamBo.class);
        method.setAccessible(true);
        String result = (String) method.invoke(lendV2CardRebuildService, cardInfoList, cardBuildParam);

        // 验证结果：应该返回 null
        Assert.assertNull(result);
    }

    /**
     * 测试场景8：优先使用 lendCardId，repayCardId 作为备选
     */
    @Test
    public void testFilterDefaultCardId_lendCardIdPriority() throws Exception {
        // 准备测试数据（lendCardId 和 repayCardId 都传入，但 lendCardId 优先）
        String cardListJson = toJsonString("mockData/cardInfoList.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });
        TrialSchemeCardBuildParamBo cardBuildParam = toObject("mockData/cardBuildParam_withBothInputCard.json",
                TrialSchemeCardBuildParamBo.class);

        // 执行私有方法
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("filterDefaultCardId",
                List.class, TrialSchemeCardBuildParamBo.class);
        method.setAccessible(true);
        String result = (String) method.invoke(lendV2CardRebuildService, cardInfoList, cardBuildParam);

        // 验证结果：应该优先选择 lendCardId
        Assert.assertEquals("card_001", result);
    }

    // ========== sortCardList 测试用例 ==========

    /**
     * 测试场景1：默认卡应该排在最前面
     */
    @Test
    public void testSortCardList_defaultCardFirst() throws Exception {
        // 准备测试数据
        String cardListJson = toJsonString("mockData/cardInfoList_forSort.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });

        // 执行私有方法（card_003 为默认卡）
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("sortCardList",
                List.class, String.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<CardInfoResp.CardInfo> sortedList = (List<CardInfoResp.CardInfo>) method.invoke(
                lendV2CardRebuildService, cardInfoList, "card_003");

        // 验证结果：默认卡应该排在第一位
        Assert.assertEquals("card_003", sortedList.get(0).getCardId());
    }

    /**
     * 测试场景2：可用卡应该排在不可用卡前面
     */
    @Test
    public void testSortCardList_availableCardFirst() throws Exception {
        // 准备测试数据（无默认卡，有可用和不可用卡）
        String cardListJson = toJsonString("mockData/cardInfoList_forSort.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });

        // 执行私有方法（无默认卡）
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("sortCardList",
                List.class, String.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<CardInfoResp.CardInfo> sortedList = (List<CardInfoResp.CardInfo>) method.invoke(
                lendV2CardRebuildService, cardInfoList, null);

        // 验证结果：可用卡应该在不可用卡之前
        // 前3张应该都是可用卡
        Assert.assertTrue(sortedList.get(0).getAvailable());
        Assert.assertTrue(sortedList.get(1).getAvailable());
        Assert.assertTrue(sortedList.get(2).getAvailable());
        // 后2张应该是不可用卡
        Assert.assertFalse(sortedList.get(3).getAvailable());
        Assert.assertFalse(sortedList.get(4).getAvailable());
    }

    /**
     * 测试场景3：同为可用卡时，按更新时间倒序排序
     */
    @Test
    public void testSortCardList_byUpdatedTimeDesc() throws Exception {
        // 准备测试数据（无默认卡，都是可用卡）
        String cardListJson = toJsonString("mockData/cardInfoList.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });

        // 执行私有方法（无默认卡）
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("sortCardList",
                List.class, String.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<CardInfoResp.CardInfo> sortedList = (List<CardInfoResp.CardInfo>) method.invoke(
                lendV2CardRebuildService, cardInfoList, null);

        // 验证结果：更新时间最晚的在前面
        // card_004 的 updatedAt 最新（1700130000000），应该排在第一位
        Assert.assertEquals("card_004", sortedList.get(0).getCardId());
        // card_003 次之（1700120000000）
        Assert.assertEquals("card_003", sortedList.get(1).getCardId());
        // card_002 再次之（1700110000000）
        Assert.assertEquals("card_002", sortedList.get(2).getCardId());
        // card_001 最早（1700100000000）
        Assert.assertEquals("card_001", sortedList.get(3).getCardId());
    }

    /**
     * 测试场景4：综合测试（默认卡 + 可用性 + 更新时间）
     */
    @Test
    public void testSortCardList_comprehensive() throws Exception {
        // 准备测试数据
        String cardListJson = toJsonString("mockData/cardInfoList_forSort.json");
        List<CardInfoResp.CardInfo> cardInfoList = JSON.parseObject(cardListJson,
                new TypeReference<List<CardInfoResp.CardInfo>>() {
                });

        // 执行私有方法（card_002 为默认卡）
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("sortCardList",
                List.class, String.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<CardInfoResp.CardInfo> sortedList = (List<CardInfoResp.CardInfo>) method.invoke(
                lendV2CardRebuildService, cardInfoList, "card_002");

        // 验证结果：
        // 1. card_002 是默认卡，应该排第一位
        Assert.assertEquals("card_002", sortedList.get(0).getCardId());

        // 2-3. 剩余可用卡按更新时间倒序（card_003 > card_001）
        Assert.assertEquals("card_003", sortedList.get(1).getCardId());
        Assert.assertEquals("card_001", sortedList.get(2).getCardId());

        // 4-5. 不可用卡排在最后，按更新时间倒序（card_005 > card_004）
        Assert.assertEquals("card_005", sortedList.get(3).getCardId());
        Assert.assertEquals("card_004", sortedList.get(4).getCardId());
    }

    /**
     * 测试场景5：卡列表为空，方法应该正常退出
     */
    @Test
    public void testSortCardList_emptyList() throws Exception {
        // 准备测试数据
        List<CardInfoResp.CardInfo> cardInfoList = new ArrayList<>();

        // 执行私有方法
        Method method = LendV2CardRebuildService.class.getDeclaredMethod("sortCardList",
                List.class, String.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<CardInfoResp.CardInfo> sortedList = (List<CardInfoResp.CardInfo>) method.invoke(
                lendV2CardRebuildService, cardInfoList, "card_001");

        // 验证结果：返回的列表应该还是空的，不抛异常
        Assert.assertTrue(sortedList.isEmpty());
    }

    // ========== obtainHeavyLendCardList 测试用例 ==========

    /**
     * 测试场景1：正常流程 - 有多张卡，选择资方默认卡
     * <p>
     * 测试完整的 obtainHeavyLendCardList 流程：
     * 1. 从客户中心获取卡列表
     * 2. 对象转换
     * 3. 资方支持卡过滤
     * 4. 平台支持卡过滤
     * 5. 二类户卡过滤
     * 6. 排序
     * 7. 组装返回
     */
    @Test
    public void testObtainHeavyLendCardList_normalFlow() throws Exception {
        // 1. 准备测试数据
        TrialSchemeCardBuildParamBo cardBuildParam = toObject(
                "mockData/cardBuildParam_heavyAsset.json",
                TrialSchemeCardBuildParamBo.class);

        List<CardBindRelationBo> cardBindRelationList = toList(
                "mockData/cardBindRelationList.json",
                CardBindRelationBo.class);

        // 2. 设置所有必要的 Mock
        setupBasicMocks();
        mockCardBindRelationList(cardBindRelationList);
        mockAssetSupportBank();
        mockPlatformSupportCardList();
        mockHandleFilterCardByHengine();
        mockDefaultCardInfo();

        // 3. 执行方法
        LendV2CardService.LendAndRepayCardDto result =
                lendV2CardRebuildService.obtainHeavyLendCardList(cardBuildParam);

        // 4. 验证结果
        Assert.assertNotNull("返回结果不应为空", result);
        Assert.assertNotNull("借款卡信息不应为空", result.getLendCardDto());
        Assert.assertEquals("借款卡ID应该是card_002", "card_002", result.getLendCardId());
        Assert.assertEquals("还款卡ID应该是card_002", "card_002", result.getRepayCardId());


        // 验证 Mock 方法被正确调用
        verify(customerCardFeignClient, times(1)).queryCardBindRelation(any());
        verify(bankGatewayProxyService, times(1)).querySupportBank(any());
        verify(querySupportCard, times(1)).get(any());
        verify(lendV2CardService, times(1)).handleFilterCardByHengine(
                any(), any(), any(), any(), any(), any());
    }

    /**
     * 测试场景2：卡列表为空
     * <p>
     * 当用户没有任何银行卡时，应该返回引导添加卡的响应
     */
    @Test
    public void testObtainHeavyLendCardList_emptyCardList() throws Exception {
        // 1. 准备测试数据
        TrialSchemeCardBuildParamBo cardBuildParam = toObject(
                "mockData/cardBuildParam_heavyAsset.json",
                TrialSchemeCardBuildParamBo.class);

        // 2. Mock: customerCardFeignClient 返回空列表
        setupBasicMocks();
        mockCardBindRelationList(Collections.emptyList());

        // 3. 执行方法
        LendV2CardService.LendAndRepayCardDto result =
                lendV2CardRebuildService.obtainHeavyLendCardList(cardBuildParam);

        // 4. 验证结果：应该调用 dealCardEmpty 方法处理
        Assert.assertNotNull("返回结果不应为空", result);
        Assert.assertNotNull("借款卡信息不应为空", result.getLendCardDto());
        Assert.assertEquals("操作类型应该是ADD",
                "ADD", result.getLendCardDto().getLendCardInfo().getOperateType());
        Assert.assertFalse("默认卡应该不可用",
                result.getLendCardDto().getLendCardInfo().getAvailable());
        Assert.assertNull("卡列表应该为空",
                result.getLendCardDto().getLendCardList());

        // 验证只调用了 customerCardFeignClient，其他服务未被调用（因为提前返回）
        verify(customerCardFeignClient, times(1)).queryCardBindRelation(any());
        verify(bankGatewayProxyService, never()).querySupportBank(any());
        verify(querySupportCard, never()).get(any());
    }

    /**
     * 测试场景3：所有卡都不可用
     * <p>
     * 用户有卡，但经过资方、平台、二类户过滤后，所有卡都不可用
     */
    @Test
    public void testObtainHeavyLendCardList_allCardsUnavailable() throws Exception {
        // 1. 准备测试数据
        TrialSchemeCardBuildParamBo cardBuildParam = toObject(
                "mockData/cardBuildParam_heavyAsset.json",
                TrialSchemeCardBuildParamBo.class);

        List<CardBindRelationBo> cardBindRelationList = toList(
                "mockData/cardBindRelationList.json",
                CardBindRelationBo.class);

        // 2. Mock 资方和平台都不支持这些卡
        // 注意：不调用 setupBasicMocks()，因为我们需要自定义 mock 配置
        // Mock: LendSchemeConfigs - 卡列表不试算配置
        CardNoTrailConfig cardNoTrailConfig = new CardNoTrailConfig();
        cardNoTrailConfig.setExchangeCardNoTrail(true);
        when(lendSchemeConfigs.getCardNoTrailConfig()).thenReturn(cardNoTrailConfig);

        // Mock: Configs - 页面配置
        LendV2PageBo lendV2PageBo = toObject("mockData/lendV2PageBo.json", LendV2PageBo.class);
        Map<String, LendV2PageBo> pageConfigMap = new HashMap<>();
        pageConfigMap.put("BALANCE_TRANSFER", lendV2PageBo);
        when(configs.getLendV2PageConfig()).thenReturn(pageConfigMap);

        // Mock: Configs - 银行 Logo 配置
        Map<String, Map<String, String>> bankPictureUrls = new HashMap<>();
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("default", "https://example.com/default.png");
        bankPictureUrls.put("default", defaultMap);
        when(configs.getBankPictureUrls()).thenReturn(bankPictureUrls);

        // Mock: Configs - 查询支持银行超时时间
        when(configs.getQuerySupportBankTimeOut()).thenReturn(300);

        // Mock: Configs - UserCardMsgConfig (用于卡过滤提示信息)
        UserCardMsgConfig userCardMsgConfig = UserCardMsgConfig.builder()
                .debitCardMsg("该卡不支持")
                .creditCardMsg("信用卡不支持")
                .build();
        when(configs.getUserCardMsgConfig()).thenReturn(userCardMsgConfig);

        // Mock: Configs - UserCardListConfig (用于卡列表配置)
        UserCardListConfig userCardListConfig = UserCardListConfig.builder()
                .unSupportDebitCardMsg("还呗不支持该银行")
                .build();
        when(configs.getUserCardListConfig()).thenReturn(userCardListConfig);

        // Mock: LendV2CardService - 一键绑卡引导
        OneKeyBindGuideBo oneKeyBindGuide = toObject("mockData/oneKeyBindGuide.json", OneKeyBindGuideBo.class);
        when(lendV2CardService.oneKeyBindGuideText(any())).thenReturn(oneKeyBindGuide);

        // Mock: SwitchConfigService - 灰度开关
        when(switchConfigService.trialSchemeOptimizeMainSwitch(any(), any())).thenReturn(false);

        mockCardBindRelationList(cardBindRelationList);

        // Mock 资方不支持任何卡
        QuerySupportBankResp emptyResp = new QuerySupportBankResp();
        emptyResp.setSupportBanks(Collections.emptyList());
        when(bankGatewayProxyService.querySupportBank(any())).thenReturn(emptyResp);

        // Mock 平台支持的银行列表为空
        mockPlatformSupportCardListEmpty();

        mockHandleFilterCardByHengine();

        // Mock 默认卡信息 - 不可用
        CardInfoResp.CardInfo unavailableDefaultCard = new CardInfoResp.CardInfo();
        unavailableDefaultCard.setAvailable(false);
        when(lendV2CardService.getDefaultCardInfo(any(), any(), any())).thenReturn(unavailableDefaultCard);

        // 3. 执行方法
        LendV2CardService.LendAndRepayCardDto result =
                lendV2CardRebuildService.obtainHeavyLendCardList(cardBuildParam);

        // 4. 验证结果
        Assert.assertNotNull("返回结果不应为空", result);
        Assert.assertNotNull("借款卡列表不应为空", result.getLendCardDto().getLendCardList());

        // 验证所有卡都被标记为不可用
        boolean allUnavailable = result.getLendCardDto().getLendCardList().stream()
                .allMatch(card -> !card.getAvailable());
        Assert.assertTrue("所有卡都应该不可用", allUnavailable);

        // 验证 Mock 方法调用
        verify(customerCardFeignClient, times(1)).queryCardBindRelation(any());
        verify(bankGatewayProxyService, times(1)).querySupportBank(any());
        verify(querySupportCard, times(1)).get(any());
    }

    /**
     * 测试场景4：外部传入卡ID，且该卡可用
     * <p>
     * 当外部指定了 lendCardId，且该卡经过过滤后仍可用，应该选择该卡
     */
    @Test
    public void testObtainHeavyLendCardList_withInputCardId() throws Exception {
        // 1. 准备测试数据
        TrialSchemeCardBuildParamBo cardBuildParam = toObject(
                "mockData/cardBuildParam_heavyAsset.json",
                TrialSchemeCardBuildParamBo.class);
        // cardBuildParam 中 lendCardId = "card_002"

        List<CardBindRelationBo> cardBindRelationList = toList(
                "mockData/cardBindRelationList.json",
                CardBindRelationBo.class);

        // 2. 设置 Mock，确保 card_002 可用
        setupBasicMocks();
        mockCardBindRelationList(cardBindRelationList);
        mockAssetSupportBank();
        mockPlatformSupportCardList();
        mockHandleFilterCardByHengine();
        mockDefaultCardInfo();

        // 3. 执行方法
        LendV2CardService.LendAndRepayCardDto result =
                lendV2CardRebuildService.obtainHeavyLendCardList(cardBuildParam);

        // 4. 验证结果：应该选择外部传入的 card_002
        Assert.assertNotNull("返回结果不应为空", result);
        Assert.assertEquals("借款卡ID应该是外部传入的card_002", "card_002", result.getLendCardId());
        Assert.assertEquals("还款卡ID应该与借款卡相同", result.getLendCardId(), result.getRepayCardId());

        // 验证卡列表中 card_002 被标记为选中
        List<CardInfoResp.CardInfo> cardList = result.getLendCardDto().getLendCardList();
        Assert.assertNotNull("卡列表不应为空", cardList);

        CardInfoResp.CardInfo selectedCard = cardList.stream()
                .filter(card -> "card_002".equals(card.getCardId()))
                .findFirst()
                .orElse(null);
        Assert.assertNotNull("应该找到card_002", selectedCard);
        Assert.assertTrue("card_002应该被标记为选中", selectedCard.getSelected());
    }

    /**
     * 测试场景5：排序验证
     * <p>
     * 验证卡列表排序逻辑：默认卡 -> 可用卡 -> 不可用卡
     */
    @Test
    public void testObtainHeavyLendCardList_sortOrder() throws Exception {
        // 1. 准备测试数据 - 使用包含可用和不可用卡的混合列表
        TrialSchemeCardBuildParamBo cardBuildParam = toObject(
                "mockData/cardBuildParam_heavyAsset.json",
                TrialSchemeCardBuildParamBo.class);

        List<CardBindRelationBo> cardBindRelationList = toList(
                "mockData/cardBindRelationList.json",
                CardBindRelationBo.class);

        // 2. Mock：一部分卡可用，一部分不可用
        setupBasicMocks();
        mockCardBindRelationList(cardBindRelationList);

        // Mock 资方只支持部分卡
        QuerySupportBankResp.SupportBank supportBank1 = new QuerySupportBankResp.SupportBank();
        supportBank1.setCardNo("6222022234567891");
        supportBank1.setIsSupport(true);

        QuerySupportBankResp.SupportBank supportBank2 = new QuerySupportBankResp.SupportBank();
        supportBank2.setCardNo("6222021234567890");
        supportBank2.setIsSupport(false);  // 这张卡不被资方支持

        QuerySupportBankResp resp = new QuerySupportBankResp();
        resp.setSupportBanks(Arrays.asList(supportBank1, supportBank2));
        when(bankGatewayProxyService.querySupportBank(any())).thenReturn(resp);

        mockPlatformSupportCardList();
        mockHandleFilterCardByHengine();
        mockDefaultCardInfo();

        // 3. 执行方法
        LendV2CardService.LendAndRepayCardDto result =
                lendV2CardRebuildService.obtainHeavyLendCardList(cardBuildParam);

        // 4. 验证排序结果
        List<CardInfoResp.CardInfo> cardList = result.getLendCardDto().getLendCardList();
        Assert.assertNotNull("卡列表不应为空", cardList);
        Assert.assertFalse("卡列表不应为空", cardList.isEmpty());

        // 第一张卡应该是默认卡
        Assert.assertEquals("第一张卡应该是默认卡", result.getLendCardId(), cardList.get(0).getCardId());

        // 验证可用卡排在不可用卡前面
        int firstUnavailableIndex = -1;
        for (int i = 0; i < cardList.size(); i++) {
            if (!cardList.get(i).getAvailable()) {
                firstUnavailableIndex = i;
                break;
            }
        }

        // 如果存在不可用的卡，验证排序规则
        if (firstUnavailableIndex > 0) {
            // 第一张不可用卡之前的所有卡都应该是可用的
            for (int i = 0; i < firstUnavailableIndex; i++) {
                Assert.assertTrue("第" + i + "张卡应该是可用的",
                        cardList.get(i).getAvailable());
            }
        }
    }

    /**
     * 测试场景6：业务规则验证 - 借还款使用同一张卡
     * <p>
     * 验证 lendCardId 和 repayCardId 始终相同
     */
    @Test
    public void testObtainHeavyLendCardList_sameLendAndRepayCard() throws Exception {
        // 1. 准备测试数据
        TrialSchemeCardBuildParamBo cardBuildParam = toObject(
                "mockData/cardBuildParam_heavyAsset.json",
                TrialSchemeCardBuildParamBo.class);

        List<CardBindRelationBo> cardBindRelationList = toList(
                "mockData/cardBindRelationList.json",
                CardBindRelationBo.class);

        // 2. 设置 Mock
        setupBasicMocks();
        mockCardBindRelationList(cardBindRelationList);
        mockAssetSupportBank();
        mockPlatformSupportCardList();
        mockHandleFilterCardByHengine();
        mockDefaultCardInfo();

        // 3. 执行方法
        LendV2CardService.LendAndRepayCardDto result =
                lendV2CardRebuildService.obtainHeavyLendCardList(cardBuildParam);

        // 4. 验证业务规则：借还款使用同一张卡
        Assert.assertNotNull("返回结果不应为空", result);
        Assert.assertEquals("借款卡ID应该等于还款卡ID",
                result.getLendCardId(), result.getRepayCardId());
    }
}
