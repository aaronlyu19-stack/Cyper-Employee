package cn.caijiajia.channelcore.difference.yqg.service.card;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.entity.card.YqgQueryCardResponse.BankCard;
import cn.caijiajia.channelcore.difference.yqg.entity.card.YqgQueryCardResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


/**
 * <pre>
 * 洋钱罐查询已绑卡列表
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgQueryCardConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return YqgMethods.QUERY_CARD.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        QueryCardResponse queryCardResponse = (QueryCardResponse) responseBody;

        YqgQueryCardResponse yqgQueryCardResponse = new YqgQueryCardResponse();
        List<QueryCardResponse.CardResponse> cards = queryCardResponse.getBankCardList();
        if (CollectionUtils.isNotEmpty(cards)) {
            List<BankCard> bankCards = cards.stream()
                    .filter(cardResponse -> CommonConsts.PAYMENT_BIND_CARD.equals(cardResponse.getAssetBank()) && cardResponse.getSignStatus() == 1)
                    .sorted(Comparator.comparing(QueryCardResponse.CardResponse::getUpdatedAt).reversed())
                    .map(cardResponse -> BankCard.builder()
                            .bankCard(cardResponse.getCardNo())
                            .bankCode(cardResponse.getBankNo())
                            .bankName(cardResponse.getBankName())
                            .build())
                    .collect(Collectors.toList());
            yqgQueryCardResponse.setBankCardList(bankCards);
        }
        return yqgQueryCardResponse;
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
