package cn.caijiajia.customercenter.card.service;

import base.BaseMockTest;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.card.bo.UserCountBo;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.repository.CardBackupRepo;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.customer.configuration.CustomerSwitchConfigs;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * InputItemService 单元测试
 * 测试覆盖的方法列表（共3个public方法 + 3个private方法通过public方法间接测试）：
 *
 * ✅ 输入项查询（3个public方法，共20个测试）：
 * 1. userCountByIdBankCardNumber - 查询绑定卡的用户数统计 (7 tests)
 * 2. getCardsByUid - 根据uid获取卡列表（输入项） (8 tests)
 * 3. getCardByCardNo - 根据卡号获取卡信息（输入项） (5 tests)
 *
 * ✅ 私有方法间接测试（3个private方法，通过public方法覆盖）：
 * - dataCompare - 通过 getCardsByUid 测试覆盖（开关控制）
 * - convertCardVo - 通过 getCardsByUid 和 getCardByCardNo 测试覆盖
 * - channelConvertFunctions - 通过 convertCardVo 间接覆盖
 *
 * 总计测试数量：20个测试用例
 *
 * @author Claude Code
 * @date 2025/10/24
 */
public class InputItemServiceTest extends BaseMockTest {

    @InjectMocks
    private InputItemService inputItemService;

    @Mock
    private CardRepo cardRepo;

    @Mock
    private CardBackupRepo cardBackupRepo;

    @Mock
    private CardService cardService;

    @Mock
    private CardConfigs configs;

    @Mock
    private CardFeignClient cardFeignClient;

    @Mock
    private UserFeignClient userFeignClient;

    @Mock
    private CustomerSwitchConfigs switchConfigs;

    private String testUid;
    private Card testCard;
    private List<Card> testCards;

    @Before
    public void setUp() {
        testUid = "test-uid-001";

        // 准备测试卡数据
        testCard = new Card();
        testCard.setId(1L);
        testCard.setUid(testUid);
        testCard.setCustomerNo("P20240101000001");
        testCard.setCardId("card-id-001");
        testCard.setCardNo("6222023605477761778");
        testCard.setCardType("DEBIT");
        testCard.setMobile("13900139000");
        testCard.setName("测试用户");
        testCard.setCertificateType("身份证");
        testCard.setCertificateNo("440101199001011234");
        testCard.setCardBin("622202");
        testCard.setCreditCardLimit(0);
        testCard.setCreditCardDueDate(null);
        testCard.setCreatedAt(new Date());
        testCard.setUpdatedAt(new Date());

        testCards = new ArrayList<>();
        testCards.add(testCard);
    }

    // ============================== userCountByIdBankCardNumber 测试 ==============================

    /**
     * 测试场景：用户无绑定卡
     * 预期结果：返回默认的 UserCountBo（normalCount=0, closedCount=0）
     */
    @Test
    public void testUserCountByIdBankCardNumber_NoCards_ReturnDefault() {
        when(cardRepo.getAllCardByUid(testUid)).thenReturn(Collections.emptyList());

        UserCountBo result = inputItemService.userCountByIdBankCardNumber(testUid);

        assertNotNull(result);
        assertEquals(0, result.getNormalCount().intValue());
        assertEquals(0, result.getClosedCount().intValue());
        verify(cardRepo, times(1)).getAllCardByUid(testUid);
    }

    /**
     * 测试场景：用户有卡，但卡未被其他用户绑定
     * 预期结果：返回默认的 UserCountBo（normalCount=0, closedCount=0）
     */
    @Test
    public void testUserCountByIdBankCardNumber_NoOtherUsers_ReturnDefault() {
        when(cardRepo.getAllCardByUid(testUid)).thenReturn(testCards);
        when(cardRepo.getCardByCardNoNotCurrUid(testCard.getCardNo(), testCard.getUid()))
                .thenReturn(Collections.emptyList());

        UserCountBo result = inputItemService.userCountByIdBankCardNumber(testUid);

        assertNotNull(result);
        assertEquals(0, result.getNormalCount().intValue());
        assertEquals(0, result.getClosedCount().intValue());
        verify(cardRepo, times(1)).getAllCardByUid(testUid);
    }

