package cn.caijiajia.channelcore.difference.tckj.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayQueryRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import com.alibaba.fastjson.JSON;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 15:34
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "repayQuery")
public class TckjRepayQueryConvert extends TckjGroovyHttpConvertor {
    @Override
    public Request convertorToRequest(Object obj) {
        TckjRepayQueryRequest tckjRepayQueryRequest = JSON.parseObject(obj.toString(), TckjRepayQueryRequest.class);
        return RepayQueryRequest.builder()
                .userId(tckjRepayQueryRequest.getOpenId())
                .repaymentId(tckjRepayQueryRequest.getRepayNo().toString())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) obj;
        RepayOrder repayOrder = (RepayOrder) HttpReqContextLocal.getArgs().get("serviceDataRepayOrder");
        long finishTime = repayQueryResponse.getResultTime();
        if (RespChannelCoreCode.STATUS_P.getCode().equals(repayQueryResponse.getResult())) {
            finishTime = System.currentTimeMillis();
        }

        return TckjRepayQueryResponse.builder()
                .result(convertResult(repayOrder.getStatus()))
                .repayType(convertRepayType(repayOrder.getRepayType()))
                .finishTime(finishTime)
                .reason(repayQueryResponse.getRemark())
                .build();
    }

    private Integer convertRepayType(String repayType) {
        if (RepayModeEnum.PAYOFF.name().equals(repayType)) {
            return 2;
        } else {
            return 1;
        }
    }

    private Integer convertResult(String result) {
        RepayOrderStatusEnum repayOrderStatus = RepayOrderStatusEnum.valueOf(result);
        switch (repayOrderStatus) {
            case REPAY_SUCCESS:
                return 0;
            case REPAY_FAIL:
            case SUBMIT_FAIL:
                return 1;
            default:
                return 2;
        }
    }
}
