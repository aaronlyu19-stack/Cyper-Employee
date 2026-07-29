package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.difference.zhongan.conver.card.ZhonganQueryCardConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.ArrayList;
import java.util.List;

public class ZhonganQueryCardConvertTest extends PowerMockBaseTest {


    @InjectMocks
    private ZhonganQueryCardConvert zhonganQueryCardConvert;

    @Test
    public void convertorToRequest() {
        zhonganQueryCardConvert.convertorToRequest(JSONObject.parseObject("{\"apiName\":\"queryUserBankList\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 16:53:07\",\"outerCreditApplyNo\":\"HB202205231953292490264069\",\"cardType\":\"1\",\"reqNo\":\"3b7a1f42-6187-4b14-a4d9-0fdc5ba3610c\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_204351308\"}"));
    }

    @Test
    public void convertToDto() {
        QueryCardResponse queryCardResponse=new QueryCardResponse();

        List<QueryCardResponse.CardResponse> cards =new ArrayList<>();
        QueryCardResponse.CardResponse cardResponse=new QueryCardResponse.CardResponse();
        cardResponse.setSignStatus(1);
        cardResponse.setIsDefaultCard(1);
        cards.add(cardResponse);
        queryCardResponse.setBankCardList(cards);
        zhonganQueryCardConvert.convertToDto(queryCardResponse);
    }
}