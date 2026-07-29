package cn.caijiajia.channelcore.difference.fql.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlQueryCardRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlQueryCardResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;
import java.util.List;


/**
 * <pre>
 * 查询用户已绑定的银行卡
 * </pre>
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "queryCard")
public class FqlQueryCardConvertor extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        FqlQueryCardRequest fqlQueryCardRequest = JSON.parseObject(requestBody, FqlQueryCardRequest.class);
        ValidateUtil.validate(fqlQueryCardRequest);
        QueryCardRequest qcr = new QueryCardRequest();
        qcr.setUserId(fqlQueryCardRequest.getOpenId());
        qcr.setBankCardType(CardType.DEBIT.name());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof QueryCardResponse, () -> new ParamConvertException("QueryBankResponse Illegal"));
        QueryCardResponse defaultResponseBody = (QueryCardResponse) obj;

        List<FqlQueryCardResponse.BankCard> bankCards = Lists.newArrayList();
        List<QueryCardResponse.CardResponse> cards = defaultResponseBody.getBankCardList();
        if (CollectionUtils.isNotEmpty(cards)) {
            cards.stream()
                    .filter(cardResponse -> CommonConsts.PAYMENT_BIND_CARD.equals(cardResponse.getAssetBank()) && cardResponse.getSignStatus() == 1)
                    .sorted(Comparator.comparing(QueryCardResponse.CardResponse::getUpdatedAt).reversed())
                    .forEach(cardResponse -> {
                        String bankName = cardResponse.getBankName();
                        FqlQueryCardResponse.BankCard bankCard = new FqlQueryCardResponse.BankCard();
                        bankCard.setCardNo(StringUtils.right(cardResponse.getCardNo(), 4));
                        bankCard.setBankName(bankName);
                        bankCard.setCardIndex(cardResponse.getSerial());
                        bankCards.add(bankCard);
                    });
        }
        FqlQueryCardResponse fqlQueryCardResponse = new FqlQueryCardResponse();
        fqlQueryCardResponse.setCardList(bankCards);
        return fqlQueryCardResponse;
    }
}
