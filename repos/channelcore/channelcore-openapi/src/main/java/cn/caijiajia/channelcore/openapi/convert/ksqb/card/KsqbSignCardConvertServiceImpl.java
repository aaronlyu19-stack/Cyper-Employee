package cn.caijiajia.channelcore.openapi.convert.ksqb.card;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.facade.Request;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;


/**
 * 绑卡签约
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class KsqbSignCardConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.SIGNING_CARD;
    }


    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        SigningCardRequest signingCardRequest = (SigningCardRequest) request;
        JSONPath.set(resp, "$.data.institution_bank_card_id", signingCardRequest.getCardId());
        return resp;
    }


    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }
}