    /**
     * 测试场景：用户有卡，其他用户也绑定了该卡，使用新校验逻辑（switchConfigs.getUserStatusVerify() == 1）
     * 其他用户中有1个活跃用户（userAvailable=true）
     * 预期结果：返回 normalCount=1, closedCount=0
     */
    @Test
    public void testUserCountByIdBankCardNumber_WithActiveUser_NewVerify_ReturnCount() {
        Card otherUserCard = new Card();
        otherUserCard.setUid("other-uid-001");
        otherUserCard.setCardNo(testCard.getCardNo());

        UserVo userVo = new UserVo();
        userVo.setUid("other-uid-001");
        userVo.setUserAvailable(true);

        when(cardRepo.getAllCardByUid(testUid)).thenReturn(testCards);
        when(cardRepo.getCardByCardNoNotCurrUid(testCard.getCardNo(), testCard.getUid()))
                .thenReturn(Collections.singletonList(otherUserCard));
        when(userFeignClient.getUserInfo("other-uid-001")).thenReturn(userVo);
        when(switchConfigs.getUserStatusVerify()).thenReturn(1);

        UserCountBo result = inputItemService.userCountByIdBankCardNumber(testUid);

        assertNotNull(result);
        assertEquals(1, result.getNormalCount().intValue());
        assertEquals(0, result.getClosedCount().intValue());
    }

    /**
     * 测试场景：用户有卡，其他用户也绑定了该卡，使用新校验逻辑（switchConfigs.getUserStatusVerify() == 1）
     * 其他用户中有1个注销用户（userAvailable=false）
     * 预期结果：返回 normalCount=0, closedCount=1
     */
    @Test
    public void testUserCountByIdBankCardNumber_WithClosedUser_NewVerify_ReturnCount() {
        Card otherUserCard = new Card();
        otherUserCard.setUid("other-uid-002");
        otherUserCard.setCardNo(testCard.getCardNo());

        UserVo userVo = new UserVo();
        userVo.setUid("other-uid-002");
        userVo.setUserAvailable(false);

        when(cardRepo.getAllCardByUid(testUid)).thenReturn(testCards);
        when(cardRepo.getCardByCardNoNotCurrUid(testCard.getCardNo(), testCard.getUid()))
                .thenReturn(Collections.singletonList(otherUserCard));
        when(userFeignClient.getUserInfo("other-uid-002")).thenReturn(userVo);
        when(switchConfigs.getUserStatusVerify()).thenReturn(1);

        UserCountBo result = inputItemService.userCountByIdBankCardNumber(testUid);

        assertNotNull(result);
        assertEquals(0, result.getNormalCount().intValue());
        assertEquals(1, result.getClosedCount().intValue());
    }

    /**
     * 测试场景：用户有卡，其他用户也绑定了该卡，使用旧校验逻辑（switchConfigs.getUserStatusVerify() != 1）
     * 其他用户状态为 NO_PASSWORD（活跃用户）
     * 预期结果：返回 normalCount=1, closedCount=0
     */
    @Test
    public void testUserCountByIdBankCardNumber_WithActiveUser_OldVerify_ReturnCount() {
        Card otherUserCard = new Card();
        otherUserCard.setUid("other-uid-003");
        otherUserCard.setCardNo(testCard.getCardNo());

        UserVo userVo = new UserVo();
        userVo.setUid("other-uid-003");
        userVo.setStatus(Meta.Status.NO_PASSWORD);

        when(cardRepo.getAllCardByUid(testUid)).thenReturn(testCards);
        when(cardRepo.getCardByCardNoNotCurrUid(testCard.getCardNo(), testCard.getUid()))
                .thenReturn(Collections.singletonList(otherUserCard));
        when(userFeignClient.getUserInfo("other-uid-003")).thenReturn(userVo);
        when(switchConfigs.getUserStatusVerify()).thenReturn(0);

        UserCountBo result = inputItemService.userCountByIdBankCardNumber(testUid);

        assertNotNull(result);
        assertEquals(1, result.getNormalCount().intValue());
        assertEquals(0, result.getClosedCount().intValue());
    }

