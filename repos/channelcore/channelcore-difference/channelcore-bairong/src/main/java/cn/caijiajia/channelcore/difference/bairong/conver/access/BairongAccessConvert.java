package cn.caijiajia.channelcore.difference.bairong.conver.access;

import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongInDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.access.BairongAccessRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.access.BairongAccessResponse;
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

import static cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant.API_APPEND_AUDIT_BRYC_PID;
import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;

import java.util.Optional;


@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "access")
public class BairongAccessConvert extends BairongGroovyHttpConvertor {
    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("百融撞库请求参数:{}", requestBody);
        BairongAccessRequest bairongAccessRequest = JSON.parseObject(requestBody, BairongAccessRequest.class);
        ValidateUtil.validate(bairongAccessRequest);
        String idNoMd5 = bairongAccessRequest.getCidMD5();
        String mobileMd5 = bairongAccessRequest.getPhoneMD5();
        AccessExtendRequest ar = AccessExtendRequest.accessV1RequestBuilder()
    	        .channel(BairongSystemConstant.RouteName_Code)
    	        .idNo(null).idNoMd5(bairongAccessRequest.getCidMD5())
    	        .md5(idNoMd5).md5Type(MD5_TYPE_CERTIFICATENO).mobile(null)
    	        .mobileMd5(mobileMd5).name(null).userId(idNoMd5)
            .build();
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ar).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo=new JSONObject();
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MD5TYPE,MD5_TYPE_CERTIFICATENO.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_AccessStep, AccessStepEnum.ACCESS.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MOBILEMD5, bairongAccessRequest.getPhoneMD5());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDNOMD5, bairongAccessRequest.getCidMD5());
        BairongInDTO inDto = (BairongInDTO) HttpReqContextLocal.get().getRequest();
        logger.info("BairongInDTO inDto={}",JSONObject.toJSON(inDto));
        extInfo.put(API_APPEND_AUDIT_BRYC_PID,inDto.getPid());
        ar.setExtInfo(extInfo.toJSONString());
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
        Integer rejectReason=isAllowed==1?0:3;
        BairongAccessResponse bairongAccessResponse= BairongAccessResponse.builder()
                .isCanApply(isAllowed)
                .rejectReason(rejectReason)
                .remark(reason)
                .build();
        return BairongOutDTO.success(JSONObject.toJSONString(bairongAccessResponse));
    }
}
