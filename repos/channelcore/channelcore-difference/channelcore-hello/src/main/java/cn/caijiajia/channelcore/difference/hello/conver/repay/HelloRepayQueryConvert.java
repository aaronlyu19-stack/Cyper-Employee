package cn.caijiajia.channelcore.difference.hello.conver.repay;

import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.repay.HelloRepayQueryRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.repay.HelloRepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;

import java.util.Date;


/**
 * @author lizhongbao
 * @description RepayQueryConvert
 * @date 2020/9/21 11:00
 */
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey =  "repayQuery")
public class HelloRepayQueryConvert extends HelloGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        HelloRepayQueryRequest helloRepayQueryRequest = JSON.parseObject(obj.toString(), HelloRepayQueryRequest.class);
        ValidateUtil.validate(helloRepayQueryRequest);

        RepayQueryRequest repayQueryRequest = convertRepayQueryRequest(helloRepayQueryRequest);
        return repayQueryRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        HelloRepayQueryResponse helloRepayQueryResponse = convertRepayQueryResponse((RepayQueryResponse) obj);
        return helloRepayQueryResponse;
    }

    private RepayQueryRequest convertRepayQueryRequest(HelloRepayQueryRequest request) {
        RepayQueryRequest repayQueryRequest = RepayQueryRequest.builder()
                .userId(request.getOpenId())
                .repaymentId(request.getRepayApplyId())
                .build();

        return repayQueryRequest;
    }

    private HelloRepayQueryResponse convertRepayQueryResponse(RepayQueryResponse response) {
        String innerSerial = (String) HttpReqContextLocal.get().getArguments().get("serviceData");
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            return HelloRepayQueryResponse.builder()
                    .result(0)
                    .repayTime(DateUtil.convert2Str(new Date(response.getResultTime()), DateUtil.STANDARD_DATE_TIME_FORMAT))
                    .amount(response.getAmount())
                    .principal(response.getPrincipal())
                    .interest(response.getFee())
                    .fee(response.getWarrantyFee())
                    .overdue(response.getLateFee()+response.getInterest())
                    .lateFee(response.getPrepaymentFee())
                    .thirdCode(innerSerial)
                    .build();

        } else if (RespChannelCoreCode.STATUS_F.getCode().equals(response.getResult())) {
            return HelloRepayQueryResponse.builder()
                    .result(1)
                    .errMsg(response.getReasonMsg())
                    .build();
        } else if (RespChannelCoreCode.STATUS_P.getCode().equals(response.getResult())) {
            return HelloRepayQueryResponse.builder()
                    .result(2)
                    .errMsg(response.getReasonMsg())
                    .build();
        } else {
            return HelloRepayQueryResponse.builder()
                    .result(3)
                    .errMsg(response.getReasonMsg())
                    .build();
        }
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        String errMsg = "服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getErrorMessage();
            if (ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return HelloResponseBody.builder()
                        .result(3)
                        .errMsg(errMsg)
                        .build();
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            errMsg = se.getErrorMessage();
        }

        HelloResponseBody responseBody = HelloResponseBody.builder()
                .result(1)
                .errMsg(errMsg)
                .build();

        return responseBody;
    }

}
