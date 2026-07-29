package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.difference.zhongan.conver.card.ZhonganQueryCardSignConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganQueryCardSignConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganQueryCardSignConvert zhonganQueryCardSignConvert;

    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        zhonganQueryCardSignConvert.convertorToRequest(JSONObject.parseObject("{\"apiName\":\"queryBindCard\",\"totalInstallmentNo\":12,\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 16:50:45\",\"stage\":\"LOAN\",\"outerCreditApplyNo\":\"HB202205261351340460184868\",\"reqNo\":\"e0a5eac4-ed5c-460c-bea1-5800d63646fe\",\"certiNo\":\"6301***12\",\"cardNo\":\"6214***59\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_209182649\",\"loanAmount\":3500} "));
    }

    @Test
    public void convertToDto() throws Exception{
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("cardNo","123321");

        QueryCardResponse queryCardResponse =new QueryCardResponse();
        List<QueryCardResponse.CardResponse> cards =new ArrayList<>();
        QueryCardResponse.CardResponse cardResponse=new QueryCardResponse.CardResponse();
        cardResponse.setIsDefaultCard(1);
        cardResponse.setCardNo("123321");
        cards.add(cardResponse);
        queryCardResponse.setBankCardList(cards);

        LendTrailLog lendTrailLog = new LendTrailLog();
        when(lendTrailLogWrapMapper, "getLendTrailLogByCuidAndChannelLatest", any(),any()).thenReturn(lendTrailLog);

        zhonganQueryCardSignConvert.convertToDto(queryCardResponse);
    }
}