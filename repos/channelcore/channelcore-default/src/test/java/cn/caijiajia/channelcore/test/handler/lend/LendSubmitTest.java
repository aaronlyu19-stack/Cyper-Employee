package cn.caijiajia.channelcore.test.handler.lend;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendSubmitHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendSubmitService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 11:45:38
 */
@Ignore
public class LendSubmitTest extends PowerMockBaseTest {
    @InjectMocks
    private LendSubmitHandlerService lendSubmitHandlerService;

    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private ILendSubmitService iLendSubmitService;
    @Mock
    private IUserService iUserService;
    @Mock
    private ICardBasicService iCardBasicService;
    @Test
    public void handle() throws Exception {
        when(iLendBasicService, "queryByOrderNo" ,any()).thenReturn(new LendOrder());
        when(iLendBasicService, "queryLendingOrdersByUid" ,any()).thenReturn(Lists.newArrayList());
        when(iLendBasicService, "queryExtBySerialAndChannel" ,any(),any()).thenReturn(new LendOrderExt());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateStatusAndMessageByOrderNo" ,any(),any(),any());
        when(iLendBasicService, "dealLendResult" ,any()).thenReturn(new LendOrder());
        when(iLendBasicService, "getUserLendData" ,any(),any()).thenReturn(new LendGetUserLendDataResp());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "saveLendOrder" ,any());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateOrderNoAndStatusBySerialAndChannel" ,any(),any(),any(),any());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateStatusAndMessageBySerialAndChannel" ,any(),any(),any(),any());
        when(iLendBasicService, "queryBySerialAndChannel" ,any(),any()).thenReturn(null);
        when(iLendBasicService, "queryByOrderNoAndChannel" ,any(),any()).thenReturn(new LendOrder());
        when(iLendSubmitService, "lendSubmit" ,any()).thenReturn(new String());
        when(iUserService, "queryByCuidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        doAnswer( invocation -> {return null; }).when(iUserService, "updateDefaultCard" ,any(),any(),any());
        when(iUserService, "queryByCuid" ,any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(iUserService, "registerUser" ,any(),any(),any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUid" ,any()).thenReturn(new UserInfo());
        BindCard bindCard=new BindCard();
        bindCard.setSignStatus("Y");
        bindCard.setBankCardNo("123");
        when(iCardBasicService, "queryByCuidAndChannelAndCardNo" ,any(),any(),any()).thenReturn(bindCard);
        when(iCardBasicService, "getCardByCardNo" ,any()).thenReturn(new CardWrapper());
        when(iCardBasicService, "getCardByCardId" ,any()).thenReturn(new CardWrapper());
        when(iCardBasicService, "getUserCards" ,any(),any(),any(),any()).thenReturn(Lists.newArrayList());
        HttpReqContextLocal.creation();
        lendSubmitHandlerService.handle(LendSubmitRequest.builder().amount(100000).build());
    }
}

