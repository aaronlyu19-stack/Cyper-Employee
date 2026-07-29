package cn.caijiajia.channelcore.difference.hello.conver.repay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.repay.HelloRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.repay.HelloRepaySubmitResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;

/**
 * @author lizhongbao
 * @description RepaySubmitConvert
 * @date 2020/9/21 11:00
 */
@HttpHandlerConvertor(routeName = HelloSystemConstant.RouteName_Code,routeKey = "repaySubmit")
public class HelloRepaySubmitConvert extends HelloGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        HelloRepaySubmitRequest helloRepaySubmitRequest = JSON.parseObject(obj.toString(), HelloRepaySubmitRequest.class);
        ValidateUtil.validate(helloRepaySubmitRequest);

        RepaySubmitRequest repaySubmitRequest = convertRepaySubmitRequest(helloRepaySubmitRequest);
        return repaySubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof DefaultResponseBody)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        HelloRepaySubmitResponse helloRepaySubmitResponse = convertRepaySubmitResponse((DefaultResponseBody) obj);
        return helloRepaySubmitResponse;
    }

    private RepaySubmitRequest convertRepaySubmitRequest(HelloRepaySubmitRequest request) {
        String periodNos = request.getPeriods();
        if ("3" .equals(request.getRepayType())) {
            periodNos = "all";
        }
        JSONObject extInfo=new JSONObject();
        extInfo.put("repayType",request.getRepayType());
        extInfo.put("repayAmount",request.getRepayAmount());
        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(request.getOpenId())
                .thirdOrderNo(request.getLoanApplyId())
                .repaymentId(request.getRepayApplyId())
                .cardNo(request.getCardNo())
                .periodNos(periodNos)
                .extInfo(JSON.toJSONString(extInfo))
                .build();

        return repaySubmitRequest;
    }

    private HelloRepaySubmitResponse convertRepaySubmitResponse(DefaultResponseBody response) {
        String innerSerial = (String) HttpReqContextLocal.get().getArguments().get("serviceData");

        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            return HelloRepaySubmitResponse.builder()
                    .result(0)
                    .thirdCode(innerSerial)
                    .build();

        } else {
            return HelloRepaySubmitResponse.builder()
                    .result(1)
                    .errMsg(response.getReasonMsg())
                    .build();
        }
    }

}
