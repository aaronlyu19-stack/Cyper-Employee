package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.CheckBindCardReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.CheckBindCardResp;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.CheckBindCardBO;
import cn.caijiajia.channelcoreapi.service.card.CheckBindCardService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 检查是否需要绑卡
 *
 * @author 黄士民
 * @date 2025/1/21 16:18
 */
@Service
public class CheckBindCardApiHandlerImpl implements IApiHandler<CheckBindCardReq, CheckBindCardResp> {

    @Autowired
    private CheckBindCardService checkBindCardService;

    @Override
    public String method() {
        return Method.CHECK_BIND_CARD.getMethod();
    }

    @Override
    public CheckBindCardResp handle(CheckBindCardReq checkBindCardReq) {
        final CheckBindCardBO checkBindCardBO = BindCardMapping.INSTANCE.convertCheckBindCardBO(checkBindCardReq);
        ValidateUtil.validate(checkBindCardBO);
        final Indicator checkBindCard = checkBindCardService.checkBindCard(checkBindCardBO);
        CheckBindCardResp checkBindCardResp = new CheckBindCardResp().setCheckBindStatus(checkBindCard);
        return RespUtil.createSuccessResp(checkBindCardResp);
    }


    @Override
    public Class<CheckBindCardReq> requestClass() {
        return CheckBindCardReq.class;
    }
}
