package cn.caijiajia.customercenter.customer.job;

import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.card.service.CardChangeLogService;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.customer.bo.CardRealNameQueryConfig;
import cn.caijiajia.customercenter.customer.bo.CustomerCardRealNameDto;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CustomerCardRealNameFixJobTest {

    @Mock
    private CustomerConfigs customerConfigs;

    @Mock
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Mock
    private CardService cardService;

    @InjectMocks
    private CustomerCardRealNameFixJob customerCardRealNameFixJob;

    @Mock
    private CardRepo cardRepo;

    @Mock
    private CardChangeLogService cardChangeLogService;

    @Mock
    private RedisOperationHelper redisOperationHelper;


    private Card card;
    private CustomerMainInfo customerInfo;

    @Before
    public void setUp() {
        // 初始化测试数据
        card = new Card();
        card.setId(1L);
        card.setUid("testUid");
        card.setCardId("testCardId");
        card.setCertificateNo("CERT123456");

        customerInfo = new CustomerMainInfo();
        customerInfo.setUid("testUid");
        customerInfo.setCustomerNo("CUST001");
        customerInfo.setCertificateNo("cert123456"); // 忽略大小写比较
        customerInfo.setRealname((byte) 1); // 已实名
        customerInfo.setStatus("ACTIVE"); // 状态正常
    }

    /**
     * 测试任务关闭时的情况
     */
    @Test
    public void testExecute_JobClosed() {
        // Setup
        CardRealNameQueryConfig config = new CardRealNameQueryConfig();
        config.setJobClose(true);

        when(customerConfigs.getCardRealNameQueryConfig()).thenReturn(config);

        // Execute
        JobResult result = customerCardRealNameFixJob.execute("");

        // Verify
        assertTrue(result.getCode() == JobCodeMessages.SUCCESS_CODE);
        verify(customerConfigs).getCardRealNameQueryConfig();
        verifyNoInteractions(customerMainInfoRepo);
        verifyNoInteractions(cardService);
    }

    /**
     * 测试无待处理客户时的情况
     */
    @Test
    public void testExecute_NoCustomers() {
        // Setup
        CardRealNameQueryConfig config = new CardRealNameQueryConfig();
        config.setJobClose(false);

        when(redisOperationHelper.get(anyString())).thenReturn(null);
        when(customerConfigs.getCardRealNameQueryConfig()).thenReturn(config);
        when(cardRepo.getUnRealCard(anyInt(), anyInt(), any(), any())).thenReturn(new ArrayList<>());

        // Execute
        JobResult result = customerCardRealNameFixJob.execute("");

        // Verify
        assertTrue(result.getCode() == JobCodeMessages.SUCCESS_CODE);
        verify(customerConfigs).getCardRealNameQueryConfig();
        verify(redisOperationHelper).get(CustomerCardRealNameFixJob.CUSTOMER_CARD_REAL_NAME_MIN_ID);
        verify(cardRepo).getUnRealCard(anyInt(), anyInt(), any(), any());
        verifyNoInteractions(cardService);
    }

    /**
     * 测试有待处理客户时的情况
     */
    @Test
    public void testExecute_WithCustomers() {
        // Setup
        CardRealNameQueryConfig config = new CardRealNameQueryConfig();
        config.setJobClose(false);

        Card customer1 = new Card();
        customer1.setId(1L);
        customer1.setUid("uid1");
        customer1.setCardId("cardId1");
        customer1.setCertificateNo("CERT111111");

        Card customer2 = new Card();
        customer2.setId(2L);
        customer2.setUid("uid2");
        customer2.setCardId("cardId2");
        customer2.setCertificateNo("CERT222222");

        List<Card> customers = Lists.newArrayList(customer1, customer2);

        when(customerConfigs.getCardRealNameQueryConfig()).thenReturn(config);
        when(cardRepo.getUnRealCard(anyInt(), anyInt(), any(), any())).thenReturn(customers);
        when(redisOperationHelper.get(CustomerCardRealNameFixJob.CUSTOMER_CARD_REAL_NAME_MIN_ID)).thenReturn("1");

        // Execute
        JobResult result = customerCardRealNameFixJob.execute("");

        // Verify
        assertTrue(result.getCode() == JobCodeMessages.SUCCESS_CODE);
        verify(customerConfigs).getCardRealNameQueryConfig();
        verify(cardRepo).getUnRealCard(anyInt(), anyInt(), any(), any());
        verify(customerMainInfoRepo).findOneByUid("uid1");
        verify(customerMainInfoRepo).findOneByUid("uid2");
    }

    /**
     * 测试正常流程：用户存在并符合条件，应执行更新和日志插入
     */
    @Test
    public void testHandleCardRealNameCustomer_NormalCase_ShouldUpdateAndInsertLog() {
        // Given
        when(customerMainInfoRepo.findOneByUid("testUid")).thenReturn(customerInfo);
        when(cardRepo.update(any(Card.class), any(Condition.class))).thenReturn(1);

        // When
        customerCardRealNameFixJob.handleCardRealNameCustomer(card);

        // Then
        verify(customerMainInfoRepo).findOneByUid("testUid");

        // 构造期望的 Condition 参数用于验证
        ArgumentCaptor<Condition<Card>> conditionCaptor = ArgumentCaptor.forClass(Condition.class);
        ArgumentCaptor<Card> cardCaptor = ArgumentCaptor.forClass(Card.class);
        verify(cardRepo).update(cardCaptor.capture(), conditionCaptor.capture());

        // 验证更新的卡信息
        Card updatedCard = cardCaptor.getValue();
        assertEquals("CUST001", updatedCard.getCustomerNo());
        assertTrue(updatedCard.getOwner());
        assertNotNull(updatedCard.getUpdatedAt());

        // 验证 condition 内容是否正确
        Condition<Card> capturedCondition = conditionCaptor.getValue();
        assertNotNull(capturedCondition);

        verify(cardChangeLogService).insertCardRealNameLog("CUST001", updatedCard);
    }

    /**
     * 测试用户不存在的情况：不应执行更新和日志插入
     */
    @Test
    public void testHandleCardRealNameCustomer_UserNotFound_ShouldDoNothing() {
        // Given
        when(customerMainInfoRepo.findOneByUid("testUid")).thenReturn(null);

        // When
        customerCardRealNameFixJob.handleCardRealNameCustomer(card);

        // Then
        verify(customerMainInfoRepo).findOneByUid("testUid");
        verifyNoInteractions(cardRepo);
        verifyNoInteractions(cardChangeLogService);
    }

    /**
     * 测试用户未实名的情况：不应执行更新和日志插入
     */
    @Test
    public void testHandleCardRealNameCustomer_NotRealNamed_ShouldDoNothing() {
        // Given
        customerInfo.setRealname((byte) 0); // 未实名
        when(customerMainInfoRepo.findOneByUid("testUid")).thenReturn(customerInfo);

        // When
        customerCardRealNameFixJob.handleCardRealNameCustomer(card);

        // Then
        verify(customerMainInfoRepo).findOneByUid("testUid");
        verifyNoInteractions(cardRepo);
        verifyNoInteractions(cardChangeLogService);
    }

    /**
     * 测试用户状态非 ACTIVE 的情况：不应执行更新和日志插入
     */
    @Test
    public void testHandleCardRealNameCustomer_StatusNotActive_ShouldDoNothing() {
        // Given
        customerInfo.setStatus("INACTIVE"); // 状态非 ACTIVE
        when(customerMainInfoRepo.findOneByUid("testUid")).thenReturn(customerInfo);

        // When
        customerCardRealNameFixJob.handleCardRealNameCustomer(card);

        // Then
        verify(customerMainInfoRepo).findOneByUid("testUid");
        verifyNoInteractions(cardRepo);
        verifyNoInteractions(cardChangeLogService);
    }

    /**
     * 测试用户证件号与卡不一致的情况：不应执行更新和日志插入
     */
    @Test
    public void testHandleCardRealNameCustomer_CertificateMismatch_ShouldDoNothing() {
        // Given
        customerInfo.setCertificateNo("DIFF_CERT"); // 证件号不同
        when(customerMainInfoRepo.findOneByUid("testUid")).thenReturn(customerInfo);

        // When
        customerCardRealNameFixJob.handleCardRealNameCustomer(card);

        // Then
        verify(customerMainInfoRepo).findOneByUid("testUid");
        verifyNoInteractions(cardRepo);
        verifyNoInteractions(cardChangeLogService);
    }
}
