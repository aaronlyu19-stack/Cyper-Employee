package cn.caijiajia.channelcore.test.service.card;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.integration.http.feign.card.CardDelegator;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class CardBasicServiceTest extends PowerMockBaseTest {
@InjectMocks
private CardBasicServiceImpl cardBasicServiceImpl;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;
    @Mock
    private CardDelegator cardDelegator;
    @Test
    public void queryByCuidAndChannelAndCardNo() throws Exception {
    cardBasicServiceImpl.queryByCuidAndChannelAndCardNo("","","");
    }
    @Test
    public void getCardByCardId() throws Exception {
        CardWrapper cardWrapper=new CardWrapper();
        cardWrapper.setCard(new CardVo());
        when(cardDelegator,"getCard",any()).thenReturn(cardWrapper);
        cardBasicServiceImpl.getCardByCardId("","");
    }
    @Test
    public void getUserCards() throws Exception {
        cardBasicServiceImpl.getUserCards("","","", CardSignStatusEnum.Y);
    }
    @Test
    public void getCardByCardNo() throws Exception {
        CardWrapper cardWrapper=new CardWrapper();
        cardWrapper.setCard(new CardVo());
        when(cardDelegator,"getCardByCardNo",any(),any(),any()).thenReturn(cardWrapper);
        cardBasicServiceImpl.getCardByCardNo("","");
    }
}

