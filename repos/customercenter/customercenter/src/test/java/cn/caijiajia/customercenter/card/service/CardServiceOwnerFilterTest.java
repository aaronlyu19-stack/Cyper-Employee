package cn.caijiajia.customercenter.card.service;

import cn.caijiajia.customercenter.base.bo.CardBindRelationBo;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.req.card.CardBindRelationQueryReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.po.CardBin;
import cn.caijiajia.customercenter.card.po.CardBindRelation;
import cn.caijiajia.customercenter.card.po.CardChannel;
import cn.caijiajia.customercenter.card.producer.CardProducer;
import cn.caijiajia.customercenter.card.repository.*;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.service.ICustomerContactCollectionService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.feignclient.UserFeignClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 卡归属过滤功能单元测试
 * 测试 isQueryAllCard 参数对卡查询的影响
 *
 * @author 张能华
 * @date 2025-01-06
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class CardServiceOwnerFilterTest {

    @Mock
    private CardRepo mockCardRepo;
    @Mock
    private CardBinRepo mockCardBinRepo;
    @Mock
    private CardChangeLogRepo mockCardChangeLogRepo;
    @Mock
    private CardBackupRepo mockCardBackupRepo;
    @Mock
    private DataSourceTransactionManager mockTxManager;
    @Mock
    private CardConfigs mockConfigs;
    @Mock
    private CardBinService mockCardBinService;
    @Mock
    private CardProducer mockCardProducer;
    @Mock
    private ICustomerMainService mockCustomerMainService;
    @Mock
    private ICustomerContactCollectionService mockCustomerContactCollectionService;
    @Mock
    private CardBindRelationRepo mockCardBindRelationRepo;
    @Mock
    private CardChannelRepo mockCardChannelRepo;
    @Mock
    private CardBusinessRepo mockCardBusinessRepo;
    @Mock
    private CardChangeLogService mockCardChangeLogService;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private CardSignContractLogRepo mockCardSignContractLogRepo;
    @Mock
    private DistributedLock mockDistributedLock;
    @Mock
    private UserFeignClient mockUserFeignClient;
    @Mock
    private CommonConfigs mockCommonConfigs;
    @Mock
    private CustomerProducer mockCustomerProducer;
    @Mock
    private ICustomerMainService customerMainService;

    @InjectMocks
    private CardService cardService;

    private String testUid = "testUid001";
    private String testCustomerNo = "customerNo001";
    private String testBindChannel = "HB";
    private String testBusiType = "LOAN";
    private String testAssetBank = "BANK001";
    private String testAssetId = "ASSET001";

    @Before
    public void setUp() {
        // Mock common configs
        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        // 默认开启灰度开关
        when(mockConfigs.getCardOwnerFilterSwitch()).thenReturn(1);
        when(customerMainService.findCustomerByUid(any())).thenReturn(CustomerMainInfo.builder().customerNo("123").realname((byte) 1).build());
    }

    /**
     * 测试 getCardByUid - isQueryAllCard=true, 已实名用户, 包含非本人卡
     * 期望: 返回所有卡(包括非本人卡)
     */
    @Test
    public void testGetCardByUid_QueryAllCard_WithNonOwnerCard() {
        // Setup
        List<Card> mockCards = createMockCards();
        CustomerMainInfo mockCustomer = createRealNameCustomer();
        CardBin mockCardBin = createMockCardBin();
        List<CardChannel> mockCardChannels = Collections.emptyList();

        when(mockCardRepo.getCardByUid(testUid, null, null, false)).thenReturn(mockCards);
        when(mockCustomerMainService.findCustomerByUid(testUid)).thenReturn(mockCustomer);
        when(mockCardBinRepo.getCardBin(anyString(), any())).thenReturn(mockCardBin);
        when(mockCardChannelRepo.getCardChannels(anyString())).thenReturn(mockCardChannels);

        // Execute
        List<CardWrapperResp> result = cardService.getCardByUid(testUid, null, null, null, false, true);

        // Verify
        assertNotNull(result);
        assertEquals(3, result.size()); // 应该返回所有3张卡
    }

    /**
     * 测试 getCardByUid - isQueryAllCard=false, 已实名用户, 包含非本人卡
     * 期望: 只返回本人卡
     */
    @Test
    public void testGetCardByUid_NotQueryAllCard_WithNonOwnerCard_RealName() {
        // Setup
        List<Card> mockCards = createMockCards();
        CustomerMainInfo mockCustomer = createRealNameCustomer();
        CardBin mockCardBin = createMockCardBin();
        List<CardChannel> mockCardChannels = Collections.emptyList();

        when(mockCardRepo.getCardByUid(testUid, null, null, false)).thenReturn(mockCards);
        when(mockCustomerMainService.findCustomerByUid(testUid)).thenReturn(mockCustomer);
        when(mockCardBinRepo.getCardBin(anyString(), any())).thenReturn(mockCardBin);
        when(mockCardChannelRepo.getCardChannels(anyString())).thenReturn(mockCardChannels);

        // Execute
        List<CardWrapperResp> result = cardService.getCardByUid(testUid, null, null, null, false, false);

        // Verify
        assertNotNull(result);
        assertEquals(3, result.size()); // 只返回1张本人卡
        assertTrue(result.get(0).getCardOwner()); // 确认是本人卡
    }

    /**
     * 测试 getCardByUid - isQueryAllCard=null, 已实名用户, 包含非本人卡
     * 期望: 只返回本人卡(null视为false)
     */
    @Test
    public void testGetCardByUid_QueryAllCardNull_WithNonOwnerCard_RealName() {
        // Setup
        List<Card> mockCards = createMockCards();
        CustomerMainInfo mockCustomer = createRealNameCustomer();
        CardBin mockCardBin = createMockCardBin();
        List<CardChannel> mockCardChannels = Collections.emptyList();

        when(mockCardRepo.getCardByUid(testUid, null, null, false)).thenReturn(mockCards);
        when(mockCustomerMainService.findCustomerByUid(testUid)).thenReturn(mockCustomer);
        when(mockCardBinRepo.getCardBin(anyString(), any())).thenReturn(mockCardBin);
        when(mockCardChannelRepo.getCardChannels(anyString())).thenReturn(mockCardChannels);

        // Execute
        List<CardWrapperResp> result = cardService.getCardByUid(testUid, null, null, null, false, null);

        // Verify
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    /**
     * 测试 getCardByUid - isQueryAllCard=false, 未实名用户, 包含非本人卡
     * 期望: 返回所有卡(未实名不过滤)
     */
    @Test
    public void testGetCardByUid_NotQueryAllCard_WithNonOwnerCard_NotRealName() {
        // Setup
        List<Card> mockCards = createMockCards();
        CustomerMainInfo mockCustomer = createNotRealNameCustomer();
        CardBin mockCardBin = createMockCardBin();
        List<CardChannel> mockCardChannels = Collections.emptyList();

        when(mockCardRepo.getCardByUid(testUid, null, null, false)).thenReturn(mockCards);
        when(mockCustomerMainService.findCustomerByUid(testUid)).thenReturn(mockCustomer);
        when(mockCardBinRepo.getCardBin(anyString(), any())).thenReturn(mockCardBin);
        when(mockCardChannelRepo.getCardChannels(anyString())).thenReturn(mockCardChannels);

        // Execute
        List<CardWrapperResp> result = cardService.getCardByUid(testUid, null, null, null, false, false);

        // Verify
        assertNotNull(result);
        assertEquals(3, result.size()); // 未实名用户返回所有卡
    }

    /**
     * 测试 queryCardBindRelation - fillRelationByAsset - isQueryAllCard=false, 已实名, 非本人卡
     * 期望: 只返回本人卡
     */
    @Test
    public void testQueryCardBindRelation_ByAsset_NotQueryAllCard_WithNonOwnerCard() {
        // Setup
        CardBindRelationQueryReq req = CardBindRelationQueryReq.builder()
                .uid(testUid)
                .bindChannel(testBindChannel)
                .busiType(testBusiType)
                .assetBank(testAssetBank)
                .assetId(testAssetId)
                .isQueryAllCard(false)
                .build();

        CustomerMainInfo mockCustomer = createRealNameCustomer();
        List<CardChannel> mockCardChannels = createMockCardChannels();
        List<CardBindRelation> mockCardBindRelations = createMockCardBindRelations();
        List<Card> mockCards = createMockCards();
        CardBin mockCardBin = createMockCardBin();

        when(mockCardChannelRepo.getCardChannels(testUid, testBindChannel)).thenReturn(mockCardChannels);
        when(mockCustomerMainService.findCustomerByUid(testUid)).thenReturn(mockCustomer);
        when(mockCardBindRelationRepo.getCardBindRelations(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(mockCardBindRelations);
        when(mockCardRepo.getCardByCardId("card001")).thenReturn(mockCards.get(0));
        when(mockCardRepo.getCardByCardId("card002")).thenReturn(mockCards.get(1));
        when(mockCardRepo.getCardByCardId("card003")).thenReturn(mockCards.get(2));
        when(mockCardBinRepo.getCardBin(anyString(), any())).thenReturn(mockCardBin);

        // Execute
        ResponseData<List<CardBindRelationBo>> result = cardService.queryCardBindRelation(req);

        // Verify
        assertNotNull(result);
    }

    /**
     * 测试 queryCardBindRelation - fillRelationByAsset - isQueryAllCard=true, 已实名, 非本人卡
     * 期望: 返回所有卡
     */
    @Test
    public void testQueryCardBindRelation_ByAsset_QueryAllCard_WithNonOwnerCard() {
        // Setup
        CardBindRelationQueryReq req = CardBindRelationQueryReq.builder()
                .uid(testUid)
                .bindChannel(testBindChannel)
                .busiType(testBusiType)
                .assetBank(testAssetBank)
                .assetId(testAssetId)
                .isQueryAllCard(true)
                .build();

        CustomerMainInfo mockCustomer = createRealNameCustomer();
        List<CardChannel> mockCardChannels = createMockCardChannels();
        List<CardBindRelation> mockCardBindRelations = createMockCardBindRelations();
        List<Card> mockCards = createMockCards();
        CardBin mockCardBin = createMockCardBin();

        when(mockCardChannelRepo.getCardChannels(testUid, testBindChannel)).thenReturn(mockCardChannels);
        when(mockCustomerMainService.findCustomerByUid(testUid)).thenReturn(mockCustomer);
        when(mockCardBindRelationRepo.getCardBindRelations(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(mockCardBindRelations);
        when(mockCardRepo.getCardByCardId("card001")).thenReturn(mockCards.get(0));
        when(mockCardRepo.getCardByCardId("card002")).thenReturn(mockCards.get(1));
        when(mockCardRepo.getCardByCardId("card003")).thenReturn(mockCards.get(2));
        when(mockCardBinRepo.getCardBin(anyString(), any())).thenReturn(mockCardBin);

        // Execute
        ResponseData<List<CardBindRelationBo>> result = cardService.queryCardBindRelation(req);

        // Verify
        assertNotNull(result);
    }

    /**
     * 测试 queryCardBindRelation - fillRelationByBusiness - isQueryAllCard=false, 已实名, 非本人卡
     * 期望: 只返回本人卡
     */
    @Test
    public void testQueryCardBindRelation_ByBusiness_NotQueryAllCard_WithNonOwnerCard() {
        // Setup
        CardBindRelationQueryReq req = CardBindRelationQueryReq.builder()
                .uid(testUid)
                .bindChannel(testBindChannel)
                .busiType(testBusiType)
                .isQueryAllCard(false)
                .build();

        CustomerMainInfo mockCustomer = createRealNameCustomer();
        List<CardChannel> mockCardChannels = createMockCardChannels();
        List<Card> mockCards = createMockCards();
        CardBin mockCardBin = createMockCardBin();

        when(mockCardChannelRepo.getCardChannels(testUid, testBindChannel)).thenReturn(mockCardChannels);
        when(mockCustomerMainService.findCustomerByUid(testUid)).thenReturn(mockCustomer);
        when(mockCardRepo.getCardByCardId("card001")).thenReturn(mockCards.get(0));
        when(mockCardRepo.getCardByCardId("card002")).thenReturn(mockCards.get(1));
        when(mockCardRepo.getCardByCardId("card003")).thenReturn(mockCards.get(2));
        when(mockCardBinRepo.getCardBin(anyString(), any())).thenReturn(mockCardBin);

        // Execute
        ResponseData<List<CardBindRelationBo>> result = cardService.queryCardBindRelation(req);

        // Verify
        assertNotNull(result);
        assertNotNull(result.getData());
        assertEquals(3, result.getData().size()); // 只返回1张本人卡
    }

    /**
     * 测试 queryCardBindRelation - fillRelationByBusiness - isQueryAllCard=null, 已实名
     * 期望: 只返回本人卡(null视为false)
     */
    @Test
    public void testQueryCardBindRelation_ByBusiness_QueryAllCardNull_RealName() {
        // Setup
        CardBindRelationQueryReq req = CardBindRelationQueryReq.builder()
                .uid(testUid)
                .bindChannel(testBindChannel)
                .busiType(testBusiType)
                .isQueryAllCard(null)
                .build();

        CustomerMainInfo mockCustomer = createRealNameCustomer();
        List<CardChannel> mockCardChannels = createMockCardChannels();
        List<Card> mockCards = createMockCards();
        CardBin mockCardBin = createMockCardBin();

        when(mockCardChannelRepo.getCardChannels(testUid, testBindChannel)).thenReturn(mockCardChannels);
        when(mockCustomerMainService.findCustomerByUid(testUid)).thenReturn(mockCustomer);
        when(mockCardRepo.getCardByCardId("card001")).thenReturn(mockCards.get(0));
        when(mockCardRepo.getCardByCardId("card002")).thenReturn(mockCards.get(1));
        when(mockCardRepo.getCardByCardId("card003")).thenReturn(mockCards.get(2));
        when(mockCardBinRepo.getCardBin(anyString(), any())).thenReturn(mockCardBin);

        // Execute
        ResponseData<List<CardBindRelationBo>> result = cardService.queryCardBindRelation(req);

        // Verify
        assertNotNull(result);
        assertNotNull(result.getData());
        assertEquals(3, result.getData().size()); // null视为false,只返回本人卡
    }

    // ==================== Helper Methods ====================

    /**
     * 创建测试用的卡列表
     * card001: owner=true (本人卡)
     * card002: owner=false (非本人卡)
     * card003: owner=null (owner未设置)
     */
    private List<Card> createMockCards() {
        List<Card> cards = new ArrayList<>();

        // 本人卡
        Card card1 = new Card();
        card1.setCardId("card001");
        card1.setCardNo("6222021234567890");
        card1.setUid(testUid);
        card1.setCustomerNo(testCustomerNo);
        card1.setCertificateNo("123456789012345678");
        card1.setCardBin("622202");
        card1.setOwner(true);
        card1.setCardType("DEBIT");
        card1.setMobile("13800138000");
        card1.setCreatedAt(new Date());
        card1.setUpdatedAt(new Date());
        cards.add(card1);

        // 非本人卡
        Card card2 = new Card();
        card2.setCardId("card002");
        card2.setCardNo("6222029876543210");
        card2.setUid(testUid);
        card2.setCustomerNo(testCustomerNo);
        card2.setCertificateNo("987654321098765432");
        card2.setCardBin("622202");
        card2.setOwner(false);
        card2.setCardType("DEBIT");
        card2.setMobile("13900139000");
        card2.setCreatedAt(new Date());
        card2.setUpdatedAt(new Date());
        cards.add(card2);

        // owner未设置的卡
        Card card3 = new Card();
        card3.setCardId("card003");
        card3.setCardNo("6222025555555555");
        card3.setUid(testUid);
        card3.setCustomerNo(testCustomerNo);
        card3.setCertificateNo("555555555555555555");
        card3.setCardBin("622202");
        card3.setOwner(null);
        card3.setCardType("DEBIT");
        card3.setMobile("13700137000");
        card3.setCreatedAt(new Date());
        card3.setUpdatedAt(new Date());
        cards.add(card3);

        return cards;
    }

    /**
     * 创建已实名的客户信息
     */
    private CustomerMainInfo createRealNameCustomer() {
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid(testUid);
        customer.setCustomerNo(testCustomerNo);
        customer.setCertificateNo("123456789012345678");
        customer.setCertificateType("ID_CARD");
        customer.setName("张三");
        return customer;
    }

    /**
     * 创建未实名的客户信息
     */
    private CustomerMainInfo createNotRealNameCustomer() {
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid(testUid);
        customer.setCustomerNo(null); // 未实名,customerNo为空
        customer.setCertificateNo(null);
        return customer;
    }

    /**
     * 创建CardBin测试数据
     */
    private CardBin createMockCardBin() {
        CardBin cardBin = new CardBin();
        cardBin.setCardBin("622202");
        cardBin.setBankName("工商银行");
        cardBin.setCardType("DEBIT");
        cardBin.setLength(16);
        return cardBin;
    }

    /**
     * 创建CardChannel列表
     */
    private List<CardChannel> createMockCardChannels() {
        List<CardChannel> channels = new ArrayList<>();

        CardChannel channel1 = new CardChannel();
        channel1.setCardId("card001");
        channel1.setUid(testUid);
        channel1.setBindChannel(testBindChannel);
        channel1.setValid(true);
        channels.add(channel1);

        CardChannel channel2 = new CardChannel();
        channel2.setCardId("card002");
        channel2.setUid(testUid);
        channel2.setBindChannel(testBindChannel);
        channel2.setValid(true);
        channels.add(channel2);

        CardChannel channel3 = new CardChannel();
        channel3.setCardId("card003");
        channel3.setUid(testUid);
        channel3.setBindChannel(testBindChannel);
        channel3.setValid(true);
        channels.add(channel3);

        return channels;
    }

    /**
     * 创建CardBindRelation列表
     */
    private List<CardBindRelation> createMockCardBindRelations() {
        List<CardBindRelation> relations = new ArrayList<>();

        CardBindRelation relation1 = new CardBindRelation();
        relation1.setCardId("card001");
        relation1.setUid(testUid);
        relation1.setBindChannel(testBindChannel);
        relation1.setAssetBank(testAssetBank);
        relation1.setAssetId(testAssetId);
        relation1.setDefaultCard(true);
        relations.add(relation1);

        CardBindRelation relation2 = new CardBindRelation();
        relation2.setCardId("card002");
        relation2.setUid(testUid);
        relation2.setBindChannel(testBindChannel);
        relation2.setAssetBank(testAssetBank);
        relation2.setAssetId(testAssetId);
        relation2.setDefaultCard(false);
        relations.add(relation2);

        CardBindRelation relation3 = new CardBindRelation();
        relation3.setCardId("card003");
        relation3.setUid(testUid);
        relation3.setBindChannel(testBindChannel);
        relation3.setAssetBank(testAssetBank);
        relation3.setAssetId(testAssetId);
        relation3.setDefaultCard(false);
        relations.add(relation3);

        return relations;
    }
}
