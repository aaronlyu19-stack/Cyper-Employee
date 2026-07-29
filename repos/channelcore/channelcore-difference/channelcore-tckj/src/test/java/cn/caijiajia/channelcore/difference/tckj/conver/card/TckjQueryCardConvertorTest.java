package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjQueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 15:05
 */
public class TckjQueryCardConvertorTest {

    @InjectMocks
    private TckjQueryCardConvertor tckjQueryCardConvertor;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.TCKJ.getChannel());

    }

    @Test
    public void convertorToRequest() {
        TckjQueryCardRequest tckjQueryCardRequest = TckjQueryCardRequest.builder()
                .openId("111111")
                .build();

        Request request = tckjQueryCardConvertor.convertorToRequest(JSON.toJSONString(tckjQueryCardRequest));

    }

    @Test
    public void convertToDto() {
        // Arrange
        List<QueryCardResponse.CardResponse> cards = new ArrayList<>();
        QueryCardResponse.CardResponse cardResponse = new QueryCardResponse.CardResponse();
        cardResponse.setAssetBank("PAYMENT_BIND_CARD");
        cardResponse.setSignStatus(1);
        cardResponse.setCardType("VISA");
        cardResponse.setCardNo("1234567890123456");
        cardResponse.setBankNo("1234");
        cardResponse.setMobile("12345678901");
        cards.add(cardResponse);

        QueryCardResponse queryCardResponse = new QueryCardResponse();
        queryCardResponse.setBankCardList(cards);
        // Act
        Response response = tckjQueryCardConvertor.convertToDto(queryCardResponse);



    }
}