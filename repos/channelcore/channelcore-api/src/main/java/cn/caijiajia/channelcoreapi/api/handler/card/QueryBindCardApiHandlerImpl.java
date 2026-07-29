package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.QueryBindCardReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.QueryBindCardResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.domain.card.BindCardInfoBO;
import cn.caijiajia.channelcoreapi.service.card.QueryCardService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 查询绑定的银行卡列表
 *
 * @author 黄士民
 * @date 2025/2/11 15:11
 */
@Component
public class QueryBindCardApiHandlerImpl implements IApiHandler<QueryBindCardReq, QueryBindCardResp> {

    @Autowired
    private QueryCardService queryCardService;

    @Override
    public String method() {
        return Method.BIND_CARD_QUERY.getMethod();
    }

    @Override
    public QueryBindCardResp handle(QueryBindCardReq queryBindCardReq) {
        ValidateUtil.checkArgument(!StringUtils.isAllBlank(queryBindCardReq.getCuid(), queryBindCardReq.getChannelCreditSerial()), "用户id和授信流水号不能同时为空");
        List<BindCardInfoBO> cardInfoList = queryCardService.findBindCardRecordList(queryBindCardReq);
        final QueryBindCardResp queryBindCardResp = new QueryBindCardResp()
                .setBankCardList(cardInfoList)
                .setCuid(queryBindCardReq.getCuid())
                .setChannel(queryBindCardReq.getChannel());
        return RespUtil.createSuccessResp(queryBindCardResp);
    }

    @Override
    public Class<QueryBindCardReq> requestClass() {
        return QueryBindCardReq.class;
    }
}
