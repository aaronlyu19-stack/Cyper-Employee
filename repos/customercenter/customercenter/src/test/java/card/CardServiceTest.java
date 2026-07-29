package card;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.po.CardBackup;
import cn.caijiajia.customercenter.card.po.CardBin;
import cn.caijiajia.customercenter.card.po.CardChannel;
import cn.caijiajia.customercenter.card.producer.CardProducer;
import cn.caijiajia.customercenter.card.repository.*;
import cn.caijiajia.customercenter.card.service.CardBinService;
import cn.caijiajia.customercenter.card.service.CardChangeLogService;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.customer.bo.CustomerCardRealNameDto;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.service.ICustomerContactService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.compress.utils.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

/**
 * CardService 测试类
 *
 * @author 黄昊
 * @date 2024/5/13 9:40 AM
 */
public class CardServiceTest extends BaseMockTest {

    @Mock
    private CardRepo cardRepo;

    @Mock
    private CardBinService cardBinService;

    @Mock
    private CardChangeLogService cardChangeLogService;

    @Mock
    private ICustomerMainService customerMainService;

    @Mock
    private ICustomerService customerService;

    @Mock
    private ICustomerContactService customerContactService;
    @Mock
    private DataSourceTransactionManager txManager;
    @Mock
    private CardBindRelationRepo cardBindRelationRepo;
    @Mock
    private CardChannelRepo cardChannelRepo;
    @Mock
    private CardProducer cardProducer;
    @Mock
    private CardBinRepo cardBinRepo;
    @Mock
    private CardBackupRepo cardBackupRepo;
    @Mock
    private cn.caijiajia.customercenter.base.configuration.CommonConfigs commonConfigs;

    @InjectMocks
    private CardService cardService;

    /**
     * 初始化卡失败-初始化绑定卡不支持的操作卡类型
     */
    @Test
    public void testPutCardFailByOperationType() {
        CardPutReq cardPutReq = toObject("mockData/card/PutCardFailByOperationType.json", CardPutReq.class);
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        ResponseData<CardPutResp> respResponseData = cardService.create(cardPutReq);
        assertEquals(CodeEnum.CARD_NOT_SUPPORT_OPERATION.getCode(), respResponseData.getCode());
    }

    /**
     * 初始化卡失败-cardBin查询为空
     */
    @Test
    public void testPutCardFailByNullCardBin() {
        CardPutReq cardPutReq = toObject("mockData/card/PutCardSuccess.json", CardPutReq.class);
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        when(cardBinService.getCardBin(cardPutReq.getCardNo(), cardPutReq.getCardType().name(), true)).thenReturn(null);
        ResponseData<CardPutResp> respResponseData = cardService.create(cardPutReq);
        assertEquals(CodeEnum.ERR_CARD_NO_INVALID.getCode(), respResponseData.getCode());
    }

    /**
     * 初始化卡成功-要插入的卡不存在
     */
    @Test
    public void testPutCardSuccessNotExistCard() {
        CardPutReq cardPutReq = toObject("mockData/card/PutCardSuccess.json", CardPutReq.class);
        CardBin cardBin = toObject("mockData/card/CardBin.json", CardBin.class);
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        when(cardBinService.getCardBin(cardPutReq.getCardNo(), cardPutReq.getCardType().name(), true)).thenReturn(cardBin);
        when(customerMainService.findCustomer(cardPutReq.getUid(), null)).thenReturn(null);
        when(cardBinRepo.getCardBin(Mockito.any(), Mockito.any())).thenReturn(cardBin);
        ResponseData<CardPutResp> respResponseData = cardService.create(cardPutReq);
        assertEquals(CodeEnum.SUCCESS.getCode(), respResponseData.getCode());
    }

