package cn.caijiajia.channelcore.difference.zhongan.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganQueryCardsRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganQueryCardsResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;

import java.util.ArrayList;
import java.util.List;


@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "zhonganQueryCard")
public class ZhonganQueryCardConvert extends ZhonganGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganQueryCardsRequest zhonganQueryCardsRequest = JSONObject.parseObject(obj.toString(), ZhonganQueryCardsRequest.class);
        ValidateUtil.validate(zhonganQueryCardsRequest);

        QueryCardRequest qcr = new QueryCardRequest();
        qcr.setUserId(zhonganQueryCardsRequest.getThirdUserNo());
        qcr.setBankCardType(CardType.DEBIT.name());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCardResponse queryCardResponse = (QueryCardResponse) obj;
        List<QueryCardResponse.CardResponse> cards = queryCardResponse.getBankCardList();
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        List<ZhonganQueryCardsResponse> result = new ArrayList<>();
        zhonganResponseBody.setResult(result);
        if (CollectionUtils.isNotEmpty(cards)) {
            for (QueryCardResponse.CardResponse card : cards) {
                result.add(this.getCardResponse(card));
            }
        }

        return zhonganResponseBody;
    }


    private ZhonganQueryCardsResponse getCardResponse(QueryCardResponse.CardResponse card) {
        return ZhonganQueryCardsResponse.builder()
                .bankCode(card.getBankNo())
                .bankName(card.getBankName())
                .cardNo(card.getCardNo())
                .isRelationCard(card.getIsDefaultCard() == 1 ? "1" : "2")
                .certiNo(card.getIdNo())
                .name(card.getUserName())
                .mobile(card.getMobile())
                .status(card.getSignStatus() == 1 ? "1" : "2")
                .build();
    }


}