    /**
     * 测试场景：用户有卡，其他用户也绑定了该卡，使用旧校验逻辑（switchConfigs.getUserStatusVerify() != 1）
     * 其他用户状态为 CLOSED（注销用户）
     * 预期结果：返回 normalCount=0, closedCount=1
     */
    @Test
    public void testUserCountByIdBankCardNumber_WithClosedUser_OldVerify_ReturnCount() {
        Card otherUserCard = new Card();
        otherUserCard.setUid("other-uid-004");
        otherUserCard.setCardNo(testCard.getCardNo());

        UserVo userVo = new UserVo();
        userVo.setUid("other-uid-004");
        userVo.setStatus(Meta.Status.CLOSED);

        when(cardRepo.getAllCardByUid(testUid)).thenReturn(testCards);
        when(cardRepo.getCardByCardNoNotCurrUid(testCard.getCardNo(), testCard.getUid()))
                .thenReturn(Collections.singletonList(otherUserCard));
        when(userFeignClient.getUserInfo("other-uid-004")).thenReturn(userVo);
        when(switchConfigs.getUserStatusVerify()).thenReturn(0);

        UserCountBo result = inputItemService.userCountByIdBankCardNumber(testUid);

        assertNotNull(result);
        assertEquals(0, result.getNormalCount().intValue());
        assertEquals(1, result.getClosedCount().intValue());
    }

    /**
     * 测试场景：查询用户信息时抛出异常
     * 预期结果：异常被捕获，返回默认值（normalCount=0, closedCount=0）
     */
    @Test
    public void testUserCountByIdBankCardNumber_UserFeignException_ReturnDefault() {
        Card otherUserCard = new Card();
        otherUserCard.setUid("other-uid-005");
        otherUserCard.setCardNo(testCard.getCardNo());

        when(cardRepo.getAllCardByUid(testUid)).thenReturn(testCards);
        when(cardRepo.getCardByCardNoNotCurrUid(testCard.getCardNo(), testCard.getUid()))
                .thenReturn(Collections.singletonList(otherUserCard));
        when(userFeignClient.getUserInfo("other-uid-005")).thenThrow(new RuntimeException("Feign error"));
        when(switchConfigs.getUserStatusVerify()).thenReturn(1);

        UserCountBo result = inputItemService.userCountByIdBankCardNumber(testUid);

        assertNotNull(result);
        assertEquals(0, result.getNormalCount().intValue());
        assertEquals(0, result.getClosedCount().intValue());
    }

    // ============================== getCardsByUid 测试 ==============================

    /**
     * 测试场景：查询用户卡列表，无卡
     * 预期结果：返回空列表
     */
    @Test
    public void testGetCardsByUid_NoCards_ReturnEmpty() {
        when(cardService.getCardByUid(eq(testUid), isNull(), anyList(), anyList(), eq(false),true))
                .thenReturn(Collections.emptyList());
        when(configs.getCardsInputItemCompareSwitch()).thenReturn(0);

        CardsWrapper result = inputItemService.getCardsByUid(testUid, null, null, null, false,true);

        assertNotNull(result);
        assertNotNull(result.getCards());
        assertTrue(result.getCards().isEmpty());
        verify(cardService, times(1)).getCardByUid(eq(testUid), isNull(), anyList(), anyList(), eq(false),true);
    }

    /**
     * 测试场景：查询用户卡列表，有卡，不开启比对开关
     * 预期结果：返回卡列表，不调用 cardFeignClient
     */
    @Test
    public void testGetCardsByUid_WithCards_CompareOff_ReturnCards() {
        CardWrapperResp cardWrapperResp = buildCardWrapperResp();
        List<CardWrapperResp> cardList = Collections.singletonList(cardWrapperResp);

        when(cardService.getCardByUid(eq(testUid), isNull(), anyList(), anyList(), eq(false),true))
                .thenReturn(cardList);
        when(configs.getCardsInputItemCompareSwitch()).thenReturn(0);

        CardsWrapper result = inputItemService.getCardsByUid(testUid, null, null, null, false,true);

        assertNotNull(result);
        assertNotNull(result.getCards());
        assertEquals(1, result.getCards().size());
        CardVo cardVo = result.getCards().get(0);
        assertEquals(testCard.getCardId(), cardVo.getCardId());
        assertEquals(testCard.getCardNo(), cardVo.getCardNo());
        verify(cardFeignClient, never()).getCards(anyString(), any(), any(), any(), anyBoolean());
    }

