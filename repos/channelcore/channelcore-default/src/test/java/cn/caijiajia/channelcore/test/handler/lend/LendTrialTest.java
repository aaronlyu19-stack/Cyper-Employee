package cn.caijiajia.channelcore.test.handler.lend;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendTrialHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendTrialService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.bo.StageBo;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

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
public class LendTrialTest extends PowerMockBaseTest {
    @InjectMocks
    private LendTrialHandlerService lendTrialHandlerService;

    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private ILendTrialService iLendTrialService;
    @Mock
    private IUserService iUserService;
    @Mock
    private ICardBasicService iCardBasicService;
    @Mock
    private ConfigsUtil configsUtil;
    @Test
    public void handle() throws Exception {
        when(iLendBasicService, "queryByOrderNo" ,any()).thenReturn(new LendOrder());
        when(iLendBasicService, "queryLendingOrdersByUid" ,any()).thenReturn(Lists.newArrayList());
        when(iLendBasicService, "queryExtBySerialAndChannel" ,any(),any()).thenReturn(new LendOrderExt());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateStatusAndMessageByOrderNo" ,any(),any(),any());
        when(iLendBasicService, "dealLendResult" ,any()).thenReturn(new LendOrder());
        List<StageBo> stageBos=new ArrayList<>();
        stageBos.add(StageBo.builder().enable(true).stage(12).build());
        when(iLendBasicService, "getUserLendData" ,any(),any()).thenReturn(LendGetUserLendDataResp.builder().stageBos(stageBos).build());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "saveLendOrder" ,any());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateOrderNoAndStatusBySerialAndChannel" ,any(),any(),any(),any());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateStatusAndMessageBySerialAndChannel" ,any(),any(),any(),any());
        when(iLendBasicService, "queryBySerialAndChannel" ,any(),any()).thenReturn(new LendOrder());
        when(iLendBasicService, "queryByOrderNoAndChannel" ,any(),any()).thenReturn(new LendOrder());
        when(iLendTrialService, "lendTrial" ,any()).thenReturn(LendTrialResp.builder().totalLendAmount(0).totalRepayAmount(0).fee(0).feeRate(0.0).planResps(new ArrayList<>()).build());
        when(iUserService, "queryByCuidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        doAnswer( invocation -> {return null; }).when(iUserService, "updateDefaultCard" ,any(),any(),any());
        when(iUserService, "queryByCuid" ,any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(iUserService, "registerUser" ,any(),any(),any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUid" ,any()).thenReturn(new UserInfo());
        when(iCardBasicService, "queryByCuidAndChannelAndCardNo" ,any(),any(),any()).thenReturn(new BindCard());
        when(iCardBasicService, "getCardByCardNo" ,any()).thenReturn(new CardWrapper());
        when(iCardBasicService, "getCardByCardId" ,any()).thenReturn(new CardWrapper());
        when(iCardBasicService, "getUserCards" ,any(),any(),any(),any()).thenReturn(Lists.newArrayList());
        when(configsUtil, "getEgressMapping" ).thenReturn(Maps.newHashMap());
        when(configsUtil, "getMobileWhiteList" ).thenReturn(Maps.newHashMap());
        when(configsUtil, "getChannelBusinessType" ,any()).thenReturn(new String());
        when(configsUtil, "getChannelLendSource" ,any()).thenReturn(new String());
        when(configsUtil, "getChannelParam" ,any()).thenReturn(new JSONObject());
        HttpReqContextLocal.creation();
        lendTrialHandlerService.handle(LendTrialRequest.builder().amount(100000).stage(12).build());
    }
}

