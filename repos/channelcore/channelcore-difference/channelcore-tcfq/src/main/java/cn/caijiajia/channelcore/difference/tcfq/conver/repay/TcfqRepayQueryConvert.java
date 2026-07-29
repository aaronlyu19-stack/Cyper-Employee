package cn.caijiajia.channelcore.difference.tcfq.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay.TcfqRepayQueryRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay.TcfqRepayQueryResponse;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;


@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "repayQuery")
public class TcfqRepayQueryConvert extends TcfqGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        TcfqRepayQueryRequest yzfRepayQueryRequest = JSON.parseObject(obj.toString(), TcfqRepayQueryRequest.class);
        ValidateUtil.validate(yzfRepayQueryRequest);

        return convertRepayQueryRequest(yzfRepayQueryRequest);
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return convertRepayQueryResponse((RepayQueryResponse) obj);
    }

    private RepayQueryRequest convertRepayQueryRequest(TcfqRepayQueryRequest request) {
        return RepayQueryRequest.builder()
                .userId(request.getUserId())
                .repaymentId(request.getRepaySerial())
                .build();
    }

    private TcfqRepayQueryResponse convertRepayQueryResponse(RepayQueryResponse response) {
        TcfqRepayQueryResponse tcfqRepayQueryResponse = new TcfqRepayQueryResponse();
        tcfqRepayQueryResponse.setUserId(response.getUserId());
        tcfqRepayQueryResponse.setThirdOrderNo(response.getThirdOrderNo());
        tcfqRepayQueryResponse.setRepaySerial(response.getRepaymentId());
        HttpReqContextLocal.creation();
        if (HttpReqContextLocal.getArgs().containsKey("serviceDataRepayOrder")) {
            RepayOrder repayOrder = (RepayOrder) HttpReqContextLocal.getArgs().get("serviceDataRepayOrder");
            tcfqRepayQueryResponse.setRepayType(this.covertRepayType(repayOrder.getRepayType()));
            tcfqRepayQueryResponse.setRepayFrom(repayOrder.getRepayFrom());
        }
        tcfqRepayQueryResponse.setResult(response.getResult());
        tcfqRepayQueryResponse.setRepayTime(response.getResultTime());
        tcfqRepayQueryResponse.setReasonCode(response.getReasonCode());
        tcfqRepayQueryResponse.setReasonMsg(response.getReasonMsg());

        return tcfqRepayQueryResponse;
    }

    private Integer covertRepayType(String repayType) {
        if (RepayModeEnum.SINGLE.name().equals(repayType)) {
            return 1;
        }
        if (RepayModeEnum.PAYOFF.name().equals(repayType)) {
            return 2;
        }
        if (RepayModeEnum.MULTI.name().equals(repayType)) {
            return 3;
        }
        throw new ParamConvertException("repayType not support");
    }
}