    /**
     * 测试场景：查询用户卡列表，有卡，开启比对开关
     * 预期结果：返回卡列表，异步调用 cardFeignClient（验证调用次数无法精确控制，因为是异步执行）
     */
    @Test
    public void testGetCardsByUid_WithCards_CompareOn_ReturnCards() {
        CardWrapperResp cardWrapperResp = buildCardWrapperResp();
        List<CardWrapperResp> cardList = Collections.singletonList(cardWrapperResp);

        when(cardService.getCardByUid(eq(testUid), isNull(), anyList(), anyList(), eq(false),true))
                .thenReturn(cardList);
        when(configs.getCardsInputItemCompareSwitch()).thenReturn(1);

        // Mock cardFeignClient 返回（虽然是异步调用，但 mock 行为需要设置）
        CardsWrapper oldCardsWrapper = CardsWrapper.builder().cards(Lists.newArrayList()).build();
        when(cardFeignClient.getCards(anyString(), any(), any(), any(), anyBoolean())).thenReturn(oldCardsWrapper);

        CardsWrapper result = inputItemService.getCardsByUid(testUid, null, null, null, false,true);

        assertNotNull(result);
        assertNotNull(result.getCards());
        assertEquals(1, result.getCards().size());

        // 注意：由于是异步执行，无法立即验证 cardFeignClient 的调用
        // 这里只验证主流程返回正确
    }

    /**
     * 测试场景：查询用户卡列表，指定 functions 参数（BALANCE_TRANSFER）
     * 预期结果：functions 被正确转换为 HB 渠道
     */
    @Test
    public void testGetCardsByUid_WithBalanceTransferFunction_ConvertToHB() {
        Function[] functions = {Function.BALANCE_TRANSFER};
        CardWrapperResp cardWrapperResp = buildCardWrapperResp();
        List<CardWrapperResp> cardList = Collections.singletonList(cardWrapperResp);

        when(cardService.getCardByUid(eq(testUid), isNull(), argThat(list -> list.contains("HB")), anyList(), eq(false),true))
                .thenReturn(cardList);
        when(configs.getCardsInputItemCompareSwitch()).thenReturn(0);

        CardsWrapper result = inputItemService.getCardsByUid(testUid, functions, null, null, false,true);

        assertNotNull(result);
        assertNotNull(result.getCards());
        verify(cardService, times(1))
                .getCardByUid(eq(testUid), isNull(), argThat(list -> list.contains("HB")), anyList(), eq(false),true);
    }

    /**
     * 测试场景：查询用户卡列表，指定 functions 参数（FUNDTT）
     * 预期结果：functions 被正确传递
     */
    @Test
    public void testGetCardsByUid_WithFundttFunction_Success() {
        Function[] functions = {Function.FUNDTT};
        CardWrapperResp cardWrapperResp = buildCardWrapperResp();
        List<CardWrapperResp> cardList = Collections.singletonList(cardWrapperResp);

        when(cardService.getCardByUid(eq(testUid), isNull(), argThat(list -> list.contains("FUNDTT")), anyList(), eq(false),true))
                .thenReturn(cardList);
        when(configs.getCardsInputItemCompareSwitch()).thenReturn(0);

        CardsWrapper result = inputItemService.getCardsByUid(testUid, functions, null, null, false,true);

        assertNotNull(result);
        assertNotNull(result.getCards());
        verify(cardService, times(1))
                .getCardByUid(eq(testUid), isNull(), argThat(list -> list.contains("FUNDTT")), anyList(), eq(false),true);
    }

    /**
     * 测试场景：查询用户卡列表，指定 cardTypes 参数
     * 预期结果：cardTypes 被正确转换
     */
    @Test
    public void testGetCardsByUid_WithCardTypes_Success() {
        CardType[] cardTypes = {CardType.DEBIT, CardType.CREDIT};
        CardWrapperResp cardWrapperResp = buildCardWrapperResp();
        List<CardWrapperResp> cardList = Collections.singletonList(cardWrapperResp);

        when(cardService.getCardByUid(eq(testUid), isNull(), anyList(),
                argThat(list -> list.contains("DEBIT") && list.contains("CREDIT")), eq(false),true))
                .thenReturn(cardList);
        when(configs.getCardsInputItemCompareSwitch()).thenReturn(0);

        CardsWrapper result = inputItemService.getCardsByUid(testUid, null, cardTypes, null, false,true);

        assertNotNull(result);
        assertNotNull(result.getCards());
    }

