package cn.caijiajia.channelcore.difference.yqg.service.repay;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.constants.repay.RepayOrderStatus;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.repay.YqgRepayResultResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @author wuxiaoxing
 * @date 2023/5/23 13:46
 */
@Service
public class YqgRepayQueryConvertServiceImpl implements IConvertService {

    @Autowired
    public YqgRepayResultService yqgRepayResultService;

    @Autowired
    private IRepayPlanService repayPlanService;

    @Override
    public String scene() {
        return YqgMethods.REPAY_RESULT.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        HttpReqContextLocal.get().getArguments().put("channelRepayQueryRequest",req);
        RepayQueryRequest repayQueryRequest = (RepayQueryRequest) requestBody;
        if(StringUtils.isEmpty(repayQueryRequest.getUserId())){
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) responseBody;
        RepayOrder repayOrder = (RepayOrder) HttpReqContextLocal.getArgs().get("serviceDataRepayOrder");
        RepaySubmitRequest repaySubmitRequest = JSON.parseObject(repayOrder.getExtInfo(), RepaySubmitRequest.class);
        YqgRepayResultResponse yqgRepayResultResponse = YqgRepayResultResponse.builder()
                .orderNo(repayQueryResponse.getThirdOrderNo())
                .repayNo(repayQueryResponse.getRepaymentId())
                .agencyRepayNo(repayQueryResponse.getRepaymentId())
                .bankCard(repaySubmitRequest.getCardNo())
                .build();
        OrderInfoResp orderInfoResp;
       if(HttpReqContextLocal.get().getArguments().containsKey("serviceDataOrderPlan")){
           orderInfoResp = (OrderInfoResp) HttpReqContextLocal.getArgs().get("serviceDataOrderPlan");
       }else{
           orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
       }
        yqgRepayResultService.convertStatusAndType(yqgRepayResultResponse, repayOrder, repayQueryResponse.getRepayApplyResultResp(),orderInfoResp);
        if (RepayOrderStatus.PART_SUCCESS.getCode().equals(yqgRepayResultResponse.getStatus()) ||
                RepayOrderStatus.SUCCESS.getCode().equals(yqgRepayResultResponse.getStatus())) {
            yqgRepayResultService.convertRepayDetail(yqgRepayResultResponse, repayQueryResponse.getRepayApplyResultResp(),
                    orderInfoResp);
        }
        return yqgRepayResultResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        String channelRepayQueryRequest = (String) HttpReqContextLocal.getArgs().get("channelRepayQueryRequest");
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();
            if (ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode().equals(errorCode)) {
                return YqgRepayResultResponse.builder()
                        .repayNo((String) JSONPath.read(channelRepayQueryRequest,"$.data.repay_no"))
                        .orderNo((String) JSONPath.read(channelRepayQueryRequest,"$.data.order_no"))
                        .status(RepayOrderStatus.ABSENT.getCode())
                        .remark(RepayOrderStatus.ABSENT.getDesc())
                        .build();
            }
        }
        return YqgResponse.builder().code(YqgResponseEnum.REPAY_ERROR_CODE.getCode()).message(throwable.getMessage()).build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
