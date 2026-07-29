package cn.caijiajia.channelcore.difference.liantong.conver.access;

import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.access.LiantongAccessRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.access.LiantongAccessResponse;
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
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.util.Arrays;
import java.util.Optional;

import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "access")
public class LiantongAccessConvert extends LiantongGroovyHttpConvertor {

    private static final String API_APPEN_AUDIT_WYD_STOCK="api_appen_audit_wyd_stock";

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("联通撞库请求参数:{}", requestBody);
        LiantongAccessRequest liantongAccessRequest = JSON.parseObject(requestBody, LiantongAccessRequest.class);
        ValidateUtil.validate(liantongAccessRequest);
        String idNoMd5 =  MD5Util.md5Hex(liantongAccessRequest.getCertNo());
        String mobileMd5 = MD5Util.md5Hex(liantongAccessRequest.getMobile());
        AccessExtendRequest ar = AccessExtendRequest.accessV1RequestBuilder()
	        .channel(LiantongSystemConstant.RouteName_Code)
	        .idNo(liantongAccessRequest.getCertNo()).idNoMd5(idNoMd5)
	        .md5(idNoMd5).md5Type(MD5_TYPE_CERTIFICATENO).mobile(liantongAccessRequest.getMobile())
	        .mobileMd5(mobileMd5).name(liantongAccessRequest.getName()).userId(idNoMd5)
        .build();
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ar).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo=new JSONObject();
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MD5TYPE,MD5_TYPE_CERTIFICATENO.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_AccessStep, AccessStepEnum.ACCESS.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MOBILEMD5, mobileMd5);
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDNOMD5, idNoMd5);
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MOBILE, liantongAccessRequest.getMobile());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDCARD, liantongAccessRequest.getCertNo());
        extInfo.put(API_APPEN_AUDIT_WYD_STOCK,liantongAccessRequest.getType());
        ar.setExtInfo(extInfo.toJSONString());
        ar.setExtJsonObject(extInfo);
        return ar;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody=(DefaultResponseBody) obj;
        // creditResult  01拒绝   02通过  03 补充资料继续申请
        String creditResult="03";
        if(defaultResponseBody !=null ){
            creditResult=RespChannelCoreCode.SUCCESS.getCode().equals(defaultResponseBody.getReasonCode())?"03":"01";
        }
        LiantongAccessResponse bairongAccessResponse= LiantongAccessResponse.builder()
                .creditResult(creditResult)
                .supplyUserInfo("02")
                .userInfoTag(Arrays.asList("1","2","3"))
                .faceDetect("01")
                .ocr("02")
                .bankcard("01")
                .creditProtocol("02")
                .protocolId(Arrays.asList("ZCFWXY","yhysxy","API_FZXD_GRZX","API-HBDZQMSQWTS","API-HBZXJGRXXSYSQS","shuhe_cnh"))
                .build();
        return LiantongOutDTO.success(JSONObject.toJSONString(bairongAccessResponse));
    }
}
