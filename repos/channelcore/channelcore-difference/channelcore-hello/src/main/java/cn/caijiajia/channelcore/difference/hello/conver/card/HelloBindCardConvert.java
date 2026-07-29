package cn.caijiajia.channelcore.difference.hello.conver.card;

import org.apache.commons.lang3.StringUtils;

import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.card.HelloBindCardRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.card.HelloBindCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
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
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey =  "bindCard")
public class HelloBindCardConvert extends HelloGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        HelloBindCardRequest helloBindCardRequest= JSONObject.parseObject(obj.toString(), HelloBindCardRequest.class);
        ValidateUtil.validate(helloBindCardRequest);

        BindCardRequest bcr=BindCardRequest.builder()
//                .bankAddress()
                .bankCard(helloBindCardRequest.getBankCardNo())
//                .cardLimit()
                .cardType(CardType.DEBIT.name())
                .idNumber(helloBindCardRequest.getIdno())
//                .mobile() //前置绑卡场景下需要
                .requestNo(helloBindCardRequest.getCardApplyId())
                .userId(helloBindCardRequest.getOpenId())
                .userMobile(helloBindCardRequest.getMobileNo())
                .userName(helloBindCardRequest.getCustName())
                .build();

        return bcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        BindCardResponse bindCardResponse =(BindCardResponse)obj;

        HelloBindCardResponse cardResponse=new HelloBindCardResponse();
        cardResponse.setMemFlowNo(bindCardResponse.getSeqNo());

        String errMsg=bindCardResponse.getReasonMsg();
        int result=0;
        if(!RespChannelCoreCode.isSuccess(bindCardResponse.getResult())){
            String reasonCode=bindCardResponse.getReasonCode();
            if(StringUtils.equals(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(),reasonCode)){
                result=3;
            }else if (ChannelBusinessErrorEnum.isServiceError(reasonCode)) {
                result = 2;
            } else {
                result = 1;
            }
        }
        cardResponse.setResult(result);
        cardResponse.setErrMsg(errMsg);

        return cardResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常",throwable);
        String errMsg="服务异常";
        int result=1;
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException)throwable;
            if(StringUtils.equals(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(),se.getErrorCode())){
                result=3;
            }
            errMsg=se.getErrorMessage();
        }else if(throwable instanceof BizException){
            BizException se = (BizException)throwable;
            errMsg=se.getErrorMessage();
        }

        HelloResponseBody responseBody = HelloResponseBody.builder()
                .result(result)
                .errMsg(errMsg)
                .build();

        return responseBody;
    }
}
