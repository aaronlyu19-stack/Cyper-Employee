package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class QueryCardWithoutUidHandlerServiceTest {

    private static final String CHANNEL = "testChannel";
    private static final String USER_ID = "testUserId";
    private static final String CARD_TYPE = "DEBIT";
    private static final boolean DISTINCT_TRUE = true;
    private static final boolean DISTINCT_FALSE = false;
    // 模拟多条绑卡记录（用于测试去重和默认卡逻辑）
    private final BindCard card1 = createBindCard("1111", "card1", LocalDateTime.of(2025, 5, 20, 10, 0));
    private final BindCard card2 = createBindCard("2222", "card2", LocalDateTime.of(2025, 5, 21, 10, 0)); // 最新记录，应为默认卡
    private final BindCard card3 = createBindCard("1111", "card3", LocalDateTime.of(2025, 5, 19, 10, 0)); // 与card1卡号相同，用于去重测试
    @Mock
    private ICardBasicService cardBasicService;
    @Spy
    @InjectMocks
    private QueryCardWithoutUidHandlerService handler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 模拟静态方法获取渠道
        HttpReqContextLocal.creation();
        Map<String, Object> args = new HashMap<>();
        args.put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, CHANNEL);
        HttpReqContextLocal.getArgs().putAll(args);

        // 模拟基础服务返回测试数据
        when(cardBasicService.getUserCards(USER_ID, CHANNEL, CARD_TYPE, CardSignStatusEnum.Y))
                .thenReturn(Lists.newArrayList(card1, card2, card3));
    }

    // ============================== handle 测试 ==============================
    @Test
    public void testHandle_DistinctTrue() throws ServiceException {
        // 测试去重逻辑（distinct=true）
        QueryCardRequest request = createRequest(DISTINCT_TRUE, CARD_TYPE);

        when(cardBasicService.getUserCards(any(), any(), any(), any())).thenReturn(Lists.newArrayList(card1, card2, card2));

        DefaultResponseBody response = handler.handle(request);

        // 验证去重结果：卡号相同的card1和card3应合并为一条
        QueryCardResponse cardsResponse = (QueryCardResponse) response;
        List<QueryCardResponse.CardResponse> cardList = cardsResponse.getBankCardList();
        assertEquals(2, cardList.size()); // card1/card3去重后剩2条（card1和card2）
        assertTrue(cardList.stream().map(QueryCardResponse.CardResponse::getCardNo).distinct().count() == 2);
    }

    @Test
    public void testHandle_DistinctFalse() throws ServiceException {
        // 测试不去重逻辑（distinct=false）
        QueryCardRequest request = createRequest(DISTINCT_FALSE, CARD_TYPE);

        when(cardBasicService.getUserCards(any(), any(), any(), any())).thenReturn(Lists.newArrayList(card1, card2, card3));

        DefaultResponseBody response = handler.handle(request);

        QueryCardResponse cardsResponse = (QueryCardResponse) response;
        assertEquals(3, cardsResponse.getBankCardList().size()); // 原始3条记录
    }

    @Test
    public void testHandle_NoCardsFound() throws ServiceException {
        // 模拟无绑卡记录
        when(cardBasicService.getUserCards(any(), any(), any(), any())).thenReturn(Lists.newArrayList());

        DefaultResponseBody response = handler.handle(createRequest(DISTINCT_FALSE, CARD_TYPE));

        QueryCardResponse cardsResponse = (QueryCardResponse) response;
        assertTrue(CollectionUtils.isEmpty(cardsResponse.getBankCardList()));
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), cardsResponse.getResult());
    }


    // ============================== 辅助方法 ==============================
    private QueryCardRequest createRequest(boolean distinct, String cardType) {
        QueryCardRequest request = new QueryCardRequest();
        request.setUserId(USER_ID);
        request.setDistinct(distinct);
        request.setBankCardType(cardType);
        return request;
    }

    private BindCard createBindCard(String serial, String cardNo, LocalDateTime updatedAt) {
        BindCard card = new BindCard();
        card.setSerial(serial);
        card.setBankCardNo(cardNo);
        card.setSignStatus(CardSignStatusEnum.Y.name());
        card.setUpdatedAt(DateUtil.localDateTimeToDate(updatedAt));
        card.setBankCode("BANK001");
        card.setBankName("测试银行");
        return card;
    }
}