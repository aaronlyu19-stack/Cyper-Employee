package cn.caijiajia.channelcore.difference.jingdong.conver.repay;


import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongBatchDeductRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongBatchDeductResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;

@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "jingdongBatchDeduct")
public class JingdongBatchDeductConvert extends JingdongGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongBatchDeductRequest jingdongBatchDeductRequest = JSONObject.parseObject(obj.toString(), JingdongBatchDeductRequest.class);
        ValidateUtil.validate(jingdongBatchDeductRequest);
        return jingdongBatchDeductRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return  (JingdongBatchDeductResponse) obj;
    }

}
