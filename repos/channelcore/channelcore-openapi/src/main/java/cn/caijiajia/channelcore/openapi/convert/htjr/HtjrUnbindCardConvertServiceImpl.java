package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.UnbindCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * 解绑卡
 */
@Service
public class HtjrUnbindCardConvertServiceImpl implements IConvertService {

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String scene() {
        return RouteKey.UNBIND_CARD;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);

        UnbindCardRequest unbindCardRequest = (UnbindCardRequest) requestBody;
        BindCard bindCard = bindCardWrapMapper.getCardBySerial(channel, unbindCardRequest.getUserId(), unbindCardRequest.getCardId());
        PreconditionUtil.checkArgument(Objects.nonNull(bindCard) && CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus()), () -> new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_RECORD_NOT_FOUND));

        unbindCardRequest.setCardNo(bindCard.getBankCardNo());
        unbindCardRequest.setCardId(bindCard.getCardId());
        return unbindCardRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
    }
}
