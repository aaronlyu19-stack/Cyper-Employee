package cn.caijiajia.channelcore.difference.aqy.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.AqyRepayQueryRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.AqyRepayQueryResponse;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.RepayInfo;
import cn.caijiajia.channelcore.difference.aqy.service.repay.AqyRepayPlanService;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Objects;


@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "repayQuery")
public class AqyRepayQueryConvert extends AqyGroovyHttpConvertor {

    @Autowired
    private AqyRepayPlanService aqyRepayPlanService;
    @Resource
    private IRepayPlanService repayPlanService;

    @Override
    public Request convertorToRequest(Object obj) {
        AqyRepayQueryRequest repayQueryRequest = JSON.parseObject(obj.toString(), AqyRepayQueryRequest.class);
        ValidateUtil.validate(repayQueryRequest);

        return convertRepayQueryRequest(repayQueryRequest);
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return convertRepayQueryResponse((RepayQueryResponse) obj);
    }

    private RepayQueryRequest convertRepayQueryRequest(AqyRepayQueryRequest request) {
        return RepayQueryRequest.builder()
                .userId(request.getUserId())
                .repaymentId(request.getRepaySerial())
                .build();
    }

    private AqyRepayQueryResponse convertRepayQueryResponse(RepayQueryResponse response) {
        AqyRepayQueryResponse repayQueryResponse = new AqyRepayQueryResponse();
        repayQueryResponse.setUserId(response.getUserId());
        repayQueryResponse.setThirdOrderNo(response.getThirdOrderNo());
        repayQueryResponse.setRepaySerial(response.getRepaymentId());
        HttpReqContextLocal.creation();
        RepayOrder repayOrder = (RepayOrder) HttpReqContextLocal.getArgs().get("serviceDataRepayOrder");
        repayQueryResponse.setRepayFrom(repayOrder.getRepayFrom());

        OrderInfoResp orderInfoResp = null;
        if (HttpReqContextLocal.getArgs().containsKey("serviceDataOrderPlan")) {
            orderInfoResp = (OrderInfoResp) HttpReqContextLocal.getArgs().get("serviceDataOrderPlan");
        } else {
            LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get("serviceDataLendOrder");
            orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
        }
        repayQueryResponse.setRepayType(aqyRepayPlanService.convertRepayType(repayOrder, orderInfoResp));

        repayQueryResponse.setResult(response.getResult());
        repayQueryResponse.setRepayTime(response.getResultTime());
        repayQueryResponse.setReasonCode(response.getReasonCode());
        repayQueryResponse.setReasonMsg(response.getReasonMsg());
        if ((RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult()) || RespChannelCoreCode.STATUS_F.getCode().equals(response.getResult())) &&
                Objects.nonNull(response.getRepayApplyResultResp())) {
            RepayApplyResultResp repayApplyResultResp = response.getRepayApplyResultResp();
            RepayInfo repayInfo = aqyRepayPlanService.buildRepayInfo(repayApplyResultResp, orderInfoResp);
            repayQueryResponse.setRepayInfo(repayInfo);
            if (RepayStatus.isPartSuccess(repayApplyResultResp.getStatus())) {
                repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
            }
        }
        return repayQueryResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            return AqyRepayQueryResponse.builder()
                    .result(RespChannelCoreCode.STATUS_F.getCode())
                    .reasonCode(se.getErrorCode())
                    .reasonMsg(se.getErrorMessage())
                    .build();

        }
        return AqyRepayQueryResponse.builder()
                .result(RespChannelCoreCode.STATUS_F.getCode())
                .reasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode())
                .reasonMsg(throwable.getMessage())
                .build();
    }
}
