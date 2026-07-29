package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.SetDefaultCardReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.SetDefaultCardResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindDefaultDebitCardBO;
import cn.caijiajia.channelcoreapi.service.card.SetDefaultCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 渠道设置默认卡接口
 *
 * @author 黄士民
 * @date 2025/2/11 20:14
 */
@Component
public class SetDefaultCardApiHandlerImpl implements IApiHandler<SetDefaultCardReq, SetDefaultCardResp> {

    @Autowired
    private SetDefaultCardService defaultCardService;

    @Override
    public String method() {
        return Method.SET_DEFAULT_CARD.getMethod();
    }


    @Override
    public SetDefaultCardResp handle(SetDefaultCardReq setDefaultCardReq) {
        BindDefaultDebitCardBO defaultCardBO = BindCardMapping.INSTANCE.convertBindDefaultDebitCardBO(setDefaultCardReq);

        return defaultCardService.setDefaultCard(defaultCardBO);

    }

    @Override
    public Class<SetDefaultCardReq> requestClass() {
        return SetDefaultCardReq.class;
    }
}
