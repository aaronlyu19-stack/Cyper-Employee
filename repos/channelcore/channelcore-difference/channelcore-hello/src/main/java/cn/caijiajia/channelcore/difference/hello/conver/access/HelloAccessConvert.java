package cn.caijiajia.channelcore.difference.hello.conver.access;

import org.apache.commons.lang3.StringUtils;

import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.access.HelloAccessRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;


/**
 * @author xun.wang
 * @description CreditApplyConvert
 * @date 2020/7/22 1:58 下午
 */
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey = "access")
public class HelloAccessConvert extends HelloGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody=obj.toString();
        logger.info("哈啰撞库请求参数:{}",requestBody);
        HelloAccessRequest helloAccessRequest= JSONObject.parseObject(requestBody, HelloAccessRequest.class);

        ValidateUtil.validate(helloAccessRequest);

        String mobileMd5=helloAccessRequest.getMobileNo();
        String productId=helloAccessRequest.getProductId();
        String userId=helloAccessRequest.getOpenId();

        AccessRequest ar=new AccessRequest();
        ar.setUserId(userId);
        ar.setMd5(mobileMd5);
        ar.setProductId(productId);
        JSONObject extInfo=new JSONObject();
        extInfo.put("idno",helloAccessRequest.getIdNo());
        extInfo.put("custName",helloAccessRequest.getCustName());
        ar.setExtInfo(extInfo.toJSONString());
        return ar;
    }
    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody responseBody=(DefaultResponseBody)obj;
        return HelloResponseBody.convert(responseBody);
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException)throwable;
            if(StringUtils.equals(se.getErrorCode(),ChannelBusinessErrorEnum.USER_EXIST.getCode())){
                HelloResponseBody responseBody = HelloResponseBody.builder()
                        .result(0)
                        .build();
                return responseBody;
            }
        }
        return super.exceptionConvert(throwable);
    }
}
