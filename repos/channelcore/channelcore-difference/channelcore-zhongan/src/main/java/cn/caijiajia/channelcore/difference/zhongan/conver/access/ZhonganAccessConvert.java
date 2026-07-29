package cn.caijiajia.channelcore.difference.zhongan.conver.access;

import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.access.ZhonganAccessRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.access.ZhonganAccessResponse;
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
import com.alibaba.fastjson.JSONObject;

import java.util.Optional;

import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "access")
public class ZhonganAccessConvert extends ZhonganGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("众安撞库请求参数:{}", requestBody);
        ZhonganAccessRequest zhonganAccessRequest = JSONObject.parseObject(requestBody, ZhonganAccessRequest.class);
        ValidateUtil.validate(zhonganAccessRequest);
        HttpReqContextLocal.getArgs().put("zhonganAccessRequest",zhonganAccessRequest);
        String idNoMd5 =  zhonganAccessRequest.getCertiNo();
        String mobileMd5 = zhonganAccessRequest.getPhone();
        AccessExtendRequest ar = AccessExtendRequest.accessV1RequestBuilder()
    	        .channel(ZhonganSystemConstant.RouteName_Code)
    	        .idNo(null).idNoMd5(idNoMd5)
    	        .md5(idNoMd5).md5Type(MD5_TYPE_CERTIFICATENO).mobile(null)
    	        .mobileMd5(mobileMd5).name(zhonganAccessRequest.getName())
    	        .userId(zhonganAccessRequest.getThirdUserNo())
            .build();
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ar).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo=new JSONObject();
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MD5TYPE,MD5_TYPE_CERTIFICATENO.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_AccessStep, AccessStepEnum.ACCESS.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MOBILEMD5, mobileMd5);
//        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDCARD, idNo);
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
        ZhonganAccessRequest zhonganAccessRequest = (ZhonganAccessRequest)HttpReqContextLocal.getArgs().get("zhonganAccessRequest");
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(
                ZhonganAccessResponse.builder()
                        .certiNo(zhonganAccessRequest.getCertiNo())
                        .phone(zhonganAccessRequest.getPhone())
                        .isAllowCredit(creditResult)
                        .build()
        );
        return zhonganResponseBody;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        return super.exceptionConvert(throwable);
    }
}
