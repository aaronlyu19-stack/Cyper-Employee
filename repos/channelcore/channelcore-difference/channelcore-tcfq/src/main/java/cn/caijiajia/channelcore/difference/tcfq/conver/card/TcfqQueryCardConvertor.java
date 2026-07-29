package cn.caijiajia.channelcore.difference.tcfq.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card.TcfqQueryCardRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card.TcfqQueryCardResponse;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card.TcfqQueryCardResponse.BankCard;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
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
 * 查询银行卡请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "queryCard")
public class TcfqQueryCardConvertor extends TcfqGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TcfqQueryCardRequest tcfqQueryCardRequest = JSON.parseObject(requestBody, TcfqQueryCardRequest.class);
        ValidateUtil.validate(tcfqQueryCardRequest);
        QueryCardRequest qcr = new QueryCardRequest();
        qcr.setUserId(tcfqQueryCardRequest.getUserId());
        qcr.setBankCardType(StringUtils.defaultString(tcfqQueryCardRequest.getCardType(), CardType.DEBIT.name()));
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof QueryCardResponse, () -> new ParamConvertException("QueryBankResponse Illegal"));
        QueryCardResponse defaultResponseBody = (QueryCardResponse) obj;

        List<BankCard> bankCards = Lists.newArrayList();
        List<QueryCardResponse.CardResponse> cards = defaultResponseBody.getBankCardList();
        if (CollectionUtils.isNotEmpty(cards)) {
            cards.stream()
                    .filter(cardResponse -> CommonConsts.PAYMENT_BIND_CARD.equals(cardResponse.getAssetBank()) && cardResponse.getSignStatus() == 1)
                    .sorted(Comparator.comparing(QueryCardResponse.CardResponse::getUpdatedAt).reversed())
                    .forEach(cardResponse -> {
                        bankCards.add(BankCard.builder()
                                .bankNo(cardResponse.getBankNo())
                                .bankName(cardResponse.getBankName())
                                .cardNo(cardResponse.getCardNo())
                                .cardType(cardResponse.getCardType())
                                .userMobile(cardResponse.getMobile())
                                .build());
                    });
        }
        return TcfqQueryCardResponse.tcfqQueryCardResponseBuilder()
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .bankCardList(bankCards).build();
    }
}
