package cn.caijiajia.channelcore.difference.zhongan.handle;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import org.apache.commons.lang.StringUtils;
import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestFulHandler(name = "zhonganQueryCard", describe = "【接口】众安查询卡列表接口")
public class ZhonganQueryCardHandlerService extends AbsRestFulHandlerService<QueryCardRequest, DefaultResponseBody> {
	private static final String CONTEXT_USERINFO = "zhonganQueryCardHandlerService_request_context_userinfo";
	@Resource
    private UserInfoLocalService userInfoLocalService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private AccountServiceImpl accountServiceImpl;
    
    @Override
    public void verifyParameter(QueryCardRequest request) {
    	String cuid = request.getUserId();
    	UserInfo user = userInfoLocalService.getUserByCuidAndChannel( cuid , HttpReqContextLocal.getChannel() );
    	if (user == null) {
    		throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
    	}
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(user).map(UserInfo::getUid).orElse(""));
        HttpReqContextLocal.get().refreshArgument(CONTEXT_USERINFO, user);
    }

    @Override
    public QueryCardResponse handle(QueryCardRequest queryCardRequest) {
        String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = (UserInfo) HttpReqContextLocal.getArgs().get(CONTEXT_USERINFO);
        List<BindCard> list = cardBasicService.getUserCards(userInfo.getCuid(),channel, queryCardRequest.getBankCardType());
        UserInfo user = userInfoLocalService.getUserByCuidAndChannel(userInfo.getCuid(),channel);
        return convertToResponse(list,user);
    }

	private QueryCardResponse convertToResponse(List<BindCard> list, UserInfo user) {
        String defaultCardNo = user.getDefaultLendCard();
        UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
                .uid(user.getUid()).channel(user.getChannel()).build());
        if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
        	//如果是轻资产根据轻资产资方且签约次数大于0的卡片(确保用户在众安签约一次能查询到记录)
            list = list.stream().filter(bindCard -> userTradBusType.getLightAssetChannel().equals(bindCard.getAssetBank())
            		&& bindCard.getSignNum() > 0).collect(Collectors.toList());
        } else {
            //如果是重资产返回所有资方不为空已签约的卡片
            list = list.stream().filter(bindCard -> StringUtils.isNotBlank(bindCard.getAssetBank()) 
            		&& "Y".equals(bindCard.getSignStatus())).collect(Collectors.toList());
        }
        List<QueryCardResponse.CardResponse> cards = list.stream().map(item -> {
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
