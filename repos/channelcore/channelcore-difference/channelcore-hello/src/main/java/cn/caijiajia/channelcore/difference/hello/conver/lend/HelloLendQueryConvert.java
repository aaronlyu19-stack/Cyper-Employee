package cn.caijiajia.channelcore.difference.hello.conver.lend;

import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.lend.HelloLendQueryRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.lend.HelloLendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;
import java.util.Date;


/**
 * @author lizhongbao
 * @description LendQueryConvert
 * @date 2020/9/22 10:48
 */
@HttpHandlerConvertor(routeName = HelloSystemConstant.RouteName_Code, routeKey = "lendQuery")
public class HelloLendQueryConvert extends HelloGroovyHttpConvertor {
    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        HelloLendQueryRequest helloLendQueryRequest = JSON.parseObject(obj.toString(), HelloLendQueryRequest.class);
        ValidateUtil.validate(helloLendQueryRequest);

        LendQueryRequest lendTrialRequest = convertLendQueryRequest(helloLendQueryRequest);
        return lendTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof LendQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        HelloLendQueryResponse helloLendQueryResponse = convertLendQueryResponse((LendQueryResponse) obj);
        return helloLendQueryResponse;
    }

    private LendQueryRequest convertLendQueryRequest(HelloLendQueryRequest request) {
        LendQueryRequest lendTrialRequest = LendQueryRequest.builder()
                .userId(request.getOpenId())
                .thirdOrderNo(request.getLoanApplyId())
                .build();

        return lendTrialRequest;
    }

    private HelloLendQueryResponse convertLendQueryResponse(LendQueryResponse response) {
        OrdersInfo ordersInfo = (OrdersInfo) HttpReqContextLocal.get().getArguments().get("serviceData");
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            return HelloLendQueryResponse.builder()
                    .result(0)
                    .errMsg(response.getReasonMsg())
                    .payCard(cardBasicService.getCardByCardId(HelloSystemConstant.RouteName_Code,ordersInfo.getLendCardId()).getCard().getCardNo())
                    .payAmount(ordersInfo.getPrincipal())
                    .payDate(DateUtil.convert2Str(DateUtil.getLongToDate(response.getResultTime()), DateUtil.STANDARD_DATE_TIME_FORMAT))
                    .loanId(ordersInfo.getOrderNo())
                    .build();

        } else if (RespChannelCoreCode.STATUS_F.getCode().equals(response.getResult())) {
            return HelloLendQueryResponse.builder()
                    .result(1)
                    .errMsg(response.getReasonMsg())
                    .build();
        } else if (RespChannelCoreCode.STATUS_P.getCode().equals(response.getResult())) {
            return HelloLendQueryResponse.builder()
                    .result(2)
                    .errMsg(response.getReasonMsg())
                    .build();
        } else {
            return HelloLendQueryResponse.builder()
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
            if (ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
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
