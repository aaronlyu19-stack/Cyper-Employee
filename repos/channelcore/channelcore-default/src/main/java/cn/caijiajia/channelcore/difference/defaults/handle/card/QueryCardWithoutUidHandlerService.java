package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 无Uid查询绑卡列表
 *
 * @author wanagtaotao
 * @date 2025/5/21
 */
@RestFulHandler(name = "queryCardWithoutUid", describe = "【接口】无Uid查询卡列表接口")
public class QueryCardWithoutUidHandlerService extends AbsRestFulHandlerService<QueryCardRequest, DefaultResponseBody> {

    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public void verifyParameter(QueryCardRequest request) throws BizException {
    }

    @Override
    public DefaultResponseBody handle(QueryCardRequest queryCardRequest) throws ServiceException {
        String cuid = queryCardRequest.getUserId();
        String channel = HttpReqContextLocal.getChannel();
        // 渠道用户id查询绑卡记录
        List<BindCard> list = cardBasicService.getUserCards(cuid, channel, queryCardRequest.getBankCardType(), CardSignStatusEnum.Y);

        // 去重
        List<BindCard> cardList = Lists.newArrayList();
        List<String> cardNoList = Lists.newArrayList();
        if (BooleanUtils.isTrue(queryCardRequest.getDistinct())) {
            for (BindCard bindCard : list) {
                if (!cardNoList.contains(bindCard.getBankCardNo())) {
                    cardList.add(bindCard);
                    cardNoList.add(bindCard.getBankCardNo());
                }
            }
        } else {
            cardList = list;
        }
        // 卡列表转换
        return convertToResponse(cardList, cuid);
    }

    private QueryCardResponse convertToResponse(List<BindCard> list, String cuid) {
        // 最新的绑卡记录为默认卡
        final Optional<String> lastBindSerial = list.stream().max(Comparator.comparing(BindCard::getUpdatedAt)).map(BindCard::getSerial);
        List<QueryCardResponse.CardResponse> cards = list.stream()
                .map(item -> {
                    QueryCardResponse.CardResponse c = new QueryCardResponse.CardResponse();
                    c.setBankNo(item.getBankCode());
                    c.setBankName(item.getBankName());
                    c.setCardType(item.getCardType());
                    c.setSignStatus(StringUtils.equals(CardSignStatusEnum.Y.name(), item.getSignStatus()) ? 1 : 0);
                    c.setCardNo(item.getBankCardNo());
                    c.setMobile(item.getMobile());
                    c.setCardId(item.getCardId());
                    c.setUserName(item.getName());
                    c.setIdNo(item.getIdNo());
                    c.setAssetBank(item.getAssetBank());
                    c.setUpdatedAt(item.getUpdatedAt());
                    c.setSerial(item.getSerial());
                    if (lastBindSerial.map(s -> s.equals(item.getSerial())).orElse(false)) {
                        c.setIsDefaultCard(1);
                    }
                    return c;
                }).collect(Collectors.toList());

        QueryCardResponse cardsResponse = new QueryCardResponse();
        cardsResponse.setUserId(cuid);
        cardsResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        cardsResponse.setBankCardList(cards);
        return cardsResponse;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
