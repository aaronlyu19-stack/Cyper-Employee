package cn.caijiajia.channelcore.test.handler.card;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.card.BindCardHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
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
 * @since 2020-11-06 11:45:39
 */
@Ignore
public class BindCardTest extends PowerMockBaseTest {
    @InjectMocks
    private BindCardHandlerService bindCardHandlerService;

    @Mock
    private UserInfoLocalService userInfoLocalService;
    @Mock
    private IBindCardService iBindCardService;
    @Mock
    private BindCardLocalService bindCardLocalService;
    @Test
    public void handle() throws Exception {
        when(userInfoLocalService, "getUserByCuidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "getUserMd5AndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "insert" ,any()).thenReturn(1);
        when(userInfoLocalService, "insertSelective" ,any()).thenReturn(1);
        when(userInfoLocalService, "selectByPrimaryKey" ,any()).thenReturn(new Object());
        when(userInfoLocalService, "updateByPrimaryKeySelective" ,any()).thenReturn(1);
        when(userInfoLocalService, "updateByPrimaryKey" ,any()).thenReturn(1);
        when(iBindCardService, "bindCard" ,any()).thenReturn(true);
        when(iBindCardService, "cardSigning" ,any()).thenReturn(true);
        when(iBindCardService, "verifyCard" ,any()).thenReturn(true);
        when(iBindCardService, "setDefaultCard" ,any(),any(),any()).thenReturn(true);
        when(iBindCardService, "sendCardSigningCode" ,any()).thenReturn(new PreBindDebitCardResp());
        when(iBindCardService, "startBindCardBizFlow" ,any(),any(),any()).thenReturn(new BizflowResp());
        when(bindCardLocalService, "getCardBySerial" ,any(),any(),any()).thenReturn(null);
        when(bindCardLocalService, "insert" ,any()).thenReturn(1);
        when(bindCardLocalService, "insertSelective" ,any()).thenReturn(1);
        when(bindCardLocalService, "selectByPrimaryKey" ,any()).thenReturn(new Object());
        when(bindCardLocalService, "updateByPrimaryKeySelective" ,any()).thenReturn(1);
        when(bindCardLocalService, "updateByPrimaryKey" ,any()).thenReturn(1);
        bindCardHandlerService.handle(new BindCardRequest());
    }
}

