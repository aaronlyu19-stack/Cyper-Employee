package cn.caijiajia.channelcore.test.handler.card;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.card.QueryCardHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.google.common.collect.Lists;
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
 * @since 2020-11-06 11:45:39
 */
@Ignore
public class QueryCardTest extends PowerMockBaseTest {
    @InjectMocks
    private QueryCardHandlerService queryCardHandlerService;

    @Mock
    private UserInfoLocalService userInfoLocalService;
    @Mock
    private ICardBasicService iCardBasicService;
    @Test
    public void handle() throws Exception {
        when(userInfoLocalService, "getUserByCuidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "getUserMd5AndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "insert" ,any()).thenReturn(1);
        when(userInfoLocalService, "insertSelective" ,any()).thenReturn(1);
        when(userInfoLocalService, "selectByPrimaryKey" ,any()).thenReturn(new Object());
        when(userInfoLocalService, "updateByPrimaryKeySelective" ,any()).thenReturn(1);
        when(userInfoLocalService, "updateByPrimaryKey" ,any()).thenReturn(1);
        when(iCardBasicService, "queryByCuidAndChannelAndCardNo" ,any(),any(),any()).thenReturn(new BindCard());
        when(iCardBasicService, "getCardByCardNo" ,any()).thenReturn(new CardWrapper());
        when(iCardBasicService, "getCardByCardId" ,any()).thenReturn(new CardWrapper());
        when(iCardBasicService, "getUserCards" ,any(),any(),any(),any()).thenReturn(Lists.newArrayList());
        queryCardHandlerService.handle(new QueryCardRequest());
    }
}

