package cn.caijiajia.channelcore.difference.vivo.conver.repay;

import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayAccessRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayAccessResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "repayAccess")
public class VivoRepayAccessConvert extends VivoGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        VivoRepayAccessRequest vivoRepayAccessRequest = JSONObject.parseObject(obj.toString(), VivoRepayAccessRequest.class);
        ValidateUtil.validate(vivoRepayAccessRequest);

        return vivoRepayAccessRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        VivoRepayAccessResponse vivoRepayAccessResponse = (VivoRepayAccessResponse) obj;
        return VivoResponseBody.success(vivoRepayAccessResponse);
    }


}
