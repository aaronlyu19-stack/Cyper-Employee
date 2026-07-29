package cn.caijiajia.channelcore.difference.jingdong.conver.card;


import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.card.JingdongChangeCardRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.card.JingdongChangeCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;

@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "jingdongChangeCard")
public class JingdongChangeCardConvert extends JingdongGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongChangeCardRequest jingdongChangeCardRequest = JSONObject.parseObject(obj.toString(), JingdongChangeCardRequest.class);
        ValidateUtil.validate(jingdongChangeCardRequest);
        return jingdongChangeCardRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (JingdongChangeCardResponse) obj;
    }

}
