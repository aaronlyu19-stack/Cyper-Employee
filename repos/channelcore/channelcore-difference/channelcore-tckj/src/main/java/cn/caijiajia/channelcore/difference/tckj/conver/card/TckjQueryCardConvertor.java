package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tckj.constants.card.TckjCardType;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjQueryCardRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjQueryCardResponse;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjQueryCardResponse.BankCard;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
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

import java.util.Comparator;
import java.util.List;


/**
 * <pre>
 * 撞库请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "queryCard")
public class TckjQueryCardConvertor extends TckjGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjQueryCardRequest tckjQueryCardRequest = JSON.parseObject(requestBody, TckjQueryCardRequest.class);
        ValidateUtil.validate(tckjQueryCardRequest);
        QueryCardRequest qcr = new QueryCardRequest();
        qcr.setUserId(tckjQueryCardRequest.getOpenId());
        qcr.setBankCardType(CardType.DEBIT.name());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof QueryCardResponse, () -> new ParamConvertException("QueryBankResponse Illegal"));
        QueryCardResponse defaultResponseBody = (QueryCardResponse) obj;

        TckjQueryCardResponse queryCardResponse = new TckjQueryCardResponse();
        List<QueryCardResponse.CardResponse> cards = defaultResponseBody.getBankCardList();
        if (CollectionUtils.isNotEmpty(cards)) {
            List<BankCard> bankCards = Lists.newArrayList();
            cards.stream()
                    .filter(cardResponse -> CommonConsts.PAYMENT_BIND_CARD.equals(cardResponse.getAssetBank()) && cardResponse.getSignStatus() == 1)
                    .sorted(Comparator.comparing(QueryCardResponse.CardResponse::getUpdatedAt).reversed())
                    .forEach(cardResponse -> {
                        TckjCardType tckjCardType = TckjCardType.valueFrom(cardResponse.getCardType());
                        PreconditionUtil.checkArgument(tckjCardType != null, () -> new ParamConvertException("CardType Illegal"));
                        bankCards.add(BankCard.builder()
                                .bankCard(cardResponse.getCardNo())
                                .cardType(tckjCardType.getCode())
                                .openBank(cardResponse.getBankNo())
                                .phone(cardResponse.getMobile())
                                .build());
                    });
            queryCardResponse.setBankCardList(bankCards);
        }
        return queryCardResponse;
    }
}
