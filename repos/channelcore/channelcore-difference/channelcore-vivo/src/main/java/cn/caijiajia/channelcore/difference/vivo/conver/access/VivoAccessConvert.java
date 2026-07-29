package cn.caijiajia.channelcore.difference.vivo.conver.access;

import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.access.VivoAccessRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.access.VivoAccessResponse;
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


@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "access")
public class VivoAccessConvert extends VivoGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("vivo撞库请求参数:{}", requestBody);
        VivoAccessRequest vivoAccessRequest = JSON.parseObject(requestBody, VivoAccessRequest.class);
        ValidateUtil.validate(vivoAccessRequest);
        String idNoMd5 = vivoAccessRequest.getIdNo();
        String productId = vivoAccessRequest.getProductId();
        String mobileMd5 = vivoAccessRequest.getMobile();
        String openId = vivoAccessRequest.getOpenId();
        AccessExtendRequest ar = AccessExtendRequest.accessV1RequestBuilder()
    	        .channel(VivoSystemConstant.RouteName_Code)
    	        .idNo(null).idNoMd5(idNoMd5)
    	        .md5(idNoMd5).md5Type(MD5_TYPE_CERTIFICATENO).mobile(null)
    	        .mobileMd5(mobileMd5).name(null)
    	        .userId(openId)
            .build();
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ar).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo=new JSONObject();
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MD5TYPE,MD5_TYPE_CERTIFICATENO.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_AccessStep, AccessStepEnum.ACCESS.name());
        ar.setExtInfo(extInfo.toJSONString());
        ar.setProductId(productId);
        ar.setExtJsonObject(extInfo);
        return ar;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody=(DefaultResponseBody) obj;
        Integer isAllowed=0;
        String reason="";
        if(defaultResponseBody !=null ){
            isAllowed=RespChannelCoreCode.SUCCESS.getCode().equals(defaultResponseBody.getReasonCode())?1:0;
            reason=defaultResponseBody.getReasonMsg();
        }
        VivoAccessResponse vivoAccessResponse= VivoAccessResponse.builder()
                .isAllowed(isAllowed)
                .reason(reason)
                .build();
        //如撞库通过：isAllowed 返回1；isPreferredUser 返回 1或者 0
        if (isAllowed == 1) {
            JSONObject accessOutPutData = HttpReqContextLocal.getArgs().get("accessOutPutData") == null ? new JSONObject() : (JSONObject) HttpReqContextLocal.getArgs().get("accessOutPutData");
            vivoAccessResponse.setIsPreferredUser(accessOutPutData.getString("qm_mdl_lvl"));
        }
        return VivoResponseBody.success(vivoAccessResponse);
    }
}
