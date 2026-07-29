package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.defaults.IBindCardHandlerService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;



/**
 * 交易发送短信
 * (借还款)二次绑卡
 */
@RestFulHandler(name = "tradeSms", describe = "【接口】交易发送短信")
public class TradeSmsHandlerService extends AbsRestFulHandlerService<BindCardRequest, BindCardResponse> {

    @Autowired
    private IBindCardHandlerService bindCardHandlerService;
    @Autowired
    private BindCardWithoutUidHandlerService bindCardWithoutUidHandlerService;

    @Override
    public void verifyParameter(BindCardRequest request) throws BizException {
        // 预借款绑卡
        if (Indicator.Y.equals(request.getBindCardWithoutUid())) {
            bindCardWithoutUidHandlerService.verifyParameter(request);
            return;
        }
        if (StringUtils.equals(CardType.CREDIT.name(), request.getCardType())) {
            Integer cardLimit = request.getCardLimit();
            if (null == cardLimit || cardLimit <= 0) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "信用卡额度不能为空");
            }
        }
    }

    @Override
    public BindCardResponse handle(BindCardRequest request) throws ServiceException {
        // 无uid绑卡
        if (Indicator.Y.equals(request.getBindCardWithoutUid())) {
            return bindCardWithoutUidHandlerService.handle(request);
        }
        return bindCardHandlerService.handle(request);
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
