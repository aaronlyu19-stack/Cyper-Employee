package cn.caijiajia.channelcore.difference.hello.conver.repay;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.repay.HelloRepayTrialRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.repay.HelloRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;


/**
 * @author lizhongbao
 * @description RepayTrialConvert
 * @date 2020/9/21 11:00
 */
@Slf4j
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey = "repayTrial")
public class HelloRepayTrialConvert extends HelloGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        HelloRepayTrialRequest helloRepayTrialRequest = JSON.parseObject(obj.toString(), HelloRepayTrialRequest.class);
        ValidateUtil.validate(helloRepayTrialRequest);

        RepayTrialRequest repayTrialRequest = convertRepayTrialRequest(helloRepayTrialRequest);
        return repayTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        HelloRepayTrialResponse helloRepayTrialResponse = convertRepayTrialResponse((RepayTrialResponse) obj);
        return helloRepayTrialResponse;
    }

    private RepayTrialRequest convertRepayTrialRequest(HelloRepayTrialRequest request) {
        String periodNos = request.getPeriods();
        if ("3" .equals(request.getRepayType())) {
            periodNos = "all";
        }
        RepayTrialRequest repayTrialRequest = RepayTrialRequest.builder()
                .userId(request.getOpenId())
                .thirdOrderNo(request.getLoanApplyId())
                .periodNos(periodNos)
                .build();

        return repayTrialRequest;
    }

    private HelloRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            return HelloRepayTrialResponse.builder()
                    .result(0)
                    .amount(response.getAmount())
                    .principal(response.getPrincipal())
                    .interest(response.getFee())
                    .fee(response.getWarrantyFee())
                    .overdue(response.getLateFee()+response.getInterest())
                    .lateFee(response.getPrepaymentFee())
                    .build();

        } else {
            return HelloRepayTrialResponse.builder()
                    .result(3)
                    .build();
        }
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        log.warn("异常",throwable);
        String errMsg="服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException)throwable;
            errMsg=se.getErrorMessage();
        }else if(throwable instanceof BizException){
            BizException se = (BizException)throwable;
            errMsg=se.getErrorMessage();
        }else if(throwable instanceof TerminationException) {
        }

        HelloResponseBody responseBody = HelloResponseBody.builder()
                .result(3)
                .errMsg(errMsg)
                .build();

        return responseBody;
    }
}
