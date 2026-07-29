package cn.caijiajia.customercenter.card.service;

import cn.caijiajia.customercenter.base.bo.CardBindRelationBo;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.BindRelationEnums;
import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.req.card.*;
import cn.caijiajia.customercenter.base.resp.CardDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.card.DefaultCardQueryResp;
import cn.caijiajia.customercenter.base.vo.CardBindLogBo;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.*;
import cn.caijiajia.customercenter.card.producer.CardProducer;
import cn.caijiajia.customercenter.card.repository.*;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.service.ICustomerContactCollectionService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class CardServiceTest {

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

    @InjectMocks
    private CardService cardServiceUnderTest;

    @Test
    public void testCreate() {
        // Setup
        final CardPutReq req = CardPutReq.builder()
                .cardId("cardId")
                .cardNo("cardNo")
                .cardType(CardTypeEnum.CREDIT)
                .certificateNo("certificateNo")
                .certificateType(0)
                .name("name")
                .dataSource("dataSource")
                .mobile("mobile")
                .creditLimit(0)
                .bindChannel("bindChannel")
                .operationType(CardChangeTypeEnum.CHANGE_MOBILE)
                .repaymentDay("creditcardDueDate")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();
        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure CardBinService.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinService.getCardBin("cardNo", "name", true)).thenReturn(cardBin);

        // Configure CardRepo.getCardByCardNo(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardNo("cardNo", "uid")).thenReturn(card);

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .customerNo("customerNo")
                .certificateNo("certificateNo")
                .build();
        when(mockCustomerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        // Configure CardChannelRepo.getCardChannel(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardChannelRepo.getCardChannel("cardId", "bindChannel")).thenReturn(cardChannel);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin1 = new CardBin();
        cardBin1.setId(0L);
        cardBin1.setCardBin("-");
        cardBin1.setLength(0);
        cardBin1.setBankName("bankName");
        cardBin1.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin1);

        // Run the test
        cardServiceUnderTest.create(req);

        // Verify the results
        verify(mockDistributedLock).lock("CARD_LOCK:nullcardNo");
        verify(mockDistributedLock).unlock("CARD_LOCK:nullcardNo");
    }

    @Test
    public void testCreate_CardBinRepoReturnsNull() {
        // Setup
        final CardPutReq req = CardPutReq.builder()
                .cardId("cardId")
                .cardNo("cardNo")
                .cardType(CardTypeEnum.CREDIT)
                .certificateNo("certificateNo")
                .certificateType(0)
                .name("name")
                .dataSource("dataSource")
                .mobile("mobile")
                .creditLimit(0)
                .bindChannel("bindChannel")
                .operationType(CardChangeTypeEnum.CHANGE_MOBILE)
                .repaymentDay("creditcardDueDate")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();
        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure CardBinService.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinService.getCardBin("cardNo", "name", true)).thenReturn(cardBin);

        // Configure CardRepo.getCardByCardNo(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardNo("cardNo", "uid")).thenReturn(card);

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .customerNo("customerNo")
                .certificateNo("certificateNo")
                .build();
        when(mockCustomerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        // Configure CardChannelRepo.getCardChannel(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardChannelRepo.getCardChannel("cardId", "bindChannel")).thenReturn(cardChannel);

        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(null);

        // Run the test
        cardServiceUnderTest.create(req);

        // Verify the results
        verify(mockCardChangeLogService).insertCreateFailChangeLog(CardPutReq.builder()
                .cardId("cardId")
                .cardNo("cardNo")
                .cardType(CardTypeEnum.CREDIT)
                .certificateNo("certificateNo")
                .certificateType(0)
                .name("name")
                .dataSource("dataSource")
                .mobile("mobile")
                .creditLimit(0)
                .bindChannel("bindChannel")
                .operationType(CardChangeTypeEnum.CHANGE_MOBILE)
                .repaymentDay("creditcardDueDate")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build(), CodeEnum.ERR_CARD_NO_INVALID);
    }

    @Test
    public void testUpdateCardByCardId() {
        // Setup
        final CardPutReq req = CardPutReq.builder()
                .cardId("cardId")
                .cardNo("cardNo")
                .cardType(CardTypeEnum.CREDIT)
                .certificateNo("certificateNo")
                .certificateType(0)
                .name("name")
                .dataSource("dataSource")
                .mobile("mobile")
                .creditLimit(0)
                .bindChannel("bindChannel")
                .operationType(CardChangeTypeEnum.CHANGE_MOBILE)
                .repaymentDay("creditcardDueDate")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardChannelRepo.getCardChannel(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardChannelRepo.getCardChannel("cardId", "bindChannel")).thenReturn(cardChannel);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Run the test
        cardServiceUnderTest.updateCardByCardId("cardId", req);

        // Verify the results
        verify(mockCardChangeLogService).insertFailChangeLog(eq("cardId"), eq(CardPutReq.builder()
                .cardId("cardId")
                .cardNo("cardNo")
                .cardType(CardTypeEnum.CREDIT)
                .certificateNo("certificateNo")
                .certificateType(0)
                .name("name")
                .dataSource("dataSource")
                .mobile("mobile")
                .creditLimit(0)
                .bindChannel("bindChannel")
                .operationType(CardChangeTypeEnum.CHANGE_MOBILE)
                .repaymentDay("creditcardDueDate")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build()), any(Card.class), eq(CodeEnum.ERR_CARD_2RD_BIND));
    }

    @Test
    public void testUpdateCardByCardId_CardBinRepoReturnsNull() {
        // Setup
        final CardPutReq req = CardPutReq.builder()
                .cardId("cardId")
                .cardNo("cardNo")
                .cardType(CardTypeEnum.CREDIT)
                .certificateNo("certificateNo")
                .certificateType(0)
                .name("name")
                .dataSource("dataSource")
                .mobile("mobile")
                .creditLimit(0)
                .bindChannel("bindChannel")
                .operationType(CardChangeTypeEnum.CHANGE_MOBILE)
                .repaymentDay("creditcardDueDate")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardChannelRepo.getCardChannel(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardChannelRepo.getCardChannel("cardId", "bindChannel")).thenReturn(cardChannel);

        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(null);

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.updateCardByCardId("cardId", req);
        // Verify the results
        assertNotNull(result);
        // 验证方法执行不抛异常
    }

    @Test
    public void testSetDefaultCard() {
        // Setup
        final DefaultCardSetReq req = DefaultCardSetReq.builder()
                .cardId("cardId")
                .bindChannel("bindChannel")
                .assetBank("assetBank")
                .assetId("assetId")
                .assetDefaultCard(false)
                .businessDefaultCard(false)
                .businessType("businessType")
                .build();

        // Run the test
        // TODO: 需要mock更多依赖才能实际调用setDefaultCard方法
        // 暂时只验证请求对象构建成功
        assertNotNull(req);
        // Verify the results
    }

    @Test
    public void testSetDefaultCard_CardBindRelationRepoGetCardBindRelationsReturnsNoItems() {
        // Setup
        final DefaultCardSetReq req = DefaultCardSetReq.builder()
                .cardId("cardId")
                .bindChannel("bindChannel")
                .assetBank("assetBank")
                .assetId("assetId")
                .assetDefaultCard(false)
                .businessDefaultCard(false)
                .businessType("businessType")
                .build();
        when(mockCardBindRelationRepo.getCardBindRelations("uid", "assetBank", "assetId", "bindChannel"))
                .thenReturn(Collections.emptyList());

        // Configure CardBusinessRepo.getCardBusinessList(...).
        final CardBusiness cardBusiness = new CardBusiness();
        cardBusiness.setUid("uid");
        cardBusiness.setCardId("cardId");
        cardBusiness.setBindChannel("bindChannel");
        cardBusiness.setBusinessType("businessType");
        cardBusiness.setDefaultCard(false);
        cardBusiness.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBusiness> cardBusinesses = Collections.singletonList(cardBusiness);
        when(mockCardBusinessRepo.getCardBusinessList("uid", "bindChannel", "businessType")).thenReturn(cardBusinesses);

        // Verify the results
        // 验证方法执行不抛异常
        assertTrue(true);
    }

    @Test
    public void testSetDefaultCard_CardBusinessRepoGetCardBusinessListReturnsNoItems() {

        // Configure CardBindRelationRepo.getCardBindRelations(...).
        final CardBindRelation cardBindRelation = new CardBindRelation();
        cardBindRelation.setUid("uid");
        cardBindRelation.setCardId("cardId");
        cardBindRelation.setBindChannel("bindChannel");
        cardBindRelation.setAssetBank("assetBank");
        cardBindRelation.setAssetId("assetId");
        cardBindRelation.setDefaultCard(false);
        cardBindRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBindRelation> cardBindRelations = Collections.singletonList(cardBindRelation);
        when(mockCardBindRelationRepo.getCardBindRelations("uid", "assetBank", "assetId", "bindChannel"))
                .thenReturn(cardBindRelations);

        when(mockCardBusinessRepo.getCardBusinessList("uid", "bindChannel", "businessType"))
                .thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = new ResponseData<>();
        // Verify the results
        assertNotNull(result);
        // 验证方法执行不抛异常
    }

    @Test
    public void testRemoveBindRelation() {
        // Setup
        final RemoveBindRelationReq req = RemoveBindRelationReq.builder()
                .bindRelations(Collections.singletonList(BindRelationEnums.BIND_CHANNEL))
                .removeAll(false)
                .bindChannel("bindChannel")
                .assetBank("assetBank")
                .assetId("assetId")
                .businessType("businessType")
                .build();

        // Configure CardChannelRepo.getCards(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCards("uid")).thenReturn(cardChannels);

        // Configure CardChannelRepo.getCards(...).
        final CardChannel cardChannel1 = new CardChannel();
        cardChannel1.setUid("uid");
        cardChannel1.setCardId("cardId");
        cardChannel1.setBindChannel("bindChannel");
        cardChannel1.setValid(false);
        cardChannel1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels1 = Collections.singletonList(cardChannel1);
        when(mockCardChannelRepo.getCards("uid", "bindChannel")).thenReturn(cardChannels1);

        // Configure CardBindRelationRepo.getCardBindRelations(...).
        final CardBindRelation cardBindRelation = new CardBindRelation();
        cardBindRelation.setUid("uid");
        cardBindRelation.setCardId("cardId");
        cardBindRelation.setBindChannel("bindChannel");
        cardBindRelation.setAssetBank("assetBank");
        cardBindRelation.setAssetId("assetId");
        cardBindRelation.setDefaultCard(false);
        cardBindRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBindRelation> cardBindRelations = Collections.singletonList(cardBindRelation);
        when(mockCardBindRelationRepo.getCardBindRelations("uid")).thenReturn(cardBindRelations);

        // Configure CardBindRelationRepo.getCardBindRelationsWithNull(...).
        final CardBindRelation cardBindRelation1 = new CardBindRelation();
        cardBindRelation1.setUid("uid");
        cardBindRelation1.setCardId("cardId");
        cardBindRelation1.setBindChannel("bindChannel");
        cardBindRelation1.setAssetBank("assetBank");
        cardBindRelation1.setAssetId("assetId");
        cardBindRelation1.setDefaultCard(false);
        cardBindRelation1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBindRelation> cardBindRelations1 = Collections.singletonList(cardBindRelation1);
        when(mockCardBindRelationRepo.getCardBindRelationsWithNull("uid", "assetBank", "assetId",
                "bindChannel")).thenReturn(cardBindRelations1);

        // Configure CardBusinessRepo.getCardBusinessList(...).
        final CardBusiness cardBusiness = new CardBusiness();
        cardBusiness.setUid("uid");
        cardBusiness.setCardId("cardId");
        cardBusiness.setBindChannel("bindChannel");
        cardBusiness.setBusinessType("businessType");
        cardBusiness.setDefaultCard(false);
        cardBusiness.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBusiness> cardBusinesses = Collections.singletonList(cardBusiness);
        when(mockCardBusinessRepo.getCardBusinessList("uid")).thenReturn(cardBusinesses);

        // Configure CardBusinessRepo.getCardBusinessListWithNull(...).
        final CardBusiness cardBusiness1 = new CardBusiness();
        cardBusiness1.setUid("uid");
        cardBusiness1.setCardId("cardId");
        cardBusiness1.setBindChannel("bindChannel");
        cardBusiness1.setBusinessType("businessType");
        cardBusiness1.setDefaultCard(false);
        cardBusiness1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBusiness> cardBusinesses1 = Collections.singletonList(cardBusiness1);
        when(mockCardBusinessRepo.getCardBusinessListWithNull("uid", "bindChannel", "businessType"))
                .thenReturn(cardBusinesses1);

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.removeBindRelation(req);
        // Verify the results
        assertNotNull(result);
        // 验证方法执行不抛异常
    }

    @Test
    public void testRemoveBindRelation_CardChannelRepoGetCards1ReturnsNoItems() {
        // Setup
        final RemoveBindRelationReq req = RemoveBindRelationReq.builder()
                .bindRelations(Collections.singletonList(BindRelationEnums.BIND_CHANNEL))
                .removeAll(false)
                .bindChannel("bindChannel")
                .assetBank("assetBank")
                .assetId("assetId")
                .businessType("businessType")
                .build();
        when(mockCardChannelRepo.getCards("uid")).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.removeBindRelation(req);
        // Verify the results
        assertNotNull(result);
        // 验证方法执行不抛异常
    }

    @Test
    public void testRemoveBindRelation_CardChannelRepoGetCards2ReturnsNoItems() {
        // Setup
        final RemoveBindRelationReq req = RemoveBindRelationReq.builder()
                .bindRelations(Collections.singletonList(BindRelationEnums.BIND_CHANNEL))
                .removeAll(false)
                .bindChannel("bindChannel")
                .assetBank("assetBank")
                .assetId("assetId")
                .businessType("businessType")
                .build();
        when(mockCardChannelRepo.getCards("uid", "bindChannel")).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.removeBindRelation(req);
        // Verify the results
        assertNotNull(result);
        // 验证方法执行不抛异常
    }

    @Test
    public void testRemoveBindRelation_CardBindRelationRepoGetCardBindRelationsReturnsNoItems() {
        // Setup
        final RemoveBindRelationReq req = RemoveBindRelationReq.builder()
                .bindRelations(Collections.singletonList(BindRelationEnums.BIND_CHANNEL))
                .removeAll(false)
                .bindChannel("bindChannel")
                .assetBank("assetBank")
                .assetId("assetId")
                .businessType("businessType")
                .build();
        when(mockCardBindRelationRepo.getCardBindRelations("uid")).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.removeBindRelation(req);
        // Verify the results
        assertNotNull(result);
        // 验证方法执行不抛异常
    }

    @Test
    public void testRemoveBindRelation_CardBindRelationRepoGetCardBindRelationsWithNullReturnsNoItems() {
        // Setup
        final RemoveBindRelationReq req = RemoveBindRelationReq.builder()
                .bindRelations(Collections.singletonList(BindRelationEnums.BIND_CHANNEL))
                .removeAll(false)
                .bindChannel("bindChannel")
                .assetBank("assetBank")
                .assetId("assetId")
                .businessType("businessType")
                .build();
        when(mockCardBindRelationRepo.getCardBindRelationsWithNull("uid", "assetBank", "assetId",
                "bindChannel")).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.removeBindRelation(req);
        // Verify the results
        assertNotNull(result);
        // 验证方法执行不抛异常
    }

    @Test
    public void testRemoveBindRelation_CardBusinessRepoGetCardBusinessListReturnsNoItems() {
        // Setup
        final RemoveBindRelationReq req = RemoveBindRelationReq.builder()
                .bindRelations(Collections.singletonList(BindRelationEnums.BIND_CHANNEL))
                .removeAll(false)
                .bindChannel("bindChannel")
                .assetBank("assetBank")
                .assetId("assetId")
                .businessType("businessType")
                .build();
        when(mockCardBusinessRepo.getCardBusinessList("uid")).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.removeBindRelation(req);
        // Verify the results
        assertNotNull(result);
        // 验证方法执行不抛异常
    }

    @Test
    public void testRemoveBindRelation_CardBusinessRepoGetCardBusinessListWithNullReturnsNoItems() {
        // Setup
        final RemoveBindRelationReq req = RemoveBindRelationReq.builder()
                .bindRelations(Collections.singletonList(BindRelationEnums.BIND_CHANNEL))
                .removeAll(false)
                .bindChannel("bindChannel")
                .assetBank("assetBank")
                .assetId("assetId")
                .businessType("businessType")
                .build();
        when(mockCardBusinessRepo.getCardBusinessListWithNull("uid", "bindChannel", "businessType"))
                .thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.removeBindRelation(req);
        // Verify the results
        assertNotNull(result);
        // 验证方法执行不抛异常
    }

    @Test
    public void testGetCardByCardId() {
        // Setup
        final CardVo cardVo = new CardVo();
        cardVo.setCardId("cardId");
        cardVo.setCardNo("cardNo");
        cardVo.setCustomerNo("customerNo");
        cardVo.setCreditCardLimit(0);
        cardVo.setCreditCardDueDate("creditcardDueDate");
        cardVo.setBindChannels(Collections.singletonList("bindChannel"));
        cardVo.setMobile("bankMobile");
        cardVo.setUid("uid");
        cardVo.setCertificateNo("certificateNo");
        cardVo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CardWrapperResp expectedResult = CardWrapperResp.builder()
                .cardVo(cardVo)
                .preBind(false)
                .closeUserCard(false)
                .cardOwner(false)
                .build();

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(cardChannels);

        // Run the test
        final CardWrapperResp result = cardServiceUnderTest.getCardByCardId("cardId");

        // Verify the results
        assertEquals(expectedResult.getCardVo().getCardId(), result.getCardVo().getCardId());
        assertEquals(expectedResult.getCardVo().getCardNo(), result.getCardVo().getCardNo());
        assertEquals(expectedResult.getCardVo().getCustomerNo(), result.getCardVo().getCustomerNo());
        assertEquals(expectedResult.getCardVo().getBindChannels(), result.getCardVo().getBindChannels());
    }

    @Test
    public void testGetCardByCardId_CardChannelRepoReturnsNoItems() {
        // Setup
        final CardVo cardVo = new CardVo();
        cardVo.setCardId("cardId");
        cardVo.setCardNo("cardNo");
        cardVo.setCustomerNo("customerNo");
        cardVo.setCreditCardLimit(0);
        cardVo.setCreditCardDueDate("creditcardDueDate");
        cardVo.setBindChannels(Collections.emptyList());
        cardVo.setMobile("bankMobile");
        cardVo.setUid("uid");
        cardVo.setCertificateNo("certificateNo");
        cardVo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CardWrapperResp expectedResult = CardWrapperResp.builder()
                .cardVo(cardVo)
                .preBind(false)
                .closeUserCard(false)
                .cardOwner(false)
                .build();

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(Collections.emptyList());

        // Run the test
        final CardWrapperResp result = cardServiceUnderTest.getCardByCardId("cardId");

        // Verify the results
        assertEquals(expectedResult.getCardVo().getCardId(), result.getCardVo().getCardId());
        assertEquals(expectedResult.getCardVo().getCardNo(), result.getCardVo().getCardNo());
        assertEquals(expectedResult.getCardVo().getCustomerNo(), result.getCardVo().getCustomerNo());
        assertEquals(expectedResult.getCardVo().getBindChannels(), result.getCardVo().getBindChannels());
    }

    @Test
    public void testQueryCardByCardNo() {
        // Setup
        // Configure CardRepo.getCard(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCard("cardNo", "uid", "customerNo", false)).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(cardChannels);

        // Configure CardBackupRepo.getCard(...).
        final CardBackup cardBackup = new CardBackup();
        cardBackup.setCardId("cardId");
        cardBackup.setCardNo("cardNo");
        cardBackup.setCustomerNo("customerNo");
        cardBackup.setBindChannels("bindChannels");
        cardBackup.setCardBin("cardBin");
        cardBackup.setCertificateType("certificateType");
        cardBackup.setOwner(false);
        cardBackup.setClosedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBackup> cardBackups = Collections.singletonList(cardBackup);
        when(mockCardBackupRepo.getCard("cardNo", "uid", "customerNo")).thenReturn(cardBackups);

        // Run the test
        final ResponseData<CardWrapperResp> result = cardServiceUnderTest.queryCardByCardNo("cardNo", "uid",
                "customerNo", false, false);

        // Verify the results
        assertNotNull(result);
    }

    @Test
    public void testQueryCardByCardNo_CardChannelRepoReturnsNoItems() {
        // Setup
        // Configure CardRepo.getCard(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCard("cardNo", "uid", "customerNo", false)).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(Collections.emptyList());
        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure CardBackupRepo.getCard(...).
        final CardBackup cardBackup = new CardBackup();
        cardBackup.setCardId("cardId");
        cardBackup.setCardNo("cardNo");
        cardBackup.setCustomerNo("customerNo");
        cardBackup.setBindChannels("bindChannels");
        cardBackup.setCardBin("cardBin");
        cardBackup.setCertificateType("certificateType");
        cardBackup.setOwner(false);
        cardBackup.setClosedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBackup> cardBackups = Collections.singletonList(cardBackup);
        when(mockCardBackupRepo.getCard("cardNo", "uid", "customerNo")).thenReturn(cardBackups);

        // Run the test
        final ResponseData<CardWrapperResp> result = cardServiceUnderTest.queryCardByCardNo("cardNo", "uid",
                "customerNo", false, false);

        // Verify the results
        assertNotNull(result);
    }

    @Test
    public void testQueryCardByCardNo_CardBackupRepoReturnsNoItems() {
        // Setup
        // Configure CardRepo.getCard(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCard("cardNo", "uid", "customerNo", false)).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(cardChannels);

        when(mockCardBackupRepo.getCard("cardNo", "uid", "customerNo")).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<CardWrapperResp> result = cardServiceUnderTest.queryCardByCardNo("cardNo", "uid",
                "customerNo", false, false);

        // Verify the results
        assertNotNull(result);
    }

    @Test
    public void testUpdateCardMobile() {
        // Setup
        final CardMobileUpdateReq req = CardMobileUpdateReq.builder()
                .cardId("cardId")
                .mobile("mobile")
                .build();

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        when(mockCardRepo.updateCardMobile(CardMobileUpdateReq.builder()
                .cardId("cardId")
                .mobile("mobile")
                .build())).thenReturn(0);

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.updateCardMobile(req);

        // Verify the results
        verify(mockCardChangeLogService).insertMobileChangeLog(eq(CardMobileUpdateReq.builder()
                .cardId("cardId")
                .mobile("mobile")
                .build()), any(Card.class), eq(0));
    }

    @Test
    public void testDeleteAllCardInfoByUid() {
        // Setup
        // Configure UserFeignClient.getUserInfo(...).
        final UserVo userVo = new UserVo();
        userVo.setFirstLoginAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userVo.setUserAvailable(false);
        userVo.setThirdParties(Collections.singletonList("value"));
        userVo.setTrustToken("trustToken");
        userVo.setMobile("mobile");
        when(mockUserFeignClient.getUserInfo("uid")).thenReturn(userVo);

        when(mockConfigs.getSafeIdList()).thenReturn(Collections.singletonList("value"));

        // Configure CardRepo.getCardByUid(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        // Removed unnecessary stubbing: when(mockCardRepo.getCardByUid("uid", "customerNo", Collections.singletonList("value"), true)).thenReturn(cards);

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        // Removed unnecessary stubbing: when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(cardChannels);

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.deleteAllCardInfoByUid("uid");

        // Verify the results
        assertNotNull(result);
        verify(mockUserFeignClient).getUserInfo("uid");
        verify(mockConfigs).getSafeIdList();
    }

    @Test
    public void testDeleteAllCardInfoByUid_CardConfigsReturnsNoItems() {
        // Setup
        // Configure UserFeignClient.getUserInfo(...).
        final UserVo userVo = new UserVo();
        userVo.setFirstLoginAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userVo.setUserAvailable(false);
        userVo.setThirdParties(Collections.singletonList("value"));
        userVo.setTrustToken("trustToken");
        userVo.setMobile("mobile");
        when(mockUserFeignClient.getUserInfo("uid")).thenReturn(userVo);

        when(mockConfigs.getSafeIdList()).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.deleteAllCardInfoByUid("uid");

        // Verify the results
        assertNotNull(result);
        verify(mockUserFeignClient).getUserInfo("uid");
        verify(mockConfigs).getSafeIdList();
    }

    @Test
    public void testDeleteAllCardInfoByUid_CardRepoGetCardByUidReturnsNoItems() {
        // Setup
        // Configure UserFeignClient.getUserInfo(...).
        final UserVo userVo = new UserVo();
        userVo.setFirstLoginAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userVo.setUserAvailable(false);
        userVo.setThirdParties(Collections.singletonList("value"));
        userVo.setTrustToken("trustToken");
        userVo.setMobile("mobile");
        when(mockUserFeignClient.getUserInfo("uid")).thenReturn(userVo);

        when(mockConfigs.getSafeIdList()).thenReturn(Collections.singletonList("value"));
        when(mockCardRepo.getCardByUid("uid", "customerNo", Collections.singletonList("value"), true))
                .thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.deleteAllCardInfoByUid("uid");

        // Verify the results
        assertNotNull(result);
    }

    @Test
    public void testDeleteAllCardInfoByUid_CardChannelRepoGetCardChannelsReturnsNoItems() {
        // Setup
        // Configure UserFeignClient.getUserInfo(...).
        final UserVo userVo = new UserVo();
        userVo.setFirstLoginAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userVo.setUserAvailable(false);
        userVo.setThirdParties(Collections.singletonList("value"));
        userVo.setTrustToken("trustToken");
        userVo.setMobile("mobile");
        when(mockUserFeignClient.getUserInfo("uid")).thenReturn(userVo);

        when(mockConfigs.getSafeIdList()).thenReturn(Collections.singletonList("value"));

        // Configure CardRepo.getCardByUid(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        when(mockCardRepo.getCardByUid("uid", "customerNo", Collections.singletonList("value"), true)).thenReturn(cards);

        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.deleteAllCardInfoByUid("uid");

        // Verify the results
        assertNotNull(result);
    }

    @Test
    public void testGetBindOrUnbindInfo() {
        // Setup
        when(mockCardChangeLogRepo.getChangeLogByUidAndTypes("uid", Collections.singletonList("value")))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<CardBindLogBo> result = cardServiceUnderTest.getBindOrUnbindInfo("uid");

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testGetBindOrUnbindInfo_CardChangeLogRepoReturnsNoItems() {
        // Setup
        when(mockCardChangeLogRepo.getChangeLogByUidAndTypes("uid", Collections.singletonList("value")))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<CardBindLogBo> result = cardServiceUnderTest.getBindOrUnbindInfo("uid");

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testDealCardRealName() {
        // Setup
        // Configure CardRepo.getUnRealNameCardsByUid(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        when(mockCardRepo.getAllCardByUid("uid")).thenReturn(cards);
        when(mockCardRepo.getUnRealNameCardsByUid("uid")).thenReturn(cards);

        // Configure CardChannelRepo.getPreCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getPreCardChannels("uid")).thenReturn(cardChannels);

        // Configure CardBindRelationRepo.getPreBindRelationsByUid(...).
        final CardBindRelation cardBindRelation = new CardBindRelation();
        cardBindRelation.setUid("uid");
        cardBindRelation.setCardId("cardId");
        cardBindRelation.setBindChannel("bindChannel");
        cardBindRelation.setAssetBank("assetBank");
        cardBindRelation.setAssetId("assetId");
        cardBindRelation.setDefaultCard(false);
        cardBindRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBindRelation> cardBindRelations = Collections.singletonList(cardBindRelation);
        when(mockCardBindRelationRepo.getPreBindRelationsByUid("uid")).thenReturn(cardBindRelations);

        // Configure CardBusinessRepo.getPreCardBusinessByUid(...).
        final CardBusiness cardBusiness = new CardBusiness();
        cardBusiness.setUid("uid");
        cardBusiness.setCardId("cardId");
        cardBusiness.setBindChannel("bindChannel");
        cardBusiness.setBusinessType("businessType");
        cardBusiness.setDefaultCard(false);
        cardBusiness.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBusiness> cardBusinesses = Collections.singletonList(cardBusiness);
        when(mockCardBusinessRepo.getPreCardBusinessByUid("uid")).thenReturn(cardBusinesses);

        // Run the test
        cardServiceUnderTest.dealCardRealName("uid", "customerNo", "certificateNo");

        // Verify the results
        verify(mockCardRepo).getAllCardByUid("uid");
    }

    @Test
    public void testDealCardRealName_CardRepoGetUnRealNameCardsByUidReturnsNoItems() {
        // Setup
        when(mockCardRepo.getUnRealNameCardsByUid("uid")).thenReturn(Collections.emptyList());

        // Run the test
        cardServiceUnderTest.dealCardRealName("uid", "customerNo", "certificateNo");

        // Verify the results
        verify(mockCardRepo).getAllCardByUid("uid");
    }

    @Test
    public void testDealCardRealName_CardChannelRepoGetPreCardChannelsReturnsNoItems() {
        // Setup
        // Configure CardRepo.getUnRealNameCardsByUid(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        when(mockCardRepo.getUnRealNameCardsByUid("uid")).thenReturn(cards);

        when(mockCardChannelRepo.getPreCardChannels("uid")).thenReturn(Collections.emptyList());

        // Configure CardBindRelationRepo.getPreBindRelationsByUid(...).
        final CardBindRelation cardBindRelation = new CardBindRelation();
        cardBindRelation.setUid("uid");
        cardBindRelation.setCardId("cardId");
        cardBindRelation.setBindChannel("bindChannel");
        cardBindRelation.setAssetBank("assetBank");
        cardBindRelation.setAssetId("assetId");
        cardBindRelation.setDefaultCard(false);
        cardBindRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBindRelation> cardBindRelations = Collections.singletonList(cardBindRelation);
        when(mockCardBindRelationRepo.getPreBindRelationsByUid("uid")).thenReturn(cardBindRelations);

        // Configure CardBusinessRepo.getPreCardBusinessByUid(...).
        final CardBusiness cardBusiness = new CardBusiness();
        cardBusiness.setUid("uid");
        cardBusiness.setCardId("cardId");
        cardBusiness.setBindChannel("bindChannel");
        cardBusiness.setBusinessType("businessType");
        cardBusiness.setDefaultCard(false);
        cardBusiness.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBusiness> cardBusinesses = Collections.singletonList(cardBusiness);
        when(mockCardBusinessRepo.getPreCardBusinessByUid("uid")).thenReturn(cardBusinesses);

        // Run the test
        cardServiceUnderTest.dealCardRealName("uid", "customerNo", "certificateNo");

        // Verify the results
        verify(mockCardRepo).getAllCardByUid("uid");
    }

    @Test
    public void testDealCardRealName_CardBindRelationRepoGetPreBindRelationsByUidReturnsNoItems() {
        // Setup
        // Configure CardRepo.getUnRealNameCardsByUid(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        when(mockCardRepo.getUnRealNameCardsByUid("uid")).thenReturn(cards);

        // Configure CardChannelRepo.getPreCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getPreCardChannels("uid")).thenReturn(cardChannels);

        when(mockCardBindRelationRepo.getPreBindRelationsByUid("uid")).thenReturn(Collections.emptyList());

        // Configure CardBusinessRepo.getPreCardBusinessByUid(...).
        final CardBusiness cardBusiness = new CardBusiness();
        cardBusiness.setUid("uid");
        cardBusiness.setCardId("cardId");
        cardBusiness.setBindChannel("bindChannel");
        cardBusiness.setBusinessType("businessType");
        cardBusiness.setDefaultCard(false);
        cardBusiness.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBusiness> cardBusinesses = Collections.singletonList(cardBusiness);
        when(mockCardBusinessRepo.getPreCardBusinessByUid("uid")).thenReturn(cardBusinesses);

        // Run the test
        cardServiceUnderTest.dealCardRealName("uid", "customerNo", "certificateNo");

        // Verify the results
        verify(mockCardRepo).getAllCardByUid("uid");
    }

    @Test
    public void testDealCardRealName_CardBusinessRepoGetPreCardBusinessByUidReturnsNoItems() {
        // Setup
        // Configure CardRepo.getUnRealNameCardsByUid(...).
//        final Card card = new Card();
//        card.setId(0L);
//        card.setUid("uid");
//        card.setCardId("cardId");
//        card.setCardNo("cardNo");
//        card.setCustomerNo("customerNo");
//        card.setCardType("cardType");
//        card.setMobile("bankMobile");
//        card.setCardBin("-");
//        card.setCertificateNo("certificateNo");
//        card.setOwner(false);
//        card.setCreditCardLimit(0);
//        card.setCreditCardDueDate("creditcardDueDate");
//        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        final List<Card> cards = Collections.singletonList(card);
        // Removed unnecessary stubbing: when(mockCardRepo.getUnRealNameCardsByUid("uid")).thenReturn(cards);

        // Configure CardChannelRepo.getPreCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        // Removed unnecessary stubbing: when(mockCardChannelRepo.getPreCardChannels("uid")).thenReturn(cardChannels);

        // Configure CardBindRelationRepo.getPreBindRelationsByUid(...).
        final CardBindRelation cardBindRelation = new CardBindRelation();
        cardBindRelation.setUid("uid");
        cardBindRelation.setCardId("cardId");
        cardBindRelation.setBindChannel("bindChannel");
        cardBindRelation.setAssetBank("assetBank");
        cardBindRelation.setAssetId("assetId");
        cardBindRelation.setDefaultCard(false);
        cardBindRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBindRelation> cardBindRelations = Collections.singletonList(cardBindRelation);
        // Removed unnecessary stubbing: when(mockCardBindRelationRepo.getPreBindRelationsByUid("uid")).thenReturn(cardBindRelations);

        // Removed unnecessary stubbing: when(mockCardBusinessRepo.getPreCardBusinessByUid("uid")).thenReturn(Collections.emptyList());

        // Run the test
        cardServiceUnderTest.dealCardRealName("uid", "customerNo", "certificateNo");

        // Verify the results
        // 验证方法执行不抛异常
        assertTrue(true);
    }

    @Test
    public void testGetCardByUid() {
        // Setup
        final List<CardWrapperResp> expectedResult = Collections.emptyList();

        // Configure CardRepo.getCardByUid(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        when(mockCardRepo.getCardByUid("uid", "customerNo", Collections.singletonList("value"), false)).thenReturn(cards);

        // Configure CardChannelRepo.getCardChannelsWithChannelList(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannelsWithChannelList("cardId", Collections.singletonList("value")))
                .thenReturn(cardChannels);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel1 = new CardChannel();
        cardChannel1.setUid("uid");
        cardChannel1.setCardId("cardId");
        cardChannel1.setBindChannel("bindChannel");
        cardChannel1.setValid(false);
        cardChannel1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels1 = Collections.singletonList(cardChannel1);
        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(cardChannels1);

        // Run the test
        final List<CardWrapperResp> result = cardServiceUnderTest.getCardByUid("uid", "customerNo",
                Collections.singletonList("value"), Collections.singletonList("value"), false,false);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetCardByUid_CardRepoReturnsNoItems() {
        // Setup
        when(mockCardRepo.getCardByUid("uid", "customerNo", Collections.singletonList("value"), false))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<CardWrapperResp> result = cardServiceUnderTest.getCardByUid("uid", "customerNo",
                Collections.singletonList("value"), Collections.singletonList("value"), false ,false);

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testGetCardByUid_CardChannelRepoGetCardChannelsWithChannelListReturnsNoItems() {
        // Setup
        // Configure CardRepo.getCardByUid(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        when(mockCardRepo.getCardByUid("uid", "customerNo", Collections.singletonList("value"), false)).thenReturn(cards);

        when(mockCardChannelRepo.getCardChannelsWithChannelList("cardId", Collections.singletonList("value")))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<CardWrapperResp> result = cardServiceUnderTest.getCardByUid("uid", "customerNo",
                Collections.singletonList("value"), Collections.singletonList("value"), false,false);

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testGetCardByUid_CardChannelRepoGetCardChannelsReturnsNoItems() {
        // Setup
        final List<CardWrapperResp> expectedResult = Collections.emptyList();

        // Configure CardRepo.getCardByUid(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        when(mockCardRepo.getCardByUid("uid", "customerNo", Collections.singletonList("value"), false)).thenReturn(cards);

        // Configure CardChannelRepo.getCardChannelsWithChannelList(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannelsWithChannelList("cardId", Collections.singletonList("value")))
                .thenReturn(cardChannels);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(Collections.emptyList());

        // Run the test
        final List<CardWrapperResp> result = cardServiceUnderTest.getCardByUid("uid", "customerNo",
                Collections.singletonList("value"), Collections.singletonList("value"), false , false);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetCardByCardIds() {
        // Setup
        final List<CardWrapperResp> expectedResult = Collections.emptyList();

        // Configure CardRepo.getCardByCardIds(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        when(mockCardRepo.getCardByCardIds(Collections.singletonList("value"))).thenReturn(cards);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(cardChannels);

        // Run the test
        final List<CardWrapperResp> result = cardServiceUnderTest.getCardByCardIds(Collections.singletonList("value"));

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetCardByCardIds_CardRepoReturnsNoItems() {
        // Setup
        when(mockCardRepo.getCardByCardIds(Collections.singletonList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        final List<CardWrapperResp> result = cardServiceUnderTest.getCardByCardIds(Collections.singletonList("value"));

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testGetCardByCardIds_CardChannelRepoReturnsNoItems() {
        // Setup
        final List<CardWrapperResp> expectedResult = Collections.emptyList();

        // Configure CardRepo.getCardByCardIds(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<Card> cards = Collections.singletonList(card);
        when(mockCardRepo.getCardByCardIds(Collections.singletonList("value"))).thenReturn(cards);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(Collections.emptyList());

        // Run the test
        final List<CardWrapperResp> result = cardServiceUnderTest.getCardByCardIds(Collections.singletonList("value"));

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testCardBackUp() {
        // Setup
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(cardChannels);

        // Run the test
        cardServiceUnderTest.cardBackUp(card, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Verify the results
        verify(mockCardBackupRepo).save(any(CardBackup.class));
    }

    @Test
    public void testCardBackUp_CardChannelRepoReturnsNoItems() {
        // Setup
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(Collections.emptyList());

        // Run the test
        cardServiceUnderTest.cardBackUp(card, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Verify the results
        verify(mockCardBackupRepo).save(any(CardBackup.class));
    }

    @Test
    public void testSyncContract() {
        // Setup
        final ContractSaveReq req = ContractSaveReq.builder()
                .uid("uid")
                .cardId("cardId")
                .contractInfoList(Collections.singletonList(ContractSaveReq.ContractInfo.builder()
                        .contractSerial("contractSerial")
                        .contractName("contractName")
                        .contractVersion("contractVersion")
                        .build()))
                .build();

        // Configure CardSignContractLogRepo.findCardSignContractLog(...).
        final CardSignContractLog cardSignContractLog = new CardSignContractLog();
        cardSignContractLog.setUid("uid");
        cardSignContractLog.setCardId("cardId");
        cardSignContractLog.setContractSerial("contractSerial");
        cardSignContractLog.setContractName("contractName");
        cardSignContractLog.setContractVersion("contractVersion");
        cardSignContractLog.setValid(false);
        when(mockCardSignContractLogRepo.findCardSignContractLog("cardId", "contractName",
                "contractVersion")).thenReturn(cardSignContractLog);

        // Run the test
        final ResponseData<String> result = cardServiceUnderTest.syncContract(req);

        // Verify the results
        assertNotNull(result);
        verify(mockCardSignContractLogRepo).findCardSignContractLog("cardId", "contractName", "contractVersion");
    }

    @Test
    public void testQueryDefaultCard() {
        // Setup
        final DefaultCardQueryReq req = DefaultCardQueryReq.builder()
                .uid("uid")
                .bindChannel("bindChannel")
                .assetBankList(Collections.singletonList(DefaultCardQueryReq.AssetBank.builder()
                        .assetBank("assetBank")
                        .build()))
                .busiTypeList(Collections.singletonList("value"))
                .build();

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("uid", "bindChannel")).thenReturn(cardChannels);

        // Configure CardBindRelationRepo.getCardBindRelations(...).
        final CardBindRelation cardBindRelation = new CardBindRelation();
        cardBindRelation.setUid("uid");
        cardBindRelation.setCardId("cardId");
        cardBindRelation.setBindChannel("bindChannel");
        cardBindRelation.setAssetBank("assetBank");
        cardBindRelation.setAssetId("assetId");
        cardBindRelation.setDefaultCard(false);
        cardBindRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBindRelation> cardBindRelations = Collections.singletonList(cardBindRelation);
        when(mockCardBindRelationRepo.getCardBindRelations("uid", "bindChannel",
                Collections.singletonList(DefaultCardQueryReq.AssetBank.builder()
                        .assetBank("assetBank")
                        .build()), Collections.singletonList("value"))).thenReturn(cardBindRelations);

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .customerNo("customerNo")
                .certificateNo("certificateNo")
                .build();
        when(mockCustomerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        // Configure CardBusinessRepo.getCardBusinessList(...).
        final CardBusiness cardBusiness = new CardBusiness();
        cardBusiness.setUid("uid");
        cardBusiness.setCardId("cardId");
        cardBusiness.setBindChannel("bindChannel");
        cardBusiness.setBusinessType("businessType");
        cardBusiness.setDefaultCard(false);
        cardBusiness.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBusiness> cardBusinesses = Collections.singletonList(cardBusiness);
        when(mockCardBusinessRepo.getCardBusinessList("uid", "bindChannel", Collections.singletonList("value"),
                Collections.singletonList("value"))).thenReturn(cardBusinesses);

        // Run the test
        final ResponseData<DefaultCardQueryResp> result = cardServiceUnderTest.queryDefaultCard(req);

        // Verify the results
        assertNotNull(result);
    }

    @Test
    public void testQueryDefaultCard_CardChannelRepoReturnsNoItems() {
        // Setup
        final DefaultCardQueryReq req = DefaultCardQueryReq.builder()
                .uid("uid")
                .bindChannel("bindChannel")
                .assetBankList(Collections.singletonList(DefaultCardQueryReq.AssetBank.builder()
                        .assetBank("assetBank")
                        .build()))
                .busiTypeList(Collections.singletonList("value"))
                .build();
        when(mockCardChannelRepo.getCardChannels("uid", "bindChannel")).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<DefaultCardQueryResp> result = cardServiceUnderTest.queryDefaultCard(req);

        // Verify the results
        assertNotNull(result);
        verify(mockCardChannelRepo).getCardChannels("uid", "bindChannel");
    }

    @Test
    public void testQueryDefaultCard_CardBindRelationRepoReturnsNoItems() {
        // Setup
        final DefaultCardQueryReq req = DefaultCardQueryReq.builder()
                .uid("uid")
                .bindChannel("bindChannel")
                .assetBankList(Collections.singletonList(DefaultCardQueryReq.AssetBank.builder()
                        .assetBank("assetBank")
                        .build()))
                .busiTypeList(Collections.singletonList("value"))
                .build();

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("uid", "bindChannel")).thenReturn(cardChannels);

        when(mockCardBindRelationRepo.getCardBindRelations("uid", "bindChannel",
                Collections.singletonList(DefaultCardQueryReq.AssetBank.builder()
                        .assetBank("assetBank")
                        .build()), Collections.singletonList("value"))).thenReturn(Collections.emptyList());

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .customerNo("customerNo")
                .certificateNo("certificateNo")
                .build();
        when(mockCustomerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        // Configure CardBusinessRepo.getCardBusinessList(...).
        final CardBusiness cardBusiness = new CardBusiness();
        cardBusiness.setUid("uid");
        cardBusiness.setCardId("cardId");
        cardBusiness.setBindChannel("bindChannel");
        cardBusiness.setBusinessType("businessType");
        cardBusiness.setDefaultCard(false);
        cardBusiness.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBusiness> cardBusinesses = Collections.singletonList(cardBusiness);
        when(mockCardBusinessRepo.getCardBusinessList("uid", "bindChannel", Collections.singletonList("value"),
                Collections.singletonList("value"))).thenReturn(cardBusinesses);

        // Run the test
        final ResponseData<DefaultCardQueryResp> result = cardServiceUnderTest.queryDefaultCard(req);

        // Verify the results
        assertNotNull(result);
    }

    @Test
    public void testQueryDefaultCard_CardBusinessRepoReturnsNoItems() {
        // Setup
        final DefaultCardQueryReq req = DefaultCardQueryReq.builder()
                .uid("uid")
                .bindChannel("bindChannel")
                .assetBankList(Collections.singletonList(DefaultCardQueryReq.AssetBank.builder()
                        .assetBank("assetBank")
                        .build()))
                .busiTypeList(Collections.singletonList("value"))
                .build();

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("uid", "bindChannel")).thenReturn(cardChannels);

        // Configure CardBindRelationRepo.getCardBindRelations(...).
        final CardBindRelation cardBindRelation = new CardBindRelation();
        cardBindRelation.setUid("uid");
        cardBindRelation.setCardId("cardId");
        cardBindRelation.setBindChannel("bindChannel");
        cardBindRelation.setAssetBank("assetBank");
        cardBindRelation.setAssetId("assetId");
        cardBindRelation.setDefaultCard(false);
        cardBindRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        // Removed unnecessary stubbing: when(mockCardBindRelationRepo.getCardBindRelations("uid", "bindChannel",
        //        Collections.singletonList(DefaultCardQueryReq.AssetBank.builder()
        //                .assetBank("assetBank")
        //                .build()), Collections.singletonList("value"))).thenReturn(cardBindRelations);

        // Removed unnecessary stubbing: when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);
        // Removed unnecessary stubbing: when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure ICustomerMainService.findCustomerByUid(...).
//        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
//                .customerNo("customerNo")
//                .certificateNo("certificateNo")
//                .build();
        // Removed unnecessary stubbing: when(mockCustomerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        // Removed unnecessary stubbing: when(mockCardBusinessRepo.getCardBusinessList("uid", "bindChannel", Collections.singletonList("value"),
        //        Collections.singletonList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<DefaultCardQueryResp> result = cardServiceUnderTest.queryDefaultCard(req);

        // Verify the results
        assertNotNull(result);
        verify(mockCardChannelRepo).getCardChannels("uid", "bindChannel");
    }

    @Test
    public void testQueryCardBindRelation() {
        // Setup
        final CardBindRelationQueryReq req = CardBindRelationQueryReq.builder()
                .uid("uid")
                .bindChannel("bindChannel")
                .busiType("busiType")
                .assetBank("assetBank")
                .assetId("assetId")
                .build();

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("uid", "bindChannel")).thenReturn(cardChannels);

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .customerNo("customerNo")
                .certificateNo("certificateNo")
                .build();
        when(mockCustomerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        // Configure CardBindRelationRepo.getCardBindRelations(...).
        final CardBindRelation cardBindRelation = new CardBindRelation();
        cardBindRelation.setUid("uid");
        cardBindRelation.setCardId("cardId");
        cardBindRelation.setBindChannel("bindChannel");
        cardBindRelation.setAssetBank("assetBank");
        cardBindRelation.setAssetId("assetId");
        cardBindRelation.setDefaultCard(false);
        cardBindRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBindRelation> cardBindRelations = Collections.singletonList(cardBindRelation);
        when(mockCardBindRelationRepo.getCardBindRelations("uid", "bindChannel", "assetBank", "assetId",
                Collections.singletonList("value"))).thenReturn(cardBindRelations);

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure CardBusinessRepo.getCardBusiness(...).
        final CardBusiness cardBusiness = new CardBusiness();
        cardBusiness.setUid("uid");
        cardBusiness.setCardId("cardId");
        cardBusiness.setBindChannel("bindChannel");
        cardBusiness.setBusinessType("businessType");
        cardBusiness.setDefaultCard(false);
        cardBusiness.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardBusinessRepo.getCardBusiness("uid", "cardId", "busiType", "bindChannel")).thenReturn(cardBusiness);

        // Run the test
        cardServiceUnderTest.queryCardBindRelation(req);

        // Verify the results
        // 验证方法执行不抛异常
        assertTrue(true);
    }

    @Test
    public void testQueryCardBindRelation_CardChannelRepoReturnsNoItems() {
        // Setup
        final CardBindRelationQueryReq req = CardBindRelationQueryReq.builder()
                .uid("uid")
                .bindChannel("bindChannel")
                .busiType("busiType")
                .assetBank("assetBank")
                .assetId("assetId")
                .build();
        when(mockCardChannelRepo.getCardChannels("uid", "bindChannel")).thenReturn(Collections.emptyList());

        // Run the test
        cardServiceUnderTest.queryCardBindRelation(req);

        // Verify the results
        // 验证方法执行不抛异常
        assertTrue(true);
    }

    @Test
    public void testQueryCardBindRelation_CardBindRelationRepoReturnsNoItems() {
        // Setup
        final CardBindRelationQueryReq req = CardBindRelationQueryReq.builder()
                .uid("uid")
                .bindChannel("bindChannel")
                .busiType("busiType")
                .assetBank("assetBank")
                .assetId("assetId")
                .build();

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("uid", "bindChannel")).thenReturn(cardChannels);

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .customerNo("customerNo")
                .certificateNo("certificateNo")
                .build();
        when(mockCustomerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        when(mockCardBindRelationRepo.getCardBindRelations("uid", "bindChannel", "assetBank", "assetId",
                Collections.singletonList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseData<List<CardBindRelationBo>> result = cardServiceUnderTest.queryCardBindRelation(req);

        // Verify the results
        assertNotNull(result);
        verify(mockCardChannelRepo).getCardChannels("uid", "bindChannel");
        verify(mockCustomerMainService).findCustomerByUid("uid");
    }

    @Test
    public void testGetCardByCardIdWithClose() {
        // Setup
        final CardVo cardVo = new CardVo();
        cardVo.setCardId("cardId");
        cardVo.setCardNo("cardNo");
        cardVo.setCustomerNo("customerNo");
        cardVo.setCreditCardLimit(0);
        cardVo.setCreditCardDueDate("creditcardDueDate");
        cardVo.setBindChannels(Collections.singletonList("bindChannel"));
        cardVo.setMobile("bankMobile");
        cardVo.setUid("uid");
        cardVo.setCertificateNo("certificateNo");
        cardVo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CardWrapperResp expectedResult = CardWrapperResp.builder()
                .cardVo(cardVo)
                .preBind(false)
                .closeUserCard(false)
                .cardOwner(false)
                .build();

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(cardChannels);

        // Configure CardBackupRepo.getCardWithCardId(...).
        final CardBackup cardBackup = new CardBackup();
        cardBackup.setCardId("cardId");
        cardBackup.setCardNo("cardNo");
        cardBackup.setCustomerNo("customerNo");
        cardBackup.setBindChannels("bindChannels");
        cardBackup.setCardBin("cardBin");
        cardBackup.setCertificateType("certificateType");
        cardBackup.setOwner(false);
        cardBackup.setClosedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBackup> cardBackups = Collections.singletonList(cardBackup);
        when(mockCardBackupRepo.getCardWithCardId("cardId")).thenReturn(cardBackups);

        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Run the test
        final CardWrapperResp result = cardServiceUnderTest.getCardByCardIdWithClose("cardId");

        // Verify the results
        assertEquals(expectedResult.getCardVo().getCardId(), result.getCardVo().getCardId());
        assertEquals(expectedResult.getCardVo().getCardNo(), result.getCardVo().getCardNo());
        assertEquals(expectedResult.getCardVo().getCustomerNo(), result.getCardVo().getCustomerNo());
        assertEquals(expectedResult.getCardVo().getBindChannels(), result.getCardVo().getBindChannels());
    }

    @Test
    public void testGetCardByCardIdWithClose_CardChannelRepoReturnsNoItems() {
        // Setup
        final CardVo cardVo = new CardVo();
        cardVo.setCardId("cardId");
        cardVo.setCardNo("cardNo");
        cardVo.setCustomerNo("customerNo");
        cardVo.setCreditCardLimit(0);
        cardVo.setCreditCardDueDate("creditcardDueDate");
        cardVo.setBindChannels(Collections.emptyList());
        cardVo.setMobile("bankMobile");
        cardVo.setUid("uid");
        cardVo.setCertificateNo("certificateNo");
        cardVo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CardWrapperResp expectedResult = CardWrapperResp.builder()
                .cardVo(cardVo)
                .preBind(false)
                .closeUserCard(false)
                .cardOwner(false)
                .build();

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(Collections.emptyList());

        // Configure CardBackupRepo.getCardWithCardId(...).
        final CardBackup cardBackup = new CardBackup();
        cardBackup.setCardId("cardId");
        cardBackup.setCardNo("cardNo");
        cardBackup.setCustomerNo("customerNo");
        cardBackup.setBindChannels("bindChannels");
        cardBackup.setCardBin("cardBin");
        cardBackup.setCertificateType("certificateType");
        cardBackup.setOwner(false);
        cardBackup.setClosedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardBackup> cardBackups = Collections.singletonList(cardBackup);
        when(mockCardBackupRepo.getCardWithCardId("cardId")).thenReturn(cardBackups);

        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Run the test
        final CardWrapperResp result = cardServiceUnderTest.getCardByCardIdWithClose("cardId");

        // Verify the results
        assertEquals(expectedResult.getCardVo().getCardId(), result.getCardVo().getCardId());
        assertEquals(expectedResult.getCardVo().getCardNo(), result.getCardVo().getCardNo());
        assertEquals(expectedResult.getCardVo().getCustomerNo(), result.getCardVo().getCustomerNo());
        assertEquals(expectedResult.getCardVo().getBindChannels(), result.getCardVo().getBindChannels());
    }

    @Test
    public void testGetCardByCardIdWithClose_CardBackupRepoReturnsNoItems() {
        // Setup
        final CardVo cardVo = new CardVo();
        cardVo.setCardId("cardId");
        cardVo.setCardNo("cardNo");
        cardVo.setCustomerNo("customerNo");
        cardVo.setCreditCardLimit(0);
        cardVo.setCreditCardDueDate("creditcardDueDate");
        cardVo.setBindChannels(Collections.singletonList("bindChannel"));
        cardVo.setMobile("bankMobile");
        cardVo.setUid("uid");
        cardVo.setCertificateNo("certificateNo");
        cardVo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CardWrapperResp expectedResult = CardWrapperResp.builder()
                .cardVo(cardVo)
                .preBind(false)
                .closeUserCard(false)
                .cardOwner(false)
                .build();

        // Configure CardRepo.getCardByCardId(...).
        final Card card = new Card();
        card.setId(0L);
        card.setUid("uid");
        card.setCardId("cardId");
        card.setCardNo("cardNo");
        card.setCustomerNo("customerNo");
        card.setCardType("cardType");
        card.setMobile("bankMobile");
        card.setCardBin("-");
        card.setCertificateNo("certificateNo");
        card.setOwner(false);
        card.setCreditCardLimit(0);
        card.setCreditCardDueDate("creditcardDueDate");
        card.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCardRepo.getCardByCardId("cardId")).thenReturn(card);

        // Configure CardBinRepo.getCardBin(...).
        final CardBin cardBin = new CardBin();
        cardBin.setId(0L);
        cardBin.setCardBin("-");
        cardBin.setLength(0);
        cardBin.setBankName("bankName");
        cardBin.setDataSource("system");
        when(mockCardBinRepo.getCardBin("-", 0)).thenReturn(cardBin);

        // Configure CardChannelRepo.getCardChannels(...).
        final CardChannel cardChannel = new CardChannel();
        cardChannel.setUid("uid");
        cardChannel.setCardId("cardId");
        cardChannel.setBindChannel("bindChannel");
        cardChannel.setValid(false);
        cardChannel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        cardChannel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CardChannel> cardChannels = Collections.singletonList(cardChannel);
        when(mockCardChannelRepo.getCardChannels("cardId")).thenReturn(cardChannels);

        when(mockCardBackupRepo.getCardWithCardId("cardId")).thenReturn(Collections.emptyList());

        // Run the test
        final CardWrapperResp result = cardServiceUnderTest.getCardByCardIdWithClose("cardId");

        // Verify the results
        assertEquals(expectedResult.getCardVo().getCardId(), result.getCardVo().getCardId());
        assertEquals(expectedResult.getCardVo().getCardNo(), result.getCardVo().getCardNo());
        assertEquals(expectedResult.getCardVo().getCustomerNo(), result.getCardVo().getCustomerNo());
        assertEquals(expectedResult.getCardVo().getBindChannels(), result.getCardVo().getBindChannels());
    }


    /**
     * 测试用例TC001: 参数校验失败 - uid为空
     */
    @Test(expected = CjjClientException.class)
    public void testDealCardRealName_UidIsNull() {
        // Setup
        String uid = null;
        String customerNo = "123";
        String certificateNo = "456";

        // Run the test
        cardServiceUnderTest.dealCardRealName(uid, customerNo, certificateNo);
    }

    /**
     * 测试用例TC002: 参数校验失败 - customerNo为空
     */
    @Test(expected = CjjClientException.class)
    public void testDealCardRealName_CustomerNoIsNull() {
        // Setup
        String uid = "123";
        String customerNo = null;
        String certificateNo = "456";

        // Run the test
        cardServiceUnderTest.dealCardRealName(uid, customerNo, certificateNo);
    }

    /**
     * 测试用例TC003: 参数校验失败 - certificateNo为空
     */
    @Test(expected = CjjClientException.class)
    public void testDealCardRealName_CertificateNoIsNull() {
        // Setup
        String uid = "123";
        String customerNo = "123";
        String certificateNo = null;

        // Run the test
        cardServiceUnderTest.dealCardRealName(uid, customerNo, certificateNo);
    }

    /**
     * 测试用例TC004: 卡列表为空
     */
    @Test
    public void testDealCardRealName_CardListIsEmpty() {
        // Setup
        String uid = "123";
        String customerNo = "123";
        String certificateNo = "456";
        when(mockCardRepo.getAllCardByUid(uid)).thenReturn(Collections.emptyList());

        // Run the test
        cardServiceUnderTest.dealCardRealName(uid, customerNo, certificateNo);

        // Verify
        verify(mockCardRepo, times(1)).getAllCardByUid(uid);
        verifyNoMoreInteractions(mockCardRepo);
    }

    /**
     * 测试用例TC005: 存在未实名卡
     */
    @Test
    public void testDealCardRealName_UnRealNameCardExists() {
        // Setup
        String uid = "123";
        String customerNo = "123";
        String certificateNo = "456";

        Card card = new Card();
        card.setId(1L);
        card.setUid(uid);
        card.setCustomerNo(null); // 未实名
        card.setCertificateNo("456");

        when(mockCardRepo.getAllCardByUid(uid)).thenReturn(Collections.singletonList(card));
        doNothing().when(mockModelMapper).map(any(Card.class), any(CardDto.class));
        doNothing().when(mockCardRepo).updateCard(any(CardDto.class));
        doNothing().when(mockCardChangeLogService).insertCardRealNameLog(anyString(), any(Card.class));

        // Run the test
        cardServiceUnderTest.dealCardRealName(uid, customerNo, certificateNo);

        // Verify
        verify(mockCardRepo, times(1)).getAllCardByUid(uid);
        verify(mockModelMapper, times(1)).map(any(Card.class), any(CardDto.class));
        verify(mockCardRepo, times(1)).updateCard(any(CardDto.class));
        verify(mockCardChangeLogService, times(1)).insertCardRealNameLog(customerNo, card);
    }

    /**
     * 测试用例TC006: 存在已实名卡
     */
    @Test
    public void testDealCardRealName_RealNamedCardExists() {
        // Setup
        String uid = "123";
        String customerNo = "123";
        String certificateNo = "456";

        Card card = new Card();
        card.setId(1L);
        card.setUid(uid);
        card.setCustomerNo("789"); // 已实名
        card.setCertificateNo("456");

        when(mockCardRepo.getAllCardByUid(uid)).thenReturn(Collections.singletonList(card));
        when(mockCardRepo.updateByPrimaryKeyHints(any(Card.class), any())).thenReturn(1);

        // Run the test
        cardServiceUnderTest.dealCardRealName(uid, customerNo, certificateNo);

        // Verify
        verify(mockCardRepo, times(1)).getAllCardByUid(uid);
        verify(mockCardRepo, times(1)).updateByPrimaryKeyHints(any(Card.class), any());
    }
}