    /**
     * 测试插入卡片时，如果卡片已存在且被其他人占用导致插入失败的请款
     */
    @Test
    public void testPutCardExistedCardFail() {
        CardPutReq cardPutReq = toObject("mockData/card/PutCardSuccess.json", CardPutReq.class);
        CardBin cardBin = toObject("mockData/card/CardBin.json", CardBin.class);
        Card card = toObject("mockData/card/Card.json", Card.class);
        CustomerMainInfo customerMainInfo = toObject("mockData/card/CustomerMainInfo.json", CustomerMainInfo.class);
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        when(customerMainService.findCustomer(Mockito.any(String.class), Mockito.any(String.class))).thenReturn(customerMainInfo);
        when(cardBinService.getCardBin(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(cardBin);
        when(cardRepo.getCardByCardNo(Mockito.any(), Mockito.any())).thenReturn(card);
        ResponseData<CardPutResp> respResponseData = cardService.create(cardPutReq);
        assertEquals(CodeEnum.ERR_CARD_2RD_BIND.getCode(), respResponseData.getCode());
    }


    /**
     * 测试要插入的卡片已存在，初始化成功的场景。
     * 该测试方法模拟了用户尝试添加一张已经存在于系统中的卡片的情况。
     */
    @Test
    public void testPutCardExistedCardSUCCESS() {
        CardPutReq cardPutReq = toObject("mockData/card/PutCardSuccess.json", CardPutReq.class);
        CardBin cardBin = toObject("mockData/card/CardBin.json", CardBin.class);
        Card card = toObject("mockData/card/Card.json", Card.class);
        CustomerMainInfo customerMainInfo = toObject("mockData/card/CustomerMainInfo2.json", CustomerMainInfo.class);
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        when(customerMainService.findCustomer(Mockito.any(String.class), Mockito.any(String.class))).thenReturn(customerMainInfo);
        when(cardBinService.getCardBin(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(cardBin);
        when(cardBinRepo.getCardBin(Mockito.any(), Mockito.any())).thenReturn(cardBin);
        when(cardRepo.getCardByCardNo(Mockito.any(), Mockito.any())).thenReturn(card);
        ResponseData<CardPutResp> respResponseData = cardService.create(cardPutReq);
        assertEquals(CodeEnum.SUCCESS.getCode(), respResponseData.getCode());
    }

    /**
     * by cardId修改卡-卡不存在，修改失败
     */
    @Test
    public void testUpdateCardByCardIdCardNotExistFail() {
        String cardId = "09803238-b820-4a15-bd7e-29d76ec987aa";
        CardPutReq cardPutReq = toObject("mockData/card/PutCardFailByOperationType.json", CardPutReq.class);
        when(cardRepo.getCardByCardId(cardId)).thenReturn(null);
        ResponseData<String> respResponseData = cardService.updateCardByCardId(cardId, cardPutReq);
        assertEquals(CodeEnum.ERR_CARD_NOT_BINDED.getCode(), respResponseData.getCode());
    }

    /**
     * by cardId修改卡-卡被其它用户绑定，修改失败
     */
    @Test
    public void testUpdateCardByCardIdCardOthersBindFail() {
        String cardId = "09803238-b820-4a15-bd7e-29d76ec987aa";
        CardPutReq cardPutReq = toObject("mockData/card/PutCardFailByOperationType.json", CardPutReq.class);
        Card card = toObject("mockData/card/Card.json", Card.class);
        card.setUid("123456");
        when(cardRepo.getCardByCardId(cardId)).thenReturn(card);
        ResponseData<String> respResponseData = cardService.updateCardByCardId(cardId, cardPutReq);
        assertEquals(CodeEnum.ERR_CARD_2RD_BIND.getCode(), respResponseData.getCode());
    }

    /**
     * by cardId修改卡-操作类型错误，修改失败
     */
    @Test
    public void testUpdateCardByCardIdNotSupportOperationFail() {
        String cardId = "09803238-b820-4a15-bd7e-29d76ec987aa";
        CardPutReq cardPutReq = toObject("mockData/card/PutCardFailByOperationType.json", CardPutReq.class);
        Card card = toObject("mockData/card/Card.json", Card.class);
        when(cardRepo.getCardByCardId(cardId)).thenReturn(card);
        ResponseData<String> respResponseData = cardService.updateCardByCardId(cardId, cardPutReq);
        assertEquals(CodeEnum.CARD_NOT_SUPPORT_OPERATION.getCode(), respResponseData.getCode());
    }

    /**
     * by cardId修改卡-修改成功
     */
    @Test
    public void testUpdateCardByCardIdSuccess() {
        String cardId = "09803238-b820-4a15-bd7e-29d76ec987aa";
        CardPutReq cardPutReq = toObject("mockData/card/PutCardFailByOperationType.json", CardPutReq.class);
        cardPutReq.setOperationType(CardChangeTypeEnum.ADD_BIND_CHANNEL);
        Card card = toObject("mockData/card/Card.json", Card.class);
        when(cardRepo.getCardByCardId(cardId)).thenReturn(card);
        CardBin cardBin = toObject("mockData/card/CardBin.json", CardBin.class);
        when(cardBinRepo.getCardBin(Mockito.any(), Mockito.any())).thenReturn(cardBin);
        when(modelMapper.map(any(Card.class), any())).thenReturn(new cn.caijiajia.customercenter.base.resp.CardDto());
        ResponseData<String> respResponseData = cardService.updateCardByCardId(cardId, cardPutReq);
        assertEquals(CodeEnum.SUCCESS.getCode(), respResponseData.getCode());
    }

    /**
     * by cardId查询卡信息-card为空
     */
    @Test
    public void testGetCardByCardIdSuccessButCardNull() {
        String cardId = "09803238-b820-4a15-bd7e-29d76ec987aa";
        when(cardRepo.getCardByCardId(cardId)).thenReturn(null);
        CardWrapperResp cardWrapperResp = cardService.getCardByCardId(cardId);
        Assert.assertNull(cardWrapperResp);
    }

    /**
     * by cardId查询卡信息-cardBin为空
     */
    @Test
    public void testGetCardByCardIdSuccessButCardBnNull() {
        String cardId = "09803238-b820-4a15-bd7e-29d76ec987aa";
        Card card = toObject("mockData/card/Card.json", Card.class);
        when(cardRepo.getCardByCardId(cardId)).thenReturn(card);
        when(cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length())).thenReturn(null);
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);  // 非特殊模式，cardBin为null应返回null
        CardWrapperResp cardWrapperResp = cardService.getCardByCardId(cardId);
        Assert.assertNull(cardWrapperResp);
    }

    /**
     * by cardId查询卡信息成功
     */
    @Test
    public void testGetCardByCardIdSuccess() {
        String cardId = "09803238-b820-4a15-bd7e-29d76ec987aa";
        Card card = toObject("mockData/card/Card.json", Card.class);
        CardBin cardBin = toObject("mockData/card/CardBin.json", CardBin.class);
        List<CardChannel> cardChannels = toList("mockData/card/CardBindRelation.json", CardChannel.class);
        when(cardRepo.getCardByCardId(cardId)).thenReturn(card);
        when(cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length())).thenReturn(cardBin);
        when(cardChannelRepo.getCardChannels(cardId)).thenReturn(cardChannels);
        CardWrapperResp cardWrapperResp = cardService.getCardByCardId(cardId);
        assertEquals("6222023606477762778", cardWrapperResp.getCardVo().getCardNo());
    }

    /**
     * by cardId列表查询卡信息，对应cardId在表中为空
     */
    @Test
    public void testGetCardByCardIdsButNUll() {
        List<String> cardIds = Lists.newArrayList();
        // 存在的cardId
        cardIds.add("09803238-b820-4a15-bd7e-29d76ec987aa");
        // 不存在的cardId
        cardIds.add("123457");
        List<Card> cards = toList("mockData/card/CardList.json", Card.class);
        when(cardRepo.getCardByCardIds(cardIds)).thenReturn(cards);
        List<CardWrapperResp> cardWrapperRespList = cardService.getCardByCardIds(cardIds);
        assertEquals(0, cardWrapperRespList.size());
    }

    /**
     * by cardId列表查询卡信息，查询成功
     */
    @Test
    public void testGetCardByCardIdsSuccess() {
        List<String> cardIds = Lists.newArrayList();
        // 存在的cardId
        cardIds.add("09803238-b820-4a15-bd7e-29d76ec987aa");
        // 不存在的cardId
        cardIds.add("123457");
        CardBin cardBin = toObject("mockData/card/CardBin.json", CardBin.class);
        List<CardChannel> cardChannels = toList("mockData/card/CardBindRelation.json", CardChannel.class);
        List<Card> cards = toList("mockData/card/CardList.json", Card.class);
        when(cardRepo.getCardByCardIds(cardIds)).thenReturn(cards);
        when(cardBinRepo.getCardBin(Mockito.any(), Mockito.any())).thenReturn(cardBin);
        when(cardChannelRepo.getCardChannels(Mockito.any())).thenReturn(cardChannels);
        List<CardWrapperResp> cardWrapperRespList = cardService.getCardByCardIds(cardIds);
        assertEquals(1, cardWrapperRespList.size());
    }

    /**
     * by卡号查询卡信息-查询参数校验不通过
     */
    @Test
    public void getCardByCardNo() {
        String cardNo = "6222023606477762778";
        ResponseData<CardWrapperResp> cardWrapperResp = cardService.queryCardByCardNo(cardNo, null, null, true, false);
        assertEquals(CodeEnum.QUERY_PARAMS_MISSING_ERR.getCode(), cardWrapperResp.getCode());
    }

    /**
     * by卡号查询卡信息-非注销卡
     */
    @Test
    public void getCardByCardNoWithAvailableCard() {
        String cardNo = "6222023606477762778";
        String uid = "80eb6613-1790-4bf1-bdf2-34fb8a2c8348";
        Card card = toObject("mockData/card/Card.json", Card.class);
        CardBin cardBin = toObject("mockData/card/CardBin.json", CardBin.class);
        List<CardChannel> cardChannels = toList("mockData/card/CardBindRelation.json", CardChannel.class);
        when(cardRepo.getCard(cardNo, uid, null, true)).thenReturn(card);
        when(cardBinRepo.getCardBin(Mockito.any(), Mockito.any())).thenReturn(cardBin);
        when(cardChannelRepo.getCardChannels(Mockito.any())).thenReturn(cardChannels);
        ResponseData<CardWrapperResp> cardWrapperResp = cardService.queryCardByCardNo(cardNo, uid, null, true, false);
        assertEquals("09803238-b820-4a15-bd7e-29d76ec987aa", cardWrapperResp.getData().getCardVo().getCardId());
    }

    /**
     * by卡号查询卡信息-注销卡
     */
    @Test
    public void getCardByCardNoWithCloseAccountCard() {
        String cardNo = "6222023605477761778";
        String uid = "30eb6613-1790-4bf1-bdf2-34fb8a2c8349";
        CardBin cardBin = toObject("mockData/card/CardBin.json", CardBin.class);
        List<CardBackup> cardCloseBackupInfo = toList("mockData/card/CardBackup.json", CardBackup.class);
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        when(cardBackupRepo.getCard(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(cardCloseBackupInfo);
        when(cardBinRepo.getCardBin(Mockito.any(), Mockito.any())).thenReturn(cardBin);
        ResponseData<CardWrapperResp> cardWrapperResp = cardService.queryCardByCardNo(cardNo, uid, null, true, true);
        Assert.assertNotNull(cardWrapperResp);
        Assert.assertNotNull(cardWrapperResp.getData());
        assertEquals("419a7fd9-b602-4af5-9d31-f30e8c10256a", cardWrapperResp.getData().getCardVo().getCardId());
    }

    /**
     * 根据uid查询卡信息
     */
    @Test
    public void testGetCardByUid() {
        String uid = "80eb6613-1790-4bf1-bdf2-34fb8a2c8348";
        List<Card> cards = toList("mockData/card/CardList.json", Card.class);
        CardBin cardBin = toObject("mockData/card/CardBin.json", CardBin.class);
        List<CardChannel> cardChannels = toList("mockData/card/CardBindRelation.json", CardChannel.class);
        when(cardChannelRepo.getCardChannels(Mockito.any())).thenReturn(cardChannels);
        when(cardBinRepo.getCardBin(Mockito.any(), Mockito.any())).thenReturn(cardBin);
        when(cardRepo.getCardByUid(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(cards);
        List<CardWrapperResp> cardWrapperRespList = cardService.getCardByUid(uid, null, null, null, null,null);
        assertEquals(1, cardWrapperRespList.size());
    }

    /**
     * 根据uid查询卡信息-查询渠道不在查询结果列表
     */
    @Test
    public void testGetCardByUidFilterByBindChannels() {
        String uid = "80eb6613-1790-4bf1-bdf2-34fb8a2c8348";
        List<String> channels = Collections.singletonList("TEST");
        List<Card> cards = toList("mockData/card/CardList.json", Card.class);
        when(cardRepo.getCardByUid(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(cards);
        List<CardWrapperResp> cardWrapperRespList = cardService.getCardByUid(uid, null, channels, null, null,null);
        assertEquals(0, cardWrapperRespList.size());
    }

    /**
     * 根据uid查询卡信息-卡的客户号与查询条件中不一致
     */
    @Test
    public void testGetCardByUidFilterByCustomerNo() {
        String uid = "80eb6613-1790-4bf1-bdf2-34fb8a2c8348";
        String customerNo = "P20240506000001";
        List<String> channels = Collections.singletonList("TEST");
        List<Card> cards = toList("mockData/card/CardList.json", Card.class);
        when(cardRepo.getCardByUid(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(cards);
        List<CardWrapperResp> cardWrapperRespList = cardService.getCardByUid(uid, customerNo, channels, null, null,false);
        assertEquals(0, cardWrapperRespList.size());
    }

    /**
     * 测试卡信息为空的情况
     */
    @Test
    public void testUpdateCardRealName_CardIsNull() {
        // Setup
        CustomerCardRealNameDto customerCardRealNameDto = new CustomerCardRealNameDto();
        customerCardRealNameDto.setCardId("cardId");
        customerCardRealNameDto.setUid("uid");
        customerCardRealNameDto.setName("name");
        customerCardRealNameDto.setCertificateNo("certificateNo");

        when(cardRepo.getCardByCardId("cardId")).thenReturn(null);

        // Run the test
        cardService.updateCardRealName(customerCardRealNameDto);

        // Verify the results
        verify(cardRepo, times(1)).getCardByCardId("cardId");
        verify(cardRepo, never()).update(any(Card.class), any(Condition.class));
        verify(cardChangeLogService, never()).insertCardRealNameLog(anyString(), any(Card.class));
    }

    /**
     * 测试卡信息不为空，更新成功的情况
     */
    @Test
    public void testUpdateCardRealName_UpdateSuccess() {
        // Setup
        CustomerCardRealNameDto customerCardRealNameDto = new CustomerCardRealNameDto();
        customerCardRealNameDto.setCardId("cardId");
        customerCardRealNameDto.setUid("uid");
        customerCardRealNameDto.setName("name");
        customerCardRealNameDto.setCustomerNo("customerNo");
        customerCardRealNameDto.setCertificateNo("certificateNo");

        Card card = new Card();
        card.setCardId("cardId");
        card.setUid("uid");
        card.setName("oldName");
        card.setCustomerNo("customerNo");
        card.setCertificateNo("oldCertificateNo");
        card.setOwner(false);
        card.setUpdatedAt(new Date());

        when(cardRepo.getCardByCardId("cardId")).thenReturn(card);
        when(cardRepo.update(any(Card.class), any(Condition.class))).thenReturn(1);

        // Run the test
        cardService.updateCardRealName(customerCardRealNameDto);

        // Verify the results
        verify(cardRepo, times(1)).getCardByCardId("cardId");
        verify(cardRepo, times(1)).update(any(Card.class), any(Condition.class));
        verify(cardChangeLogService, times(1)).insertCardRealNameLog("customerNo", card);
        assertEquals("name", card.getName());
        assertEquals("certificateNo", card.getCertificateNo());
        assertTrue(card.getOwner());
    }

    /**
     * 测试卡信息不为空，更新失败的情况
     */
    @Test
    public void testUpdateCardRealName_UpdateFailure() {
        // Setup
        CustomerCardRealNameDto customerCardRealNameDto = new CustomerCardRealNameDto();
        customerCardRealNameDto.setCardId("cardId");
        customerCardRealNameDto.setUid("uid");
        customerCardRealNameDto.setName("name");
        customerCardRealNameDto.setCertificateNo("certificateNo");

        Card card = new Card();
        card.setCardId("cardId");
        card.setUid("uid");
        card.setName("oldName");
        card.setCertificateNo("oldCertificateNo");
        card.setOwner(false);
        card.setUpdatedAt(new Date());

        when(cardRepo.getCardByCardId("cardId")).thenReturn(card);
        when(cardRepo.update(any(Card.class), any(Condition.class))).thenReturn(0);

        // Run the test
        cardService.updateCardRealName(customerCardRealNameDto);

        // Verify the results
        verify(cardRepo, times(1)).getCardByCardId("cardId");
        verify(cardRepo, times(1)).update(any(Card.class), any(Condition.class));
        verify(cardChangeLogService, never()).insertCardRealNameLog(anyString(), any(Card.class));
        assertEquals("name", card.getName());
        assertEquals("certificateNo", card.getCertificateNo());
        assertTrue(card.getOwner());
    }

    /**
     * 测试更新过程中发生异常的情况
     */
    @Test
    public void testUpdateCardRealName_UpdateException() {
        // Setup
        CustomerCardRealNameDto customerCardRealNameDto = new CustomerCardRealNameDto();
        customerCardRealNameDto.setCardId("cardId");
        customerCardRealNameDto.setUid("uid");
        customerCardRealNameDto.setName("name");
        customerCardRealNameDto.setCertificateNo("certificateNo");

        Card card = new Card();
        card.setCardId("cardId");
        card.setUid("uid");
        card.setName("oldName");
        card.setCertificateNo("oldCertificateNo");
        card.setOwner(false);
        card.setUpdatedAt(new Date());

        when(cardRepo.getCardByCardId("cardId")).thenReturn(card);
        when(cardRepo.update(any(Card.class), any(Condition.class))).thenThrow(new RuntimeException("Update failed"));

        // Run the test
        cardService.updateCardRealName(customerCardRealNameDto);

        // Verify the results
        verify(cardRepo, times(1)).getCardByCardId("cardId");
        verify(cardRepo, times(1)).update(any(Card.class), any(Condition.class));
        verify(cardChangeLogService, never()).insertCardRealNameLog(anyString(), any(Card.class));
    }
}
