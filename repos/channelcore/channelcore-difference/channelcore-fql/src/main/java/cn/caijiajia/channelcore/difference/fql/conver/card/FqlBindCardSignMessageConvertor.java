package cn.caijiajia.channelcore.difference.fql.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardSignMessageRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardSignMessageResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;


/**
 * <pre>
 * 绑卡请求参数转换
 * </pre>
 *
 * @author admin
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "bindCardSignMessage")
public class FqlBindCardSignMessageConvertor extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlBindCardSignMessageRequest signMessageRequest = JSON.parseObject(obj.toString(), FqlBindCardSignMessageRequest.class);
        ValidateUtil.validate(signMessageRequest);
        return signMessageRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (FqlBindCardSignMessageResponse)obj;
    }

}
