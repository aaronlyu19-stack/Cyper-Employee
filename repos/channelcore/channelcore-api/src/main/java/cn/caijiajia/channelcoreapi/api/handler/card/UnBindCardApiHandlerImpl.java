package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.ChannelUnBindCardReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.UnBindCardResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.UnBindCardBO;
import cn.caijiajia.channelcoreapi.service.card.UnBindCardService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 解绑卡逻辑
 *
 * @author 黄士民
 * @date 2025/2/14 17:52
 */
@Component
public class UnBindCardApiHandlerImpl implements IApiHandler<ChannelUnBindCardReq, UnBindCardResp> {

    @Autowired
    private UnBindCardService unBindCardService;

    @Autowired
    private LockService lockService;

    @Override
    public String method() {
        return Method.UN_BIND_CARD.getMethod();
    }

    @Override
    public UnBindCardResp handle(ChannelUnBindCardReq unBindCardReq) {
        String bindSerial = unBindCardReq.getUnBindCardSerial();
        String channel = unBindCardReq.getChannel();
        String lockKey = String.format(LockKey.UN_BIND_CARD_LOCK_KEY, bindSerial, channel);

        return lockService.lock(lockKey, () -> {
            // 转换内部BO
            UnBindCardBO unBindCardBO = BindCardMapping.INSTANCE.convertUnBindCardBO(unBindCardReq);

            // 调用解绑卡接口
            return unBindCardService.unBindCard(unBindCardBO);
        });
    }

    @Override
    public Class<ChannelUnBindCardReq> requestClass() {
        return ChannelUnBindCardReq.class;
    }
}
