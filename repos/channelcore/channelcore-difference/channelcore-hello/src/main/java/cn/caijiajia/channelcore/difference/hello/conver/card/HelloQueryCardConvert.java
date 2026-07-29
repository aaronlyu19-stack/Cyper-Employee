package cn.caijiajia.channelcore.difference.hello.conver.card;

import java.util.List;
import java.util.stream.Collectors;

import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.card.HelloQueryCardResponse;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.card.HelloQueryCardsRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;


/**
 * @author xun.wang
 * @description CreditApplyConvert
 * @date 2020/7/22 1:58 下午
 */
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey =  "queryCard")
public class HelloQueryCardConvert extends HelloGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        HelloQueryCardsRequest helloAccessRequest= JSONObject.parseObject(obj.toString(), HelloQueryCardsRequest.class);
        ValidateUtil.validate(helloAccessRequest);

        QueryCardRequest qcr=new QueryCardRequest();
        qcr.setUserId(helloAccessRequest.getOpenId());
        qcr.setBankCardType(CardType.DEBIT.name());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCardResponse queryCardResponse=(QueryCardResponse)obj;

        List<QueryCardResponse.CardResponse> cards=queryCardResponse.getBankCardList();
        //转换成列表
        List<HelloQueryCardResponse.CardResponse> cardResponseList=cards.stream().map(item->{
            return HelloQueryCardResponse.CardResponse.build(item.getCardNo());
        }).collect(Collectors.toList());

        HelloQueryCardResponse cardResponse=new HelloQueryCardResponse();
        cardResponse.setResult(cardResponseList);
        return cardResponse;
    }

}
