package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.*;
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
public class CheckAndBindCardApiHandlerImpl implements IApiHandler<CheckBindCardReq, CheckAndBindCardResp> {

    @Autowired
    private CheckBindCardService checkBindCardService;

    @Autowired
    private BindCardApiHandlerImpl bindCardApiHandler;

    @Override
    public String method() {
        return Method.CHECK_AND_BIND_CARD.getMethod();
    }

    @Override
    public CheckAndBindCardResp handle(CheckBindCardReq checkBindCardReq) {
        final CheckBindCardBO checkBindCardBO = BindCardMapping.INSTANCE.convertCheckBindCardBO(checkBindCardReq);
        ValidateUtil.validate(checkBindCardBO);
        // 检查是否需要绑卡
        final Indicator checkBindCard = checkBindCardService.checkBindCard(checkBindCardBO);
        CheckAndBindCardResp  checkAndBindCardResp = new CheckAndBindCardResp();
        if (Indicator.Y.equals(checkBindCard)) {
            // 发起绑卡
            BindCardReq bindCardReq = checkBindCardService.enhanceBindCardReq(checkBindCardBO);
            BindCardResp bindCardResp = bindCardApiHandler.handle(bindCardReq);
            checkAndBindCardResp = BindCardMapping.INSTANCE.convertCheckAndBindCardResp(bindCardResp);
        }
        checkAndBindCardResp.setCheckBindStatus(checkBindCard);
        return RespUtil.createSuccessResp(checkAndBindCardResp);
    }


    @Override
    public Class<CheckBindCardReq> requestClass() {
        return CheckBindCardReq.class;
    }
}
