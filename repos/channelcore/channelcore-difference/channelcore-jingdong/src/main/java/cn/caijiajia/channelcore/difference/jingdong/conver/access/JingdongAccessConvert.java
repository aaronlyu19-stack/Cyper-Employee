package cn.caijiajia.channelcore.difference.jingdong.conver.access;

import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.access.JingdongAccessRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.access.JingdongAccessResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.access.AccessTargetInterface;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.util.Optional;

import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;

@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "jingdongAccess")
public class JingdongAccessConvert extends JingdongGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("JD撞库请求参数:{}", requestBody);
        JingdongAccessRequest jingdongAccessRequest = JSON.parseObject(requestBody, JingdongAccessRequest.class);
        ValidateUtil.validate(jingdongAccessRequest);
        String idNoMd5 =  jingdongAccessRequest.getUserInfo().getEncryptedCertNo();
        AccessExtendRequest ar = AccessExtendRequest.accessV1RequestBuilder()
	        .channel(JingdongSystemConstant.RouteName_Code)
	        .idNoMd5(idNoMd5)
	        .md5(idNoMd5).md5Type(MD5_TYPE_CERTIFICATENO)
	        .name(jingdongAccessRequest.getUserInfo().getUsername())
            .userId(jingdongAccessRequest.getUserInfo().getUserId())
            .build();
        HttpReqContextLocal.getArgs().put("userId",jingdongAccessRequest.getUserInfo().getUserId());
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ar).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo=new JSONObject();
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MD5TYPE,MD5_TYPE_CERTIFICATENO.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_AccessStep, AccessStepEnum.ACCESS.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDNOMD5, idNoMd5);
        ar.setExtInfo(extInfo.toJSONString());
        ar.setExtJsonObject(extInfo);
        return ar;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (JingdongAccessResponse) obj;
    }
}
