package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author xun.wang
 * @description BindCardHandlerService
 * @date 2020/7/17 11:21 上午
 */
@RestFulHandler(name = "queryCard", describe = "【接口】查询卡列表接口")
public class QueryCardHandlerService extends AbsRestFulHandlerService<QueryCardRequest, DefaultResponseBody> {
    @Resource
    private UserInfoLocalService userInfoLocalService;
    @Resource
    private ICardBasicService cardBasicService;
    @Autowired
    private QueryCardWithoutUidHandlerService queryCardWithoutUidHandlerService;

    @Override
    public void verifyParameter(QueryCardRequest request) throws BizException {
        if (Indicator.Y.equals(request.getQueryCardWithoutUid())) {
            queryCardWithoutUidHandlerService.verifyParameter(request);
        }
    }

    @Override
    public DefaultResponseBody handle(QueryCardRequest queryCardRequest) throws ServiceException {
        if (Indicator.Y.equals(queryCardRequest.getQueryCardWithoutUid())) {
            return queryCardWithoutUidHandlerService.handle(queryCardRequest);
        }
        String cuid = queryCardRequest.getUserId();
        String channel = HttpReqContextLocal.getChannel();

        UserInfo user = userInfoLocalService.getUserByCuidAndChannel(cuid, channel);

        List<BindCard> list = cardBasicService.getUserCardsByUid(user.getUid(), channel, queryCardRequest.getBankCardType(), CardSignStatusEnum.Y);

        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(user).map(UserInfo::getUid).orElse(""));
        List<BindCard> cardList = Lists.newArrayList();
        List<String> cardNoList = Lists.newArrayList();
        if (BooleanUtils.isTrue(queryCardRequest.getDistinct())) {
            for (BindCard bindCard : list) {
                if(!cardNoList.contains(bindCard.getBankCardNo())){
                    cardList.add(bindCard);
                    cardNoList.add(bindCard.getBankCardNo());
                }
            }
        }else{
            cardList = list;
        }
        return convertToResponse(cardList, user);
    }

    private QueryCardResponse convertToResponse(List<BindCard> list, UserInfo user) {
        String defaultCardNo = user.getDefaultLendCard();

        List<QueryCardResponse.CardResponse> cards = list.stream()
                .map(item -> {
                    QueryCardResponse.CardResponse c = new QueryCardResponse.CardResponse();
                    c.setBankNo(item.getBankCode());
                    c.setBankName(item.getBankName());
                    c.setCardType(item.getCardType());
                    if (StringUtils.equals(item.getBankCardNo(), defaultCardNo)) {
                        c.setIsDefaultCard(1);
                    }
                    c.setSignStatus(StringUtils.equals(CardSignStatusEnum.Y.name(), item.getSignStatus()) ? 1 : 0);
                    c.setCardNo(item.getBankCardNo());
                    c.setMobile(item.getMobile());
                    c.setCardId(item.getCardId());
                    c.setUserName(item.getName());
                    c.setIdNo(item.getIdNo());
                    c.setAssetBank(item.getAssetBank());
                    c.setUpdatedAt(item.getUpdatedAt());
                    c.setSerial(item.getSerial());
                    return c;
                }).collect(Collectors.toList());

        QueryCardResponse cardsResponse = new QueryCardResponse();
        cardsResponse.setUserId(user.getCuid());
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
