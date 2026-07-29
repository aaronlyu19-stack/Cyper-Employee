package cn.caijiajia.channelcore.difference.zhongan.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayQueryRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayQueryResponse;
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
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "repayQuery")
public class ZhonganRepayQueryConvert extends ZhonganGroovyHttpConvertor {

    @Resource
    private IRepayBasicService repayBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganRepayQueryRequest zhonganRepayQueryRequest = JSON.parseObject(obj.toString(), ZhonganRepayQueryRequest.class);
        ValidateUtil.validate(zhonganRepayQueryRequest);
        String channel = HttpReqContextLocal.getChannel();
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(zhonganRepayQueryRequest.getOuterRepayNo(), channel);
        if (repayOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        RepayQueryRequest repayQueryRequest = RepayQueryRequest.builder().userId(repayOrder.getCuid()).repaymentId(repayOrder.getSerial()).build();
        return repayQueryRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) obj;
        ZhonganRepayQueryResponse zhonganRepayQueryResponse = convertRepayQueryResponse(repayQueryResponse);
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(zhonganRepayQueryResponse);
        return zhonganResponseBody;
    }


    private ZhonganRepayQueryResponse convertRepayQueryResponse(RepayQueryResponse repayQueryResponse) {
        ZhonganRepayQueryResponse zhonganRepayQueryResponse = ZhonganRepayQueryResponse.builder().build();
        zhonganRepayQueryResponse.setLoanOuterNo(repayQueryResponse.getThirdOrderNo());
        zhonganRepayQueryResponse.setOuterRepayNo(repayQueryResponse.getRepaymentId());
        //转换状态
        convertRepayStatus(repayQueryResponse, zhonganRepayQueryResponse);
        RepayApplyResultResp repayApplyResultResp = repayQueryResponse.getRepayApplyResultResp();
        if (repayApplyResultResp != null) {
            zhonganRepayQueryResponse.setDeductAmount(this.transNumber(repayApplyResultResp.getSuccessAmount()));
            zhonganRepayQueryResponse.setIsPartDeduct(1);
        }
        if (RespChannelCoreCode.STATUS_S.getCode().equals(repayQueryResponse.getResult())) {
            List<OrderPlanResp> planRespList = (List<OrderPlanResp>) HttpReqContextLocal.get().getArguments().get("serviceDataPlan");
            OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceDataOrderPlan");
            List<ZhonganRepayQueryResponse.RepayResultInfo> repayResultInfo = new ArrayList<>();
            zhonganRepayQueryResponse.setRepayResultInfo(repayResultInfo);
            if (CollectionUtils.isNotEmpty(planRespList)) {
                for (OrderPlanResp planResponse : planRespList) {
                    ZhonganRepayQueryResponse.RepayResultInfo zhonganRepayResultInfo = ZhonganRepayQueryResponse.RepayResultInfo.builder().build();
                    zhonganRepayResultInfo.setRepayPlanId(String.valueOf(planResponse.getStageNo()));
                    zhonganRepayResultInfo.setLoanDate(DateUtil.convert2Str(orderInfoResp.getLendTime(), DateUtil.STANDARD_DATE_TIME_FORMAT));
                    zhonganRepayResultInfo.setRepaymentTime(DateUtil.convert2Str(planResponse.getRepaidAt(), DateUtil.STANDARD_DATE_TIME_FORMAT));
                    zhonganRepayResultInfo.setStatus(convertPlanStatus(planResponse));
                    zhonganRepayResultInfo.setAgreedRepayDate(DateUtil.convert2Str(planResponse.getRepaymentDate(), DateUtil.STANDARD_DATE_FORMAT));
                    zhonganRepayResultInfo.setLatestRepayDate(DateUtil.convert2Str(planResponse.getRepaymentDate(), DateUtil.STANDARD_DATE_FORMAT));
                    zhonganRepayResultInfo.setInstallmentNo(planResponse.getStageNo());
                    zhonganRepayResultInfo.setTotalInstallmentNo(orderInfoResp.getTotalStage());
                    zhonganRepayResultInfo.setPrincipal(this.transNumber(planResponse.getPrincipal()));
                    zhonganRepayResultInfo.setInterest(this.transNumber(planResponse.getFee()));
                    zhonganRepayResultInfo.setCharge(this.transNumber(planResponse.getWarrantyFee()));
                    zhonganRepayResultInfo.setPenalty(this.transNumber(planResponse.getInterest()) + this.transNumber((planResponse.getLateFee())));
                    zhonganRepayResultInfo.setBreachEarlySettle(this.transNumber(planResponse.getPrepaymentFee()));

                    zhonganRepayResultInfo.setRepaidPrincipal(this.transNumber(planResponse.getPrincipal()) - this.transNumber(planResponse.getLeftPrincipal()));
                    zhonganRepayResultInfo.setRepaidInterest(this.transNumber(planResponse.getFee()) - this.transNumber(planResponse.getLeftFee()));
                    zhonganRepayResultInfo.setRepaidCharge(this.transNumber(planResponse.getWarrantyFee()) - this.transNumber(planResponse.getLeftWarrantyFee()));
                    zhonganRepayResultInfo.setRepaidPenalty(this.transNumber(planResponse.getLateFee()) + this.transNumber(planResponse.getInterest()) - this.transNumber(planResponse.getLeftLateFee()) - this.transNumber(planResponse.getLeftInterest()));
                    zhonganRepayResultInfo.setRepaidBreachEarlySettle(this.transNumber(planResponse.getPrepaymentFee()) - this.transNumber(planResponse.getLeftPrepaymentFee()));
                    zhonganRepayResultInfo.setIsOverDue("M0".equals(planResponse.getExceedStatus()) ? "2" : "1");
                    repayResultInfo.add(zhonganRepayResultInfo);
                }
            }

        }
        zhonganRepayQueryResponse.setRepayAmount(this.transNumber(repayApplyResultResp.getFailureAmount())+this.transNumber(repayApplyResultResp.getSuccessAmount()));
        return zhonganRepayQueryResponse;
    }

    private void convertRepayStatus(RepayQueryResponse repayQueryResponse, ZhonganRepayQueryResponse zhonganRepayQueryResponse) {
        if (RespChannelCoreCode.STATUS_P.getCode().equals(repayQueryResponse.getResult())) {
            zhonganRepayQueryResponse.setStatus(1);
            zhonganRepayQueryResponse.setResultMsg("还款处理中");
        } else if (RespChannelCoreCode.STATUS_F.getCode().equals(repayQueryResponse.getResult())) {
            zhonganRepayQueryResponse.setStatus(2);
            zhonganRepayQueryResponse.setResultMsg("还款失败");
            zhonganRepayQueryResponse.setResultCode(repayQueryResponse.getReasonCode());
        } else if (RespChannelCoreCode.STATUS_U.getCode().equals(repayQueryResponse.getResult())) {
            zhonganRepayQueryResponse.setStatus(1);
            zhonganRepayQueryResponse.setResultMsg("还款处理中");
        } else {
            zhonganRepayQueryResponse.setStatus(3);
            zhonganRepayQueryResponse.setResultMsg("还款成功");

        }
    }


    private Integer convertPlanStatus(OrderPlanResp planResponse) {

        if ("LENDING".equals(planResponse.getLendStatus())) {
            if (planResponse.getLeftAmount() > 0 && planResponse.getLeftAmount() < planResponse.getAmount()) {
                return 2;
            } else {
                return 1;
            }
        }

        if ("PAY_OFF".equals(planResponse.getLendStatus())) {
            return 3;
        }

        if ("THIRD_PAYING".equals(planResponse.getLendStatus())) {
            return 4;
        }
        return 0;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException serviceE = (ServiceException) throwable;
            if (serviceE.getErrorCode().equals(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode())) {
                ZhonganResponseBody body = new ZhonganResponseBody();
                body.setRespCode("0604");
                body.setRespMsg(throwable.getMessage());
                return body;
            }
        }
        return super.exceptionConvert(throwable);
    }

    private int transNumber(Integer number){
        return number==null?0:number;
    }
}