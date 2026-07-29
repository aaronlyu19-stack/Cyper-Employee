package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.UnbindCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.bo.card.UnBindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IUnbindCardService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 解绑卡接口
 */
@RestFulHandler(name = "unbindCard", describe = "【接口】解绑卡接口")
public class UnbindCardHandlerService extends AbsRestFulHandlerService<UnbindCardRequest, DefaultResponseBody> {
    @Autowired
    private IUnbindCardService unbindCardService;

    @Override
    public void verifyParameter(UnbindCardRequest request) throws BizException {
    }

    @Override
    public DefaultResponseBody handle(UnbindCardRequest unbindCardRequest) throws ServiceException {
        UnBindCardInBo inBo = convertToBo(unbindCardRequest);
        boolean unbindCard = unbindCardService.unbindCard(inBo);
        if(unbindCard){
            return DefaultResponseBody.success();
        }
        return DefaultResponseBody.failure(ChannelBusinessErrorEnum.UNBIND_CARD_FAIL);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

    private UnBindCardInBo convertToBo(UnbindCardRequest unbindCardRequest){
        return UnBindCardInBo.builder()
                .serial(UuidUtil.randomUUID())
                .uid(unbindCardRequest.getUid())
                .cuid(unbindCardRequest.getUserId())
                .channel(unbindCardRequest.getChannel())
                .cardId(unbindCardRequest.getCardId())
                .cardNo(unbindCardRequest.getCardNo()).build();
    }
}
