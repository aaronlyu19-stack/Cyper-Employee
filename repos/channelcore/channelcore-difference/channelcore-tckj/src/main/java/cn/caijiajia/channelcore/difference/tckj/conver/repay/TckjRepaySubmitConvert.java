package cn.caijiajia.channelcore.difference.tckj.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepaySubmitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import com.alibaba.fastjson.JSON;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 15:48
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "repaySubmit")
public class TckjRepaySubmitConvert extends TckjGroovyHttpConvertor {
    @Override
    public Request convertorToRequest(Object obj) {
        TckjRepaySubmitRequest request = JSON
                .parseObject(obj.toString(), TckjRepaySubmitRequest.class);

        return RepaySubmitRequest.builder()
                .userId(request.getOpenId())
                .thirdOrderNo(request.getOrderId().toString())
                .repaymentId(request.getRepayNo().toString())
                .cardNo(request.getBankCard())
                .periodNos(-1 == request.getTerm() || 2 == request.getType() ? "all" : request.getTerm().toString())
                .extInfo(JSON.toJSONString(request))
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        return TckjRepaySubmitResponse.builder()
                .status(2)
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if(ChannelBusinessErrorEnum.BIND_CARD_NO_IMMEDIATELY_SMS.getCode().equals(se.getErrorCode())){
                return TckjRepaySubmitResponse.builder()
                        .status(4)
                        .desc(se.getErrorMessage())
                        .build();
            }else{
                return TckjRepaySubmitResponse.builder()
                        .status(1)
                        .desc(se.getErrorMessage())
                        .build();
            }
        }
        return TckjRepaySubmitResponse.builder()
                .status(1)
                .desc(throwable.getMessage())
                .build();

    }
}
