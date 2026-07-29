package cn.caijiajia.channelcore.openapi.convert.lxj;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * <pre>
 * 乐享借绑卡信息查询
 * </pre>
 */
@Service
public class LxjQueryCardConvertServiceImpl implements IConvertService {

    @Autowired
    private ParamHandleService paramHandleService;

    @Override
    public String scene() {
        return RouteKey.QUERY_CARD;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        QueryCardResponse queryCardResponse = (QueryCardResponse) responseBody;
        List<QueryCardResponse.CardResponse> bankCardList = queryCardResponse.getBankCardList();
        if(CollectionUtils.isNotEmpty(bankCardList)){
            //过滤出payment的绑卡记录返回,payment的绑卡记录有bankCode
            bankCardList = bankCardList.stream().filter(c -> CommonConsts.PAYMENT_BIND_CARD.equals(c.getAssetBank())).collect(Collectors.toList());
            queryCardResponse.setBankCardList(bankCardList);
        }
        // 配置化参数转换
        resp = paramHandleService.responseConvert(queryCardResponse);
        return resp;
    }


    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
    }
}