    /**
     * 测试场景：查询用户卡列表，withPre=true
     * 预期结果：查询包含预绑卡
     */
    @Test
    public void testGetCardsByUid_WithPre_Success() {
        CardWrapperResp cardWrapperResp = buildCardWrapperResp();
        List<CardWrapperResp> cardList = Collections.singletonList(cardWrapperResp);

        when(cardService.getCardByUid(eq(testUid), isNull(), anyList(), anyList(), eq(true),true))
                .thenReturn(cardList);
        when(configs.getCardsInputItemCompareSwitch()).thenReturn(0);

        CardsWrapper result = inputItemService.getCardsByUid(testUid, null, null, null, true,true);

        assertNotNull(result);
        assertNotNull(result.getCards());
        verify(cardService, times(1)).getCardByUid(eq(testUid), isNull(), anyList(), anyList(), eq(true),true);
    }

    /**
     * 测试场景：测试 channelConvertFunctions 私有方法 - HB 渠道转换为 BALANCE_TRANSFER
     * 通过 getCardsByUid 间接测试
     * 预期结果：返回的 CardVo 的 functions 包含 BALANCE_TRANSFER
     */
    @Test
    public void testGetCardsByUid_ChannelHB_ConvertToBalanceTransfer() {
        CardWrapperResp cardWrapperResp = buildCardWrapperResp();
        // 设置绑定渠道包含 HB
        cardWrapperResp.getCardVo().setBindChannels(Arrays.asList("HB", "FUNDTT"));
        List<CardWrapperResp> cardList = Collections.singletonList(cardWrapperResp);

        when(cardService.getCardByUid(eq(testUid), isNull(), anyList(), anyList(), eq(false),true))
                .thenReturn(cardList);
        when(configs.getCardsInputItemCompareSwitch()).thenReturn(0);

        CardsWrapper result = inputItemService.getCardsByUid(testUid, null, null, null, false,true);

        assertNotNull(result);
        assertNotNull(result.getCards());
        assertEquals(1, result.getCards().size());
        CardVo cardVo = result.getCards().get(0);
        assertNotNull(cardVo.getFunctions());
        assertTrue(cardVo.getFunctions().contains(Function.BALANCE_TRANSFER));
    }

    // ============================== getCardByCardNo 测试 ==============================

    /**
     * 测试场景：根据卡号查询卡信息，查询成功
     * 预期结果：返回卡信息
     */
    @Test
    public void testGetCardByCardNo_Success() {
        String cardNo = "6222023605477761778";
        CardWrapperResp cardWrapperResp = buildCardWrapperResp();
        ResponseData<CardWrapperResp> responseData = ResponseUtil.success(cardWrapperResp);

        when(cardService.queryCardByCardNo(eq(cardNo), eq(testUid), isNull(), eq(false), eq(false)))
                .thenReturn(responseData);

        CardWrapper result = inputItemService.getCardByCardNo(cardNo, testUid, false, false);

        assertNotNull(result);
        assertNotNull(result.getCard());
        assertEquals(testCard.getCardId(), result.getCard().getCardId());
        assertEquals(testCard.getCardNo(), result.getCard().getCardNo());
        verify(cardService, times(1)).queryCardByCardNo(eq(cardNo), eq(testUid), isNull(), eq(false), eq(false));
    }

    /**
     * 测试场景：根据卡号查询卡信息，查询失败（ResponseData.isFail() = true）
     * 预期结果：返回空的 CardWrapper
     */
    @Test
    public void testGetCardByCardNo_Fail_ReturnEmpty() {
        String cardNo = "6222023605477761778";
        ResponseData<CardWrapperResp> responseData = ResponseUtil.fail(CodeEnum.CUSTOMER_NOT_EXIST);

        when(cardService.queryCardByCardNo(eq(cardNo), eq(testUid), isNull(), eq(false), eq(false)))
                .thenReturn(responseData);

        CardWrapper result = inputItemService.getCardByCardNo(cardNo, testUid, false, false);

        assertNotNull(result);
        assertNull(result.getCard());
    }

