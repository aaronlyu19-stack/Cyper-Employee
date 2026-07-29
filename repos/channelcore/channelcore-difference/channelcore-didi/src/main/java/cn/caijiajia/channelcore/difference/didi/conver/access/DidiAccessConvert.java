package cn.caijiajia.channelcore.difference.didi.conver.access;

import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.access.DidiAccessRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.access.DidiAccessResponse;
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
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import com.alibaba.fastjson.JSONObject;
import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;

import java.util.Optional;

@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "access")
public class DidiAccessConvert extends DidiGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("滴滴撞库请求参数:{}", requestBody);
        DidiAccessRequest didiAccessRequest = JSONObject.parseObject(requestBody, DidiAccessRequest.class);
        ValidateUtil.validate(didiAccessRequest);
        String idNo =  didiAccessRequest.getIdNo();
        String idNoMd5 =  MD5Util.md5Hex(didiAccessRequest.getIdNo());
        String mobileMd5 = didiAccessRequest.getMobile();
        AccessExtendRequest ar = AccessExtendRequest.accessV1RequestBuilder()
    	        .channel(DidiSystemConstant.RouteName_Code)
    	        .idNo(idNo).idNoMd5(idNoMd5)
    	        .md5(idNoMd5).md5Type(MD5_TYPE_CERTIFICATENO).mobile(null)
    	        .mobileMd5(mobileMd5).name(didiAccessRequest.getName())
    	        .userId(idNoMd5)
            .build();
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ar).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo=new JSONObject();
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MD5TYPE,MD5_TYPE_CERTIFICATENO.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_AccessStep, AccessStepEnum.ACCESS.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MOBILEMD5, didiAccessRequest.getMobile());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDCARD, idNo);
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDNOMD5, idNoMd5);
        ar.setExtInfo(extInfo.toJSONString());
        ar.setExtJsonObject(extInfo);
        return ar;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody=(DefaultResponseBody) obj;
        // creditResult 是否允许授信申请，true表示允许，false 表示不允许
        boolean creditResult=false;
        String desc=null;
        if(defaultResponseBody !=null ){
            creditResult=RespChannelCoreCode.SUCCESS.getCode().equals(defaultResponseBody.getReasonCode());
            desc=defaultResponseBody.getReasonMsg();
        }
        return DidiAccessResponse.builder()
                .enableApply(creditResult)
                .desc(desc)
                .build();
    }
}
