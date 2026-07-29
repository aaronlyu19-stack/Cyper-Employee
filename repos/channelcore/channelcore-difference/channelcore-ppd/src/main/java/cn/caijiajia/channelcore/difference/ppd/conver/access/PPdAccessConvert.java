package cn.caijiajia.channelcore.difference.ppd.conver.access;

import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.access.PPdAccessRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.access.PPdAccessResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.access.AccessTargetInterface;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.personas.common.enums.HashTypeEnum;
import cn.caijiajia.personas.common.resp.UserHashResp;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;


/**
 * @author xun.wang
 * @description CreditApplyConvert
 * @date 2020/7/22 1:58 下午
 */
@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code,routeKey = "access")
public class PPdAccessConvert extends PPdGroovyHttpConvertor {

    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody=obj.toString();
        logger.info("拍拍贷撞库请求参数:{}",requestBody);
        PPdAccessRequest accessRequest= JSONObject.parseObject(requestBody, PPdAccessRequest.class);
        ValidateUtil.validate(accessRequest);
        String idNoMd5=accessRequest.getMd5();
        String productId=accessRequest.getProductId();
        String mobile="";
        String mobileMd5="";
        String idNo="";
        try {
            UserHashResp userHashResp = null;
            if(configsUtil.ifSwitch("personas_getUserHashByMd5",StringUtils.isEmpty(idNoMd5)?null:idNoMd5.substring(idNoMd5.length()-1))){
                userHashResp = customerCenterGrayService.getUserHashByMd5("PPD",idNoMd5, HashTypeEnum.CERTIFICATE_NO_MD5.getType(),null);
            }
            if(Objects.nonNull(userHashResp)) {
                mobile=userHashResp.getMobile();
                mobileMd5=userHashResp.getMobileHash();
                idNo=userHashResp.getCertificateNo();
            }else {
                UserCertificateHashResp userCertificateResp = customerCenterGrayService.getUserCertificateHashByMd5("PPD",idNoMd5, "certificateNo",null);
                if(userCertificateResp!=null){
                    mobile=userCertificateResp.getMobile();
                    mobileMd5=userCertificateResp.getMobileHash();
                    idNo=userCertificateResp.getCertificateNo();
                }
            }
        } catch (Exception e) {
            logger.warn("PPD access getUserCertificateHashByMd5异常.idnoMd5={}",idNoMd5, e);
        }

        AccessExtendRequest ar = AccessExtendRequest.accessV1RequestBuilder()
                .channel(PPdSystemConstant.RouteName_Code)
                .idNo(idNo)
                .idNoMd5(idNoMd5)
                .md5(idNoMd5)
                .md5Type(MD5_TYPE_CERTIFICATENO)
                .mobile(mobile)
                .mobileMd5(mobileMd5)
                .name(null)
                .userId(idNoMd5)
                .productId(productId)
                .build();
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ar).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo=new JSONObject();
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MD5TYPE,MD5_TYPE_CERTIFICATENO.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_AccessStep, AccessStepEnum.ACCESS.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MOBILEMD5, mobileMd5);
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDNOMD5, idNoMd5);

        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MOBILE, mobile);
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDCARD, idNo);
        ar.setExtInfo(extInfo.toJSONString());
        ar.setExtJsonObject(extInfo);
        return ar;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody responseBody=(DefaultResponseBody)obj;
        PPdAccessResponse accessResponse=new PPdAccessResponse();
        accessResponse.setCode(PPdOutDTO.convertCode(responseBody.getResult()));
        accessResponse.setMsg(responseBody.getReasonMsg());
        if(accessResponse.getCode() == 400){
            accessResponse.setReason("UT001");
        }
        return accessResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException)throwable;
            if(StringUtils.equals(se.getErrorCode(),ChannelBusinessErrorEnum.USER_EXIST.getCode())){
                PPdAccessResponse accessResponse=new PPdAccessResponse();
                accessResponse.setCode(400);
                accessResponse.setMsg(se.getErrorMessage());
                accessResponse.setReason("UT001");
                return accessResponse;
            }
        }
        return super.exceptionConvert(throwable);
    }
}
