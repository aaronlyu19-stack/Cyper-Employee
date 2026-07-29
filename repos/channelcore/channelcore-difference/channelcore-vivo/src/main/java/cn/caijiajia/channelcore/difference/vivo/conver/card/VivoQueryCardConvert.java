package cn.caijiajia.channelcore.difference.vivo.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.card.VivoQueryCardResponse;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.card.VivoQueryCardsRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @author xun.wang
 * @description CreditApplyConvert
 * @date 2020/7/22 1:58 下午
 */
@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "queryCard")
public class VivoQueryCardConvert extends VivoGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        VivoQueryCardsRequest vivoQueryCardsRequest = JSONObject.parseObject(obj.toString(), VivoQueryCardsRequest.class);
        ValidateUtil.validate(vivoQueryCardsRequest);

        QueryCardRequest qcr = new QueryCardRequest();
        qcr.setUserId(vivoQueryCardsRequest.getOpenId());
        qcr.setBankCardType(CardType.DEBIT.name());
        // cardNo 不为空，返回匹配的卡数据
        HttpReqContextLocal.getArgs().put("cardNo", vivoQueryCardsRequest.getCardNo());

        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCardResponse queryCardResponse = (QueryCardResponse) obj;
        List<QueryCardResponse.CardResponse> cards = queryCardResponse.getBankCardList();
        VivoQueryCardResponse vivoQueryCardResponse = VivoQueryCardResponse.builder()
                .build();

        //根据卡片列表接口中的卡号（如果传递）和payment资方过滤该用户已经签约的卡片列表并返回
        cards = cards.stream().filter(cardResponse -> {
            return "PAYMENT".equals(cardResponse.getAssetBank()) && cardResponse.getSignStatus() == 1;
        }).collect(Collectors.toList());


        if (CollectionUtils.isNotEmpty(cards)) {
            String cardNo = (String) HttpReqContextLocal.getArgs().get("cardNo");
            if (StringUtils.isNotEmpty(cardNo)) {
                List<VivoQueryCardResponse.CardResponse> cardResponsesByCard = new ArrayList<>();
                for (QueryCardResponse.CardResponse card : cards) {
                    if (StringUtils.equals(cardNo, card.getCardNo())) {
                        cardResponsesByCard.add(this.getCardResponse(card));
                    }
                }
                vivoQueryCardResponse.setBankCards(cardResponsesByCard);
            } else {
                List<VivoQueryCardResponse.CardResponse> cardResponsesAll = new ArrayList<>();
                for (QueryCardResponse.CardResponse card : cards) {
                    cardResponsesAll.add(this.getCardResponse(card));
                }
                vivoQueryCardResponse.setBankCards(cardResponsesAll);
            }
        }

        return VivoResponseBody.success(vivoQueryCardResponse);
    }


    private VivoQueryCardResponse.CardResponse getCardResponse(QueryCardResponse.CardResponse card) {
        return VivoQueryCardResponse.CardResponse.builder()
                .bankCode(card.getBankNo())
                .bankName(card.getBankName())
                .mobilePhoneNo(card.getMobile())
                .cardNo(card.getCardNo())
                .isDefaultCard(card.getIsDefaultCard() == 1)
                .userName(card.getUserName())
                .bankCardId(card.getCardNo())
                .build();
    }


}