    /**
     * 测试场景：根据卡号查询卡信息，返回数据为 null
     * 预期结果：返回空的 CardWrapper
     */
    @Test
    public void testGetCardByCardNo_DataNull_ReturnEmpty() {
        String cardNo = "6222023605477761778";
        ResponseData<CardWrapperResp> responseData = ResponseUtil.success();

        when(cardService.queryCardByCardNo(eq(cardNo), eq(testUid), isNull(), eq(false), eq(false)))
                .thenReturn(responseData);

        CardWrapper result = inputItemService.getCardByCardNo(cardNo, testUid, false, false);

        assertNotNull(result);
        assertNull(result.getCard());
    }

    /**
     * 测试场景：根据卡号查询卡信息，返回数据的 cardVo 为 null
     * 预期结果：返回空的 CardWrapper
     */
    @Test
    public void testGetCardByCardNo_CardVoNull_ReturnEmpty() {
        String cardNo = "6222023605477761778";
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(null);
        ResponseData<CardWrapperResp> responseData = ResponseUtil.success(cardWrapperResp);

        when(cardService.queryCardByCardNo(eq(cardNo), eq(testUid), isNull(), eq(false), eq(false)))
                .thenReturn(responseData);

        CardWrapper result = inputItemService.getCardByCardNo(cardNo, testUid, false, false);

        assertNotNull(result);
        assertNull(result.getCard());
    }

    /**
     * 测试场景：根据卡号查询卡信息，withPre=true, withClosedUser=true
     * 预期结果：查询参数正确传递
     */
    @Test
    public void testGetCardByCardNo_WithPreAndClosedUser_Success() {
        String cardNo = "6222023605477761778";
        CardWrapperResp cardWrapperResp = buildCardWrapperResp();
        ResponseData<CardWrapperResp> responseData = ResponseUtil.success(cardWrapperResp);

        when(cardService.queryCardByCardNo(eq(cardNo), eq(testUid), isNull(), eq(true), eq(true)))
                .thenReturn(responseData);

        CardWrapper result = inputItemService.getCardByCardNo(cardNo, testUid, true, true);

        assertNotNull(result);
        assertNotNull(result.getCard());
        verify(cardService, times(1)).queryCardByCardNo(eq(cardNo), eq(testUid), isNull(), eq(true), eq(true));
    }

    // ============================== 辅助方法 ==============================

    /**
     * 构建 CardWrapperResp 测试数据
     */
    private CardWrapperResp buildCardWrapperResp() {
        cn.caijiajia.customercenter.base.vo.CardVo ccCardVo = new cn.caijiajia.customercenter.base.vo.CardVo();
        ccCardVo.setCardId(testCard.getCardId());
        ccCardVo.setCardNo(testCard.getCardNo());
        ccCardVo.setCardType(testCard.getCardType());
        ccCardVo.setUid(testCard.getUid());
        ccCardVo.setMobile(testCard.getMobile());
        ccCardVo.setName(testCard.getName());
        ccCardVo.setCertificateType(1); // Integer 类型，1 表示身份证
        ccCardVo.setCertificateNo(testCard.getCertificateNo());
        ccCardVo.setCardBin(testCard.getCardBin());
        ccCardVo.setCreditCardLimit(testCard.getCreditCardLimit());
        ccCardVo.setCreditCardDueDate(null);
        ccCardVo.setBindChannels(Arrays.asList("HB", "FUNDTT")); // 使用有效的枚举值
        ccCardVo.setCreatedAt(testCard.getCreatedAt());
        ccCardVo.setUpdatedAt(testCard.getUpdatedAt());
        ccCardVo.setDataSource("test-app");

        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(ccCardVo);
        cardWrapperResp.setPreBind(false);
        cardWrapperResp.setCloseUserCard(false);
        cardWrapperResp.setCardOwner(true);

        return cardWrapperResp;
    }
}
