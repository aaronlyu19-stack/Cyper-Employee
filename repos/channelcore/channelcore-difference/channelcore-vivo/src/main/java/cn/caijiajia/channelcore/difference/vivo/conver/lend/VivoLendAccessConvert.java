package cn.caijiajia.channelcore.difference.vivo.conver.lend;

import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendAccessRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendAccessResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;

/**
 * 借款准入
 */
@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "lendAccess")
public class VivoLendAccessConvert extends VivoGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        VivoLendAccessRequest vivoLendAccessRequest = JSONObject.parseObject(obj.toString(), VivoLendAccessRequest.class);
        ValidateUtil.validate(vivoLendAccessRequest);

        return vivoLendAccessRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        VivoLendAccessResponse vivoLendAccessResponse = (VivoLendAccessResponse) obj;
        return VivoResponseBody.success(vivoLendAccessResponse);
    }


}
