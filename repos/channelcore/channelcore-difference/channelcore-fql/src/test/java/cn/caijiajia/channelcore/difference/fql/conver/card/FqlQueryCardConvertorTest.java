package cn.caijiajia.channelcore.difference.fql.conver.card;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlQueryCardRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlQueryCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/10 23:00
 */
public class FqlQueryCardConvertorTest {

    @InjectMocks
    private FqlQueryCardConvertor fqlQueryCardConvertor;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.FQL.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.FQL.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.FQL.getChannel());
    }

    @Test
    public void convertorToRequest() {
        FqlQueryCardRequest fqlQueryCardRequest = new FqlQueryCardRequest();
        fqlQueryCardRequest.setOpenId("testOpenId");
        Request request = fqlQueryCardConvertor.convertorToRequest(JSON.toJSONString(fqlQueryCardRequest));
    }

    @Test
    public void convertToDto() {
        // Prepare data
        QueryCardResponse queryCardResponse = new QueryCardResponse();
        QueryCardResponse.CardResponse cardResponse1 = new QueryCardResponse.CardResponse();
        cardResponse1.setAssetBank(CommonConsts.PAYMENT_BIND_CARD);
        cardResponse1.setSignStatus(1);
        cardResponse1.setBankName("Bank1");
        cardResponse1.setCardNo("1234");
        cardResponse1.setSerial(String.valueOf(1));
        cardResponse1.setUpdatedAt(new Date());
        QueryCardResponse.CardResponse cardResponse2 = new QueryCardResponse.CardResponse();
        cardResponse2.setAssetBank(CommonConsts.PAYMENT_BIND_CARD);
        cardResponse2.setSignStatus(1);
        cardResponse2.setBankName("Bank2");
        cardResponse2.setCardNo("5678");
        cardResponse2.setSerial(String.valueOf(2));
        cardResponse2.setUpdatedAt(new Date());
        queryCardResponse.setBankCardList(Lists.newArrayList(cardResponse1, cardResponse2));

        // Execute the method
        FqlQueryCardResponse response = (FqlQueryCardResponse) fqlQueryCardConvertor.convertToDto(queryCardResponse);

    }
}