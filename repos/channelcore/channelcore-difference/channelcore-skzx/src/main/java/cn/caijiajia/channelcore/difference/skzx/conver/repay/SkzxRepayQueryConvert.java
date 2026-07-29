package cn.caijiajia.channelcore.difference.skzx.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ReasonCodeEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.RepayStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ResultStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayQueryRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayQueryResponse;
import cn.caijiajia.channelcore.difference.skzx.service.repay.SkzxRepayPlanService;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * 360数科智信还款结果查询转换器
 *
 * @author wuxiaoxing
 * @date 2022/11/7 15:34
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "repayQuery")
public class SkzxRepayQueryConvert extends SkzxGroovyHttpConvertor {

    @Autowired
    private SkzxRepayPlanService skzxRepayPlanService;

    @Resource
    private IRepayPlanService repayPlanService;

    @Override
    public Request convertorToRequest(Object obj) {
        SkzxRepayQueryRequest skzxRepayQueryRequest = JSON.parseObject(obj.toString(), SkzxRepayQueryRequest.class);
        HttpReqContextLocal.get().getArguments().put("skzxRepayQueryRequest", skzxRepayQueryRequest);
        return RepayQueryRequest.builder()
                .userId(skzxRepayQueryRequest.getUserId())
                .repaymentId(skzxRepayQueryRequest.getRepayApplyNo())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) obj;
        RepayOrder repayOrder = (RepayOrder) HttpReqContextLocal.getArgs().get("serviceDataRepayOrder");
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.getArgs().get("serviceDataOrderPlan");
        RepayOrderStatusEnum repayOrderStatus = RepayOrderStatusEnum.valueOf(repayOrder.getStatus());
        switch (repayOrderStatus) {
            case REPAY_SUCCESS:
                return buildSuccessResponse(repayQueryResponse, orderInfoResp,repayOrder.getOrderNo());
            case SUBMIT_FAIL:
            case REPAY_FAIL:
                // 成功扣款金额
                Integer successAmount = Optional.ofNullable(repayQueryResponse.getRepayApplyResultResp()).map(RepayApplyResultResp::getSuccessAmount).orElse(null);
                if (successAmount != null && successAmount > 0) {
                    return buildSuccessResponse(repayQueryResponse, orderInfoResp,repayOrder.getOrderNo());
                } else {
                    return buildFailResponse(repayQueryResponse);
                }
            default:
                return buildProcessingResponse(repayQueryResponse);
        }
    }

    private Response buildProcessingResponse(RepayQueryResponse repayQueryResponse) {
        return SkzxRepayQueryResponse.builder()
                .userId(repayQueryResponse.getUserId())
                .repayApplyNo(repayQueryResponse.getRepaymentId())
                .partnerRepayNo(repayQueryResponse.getRepaymentId())
                .result(ResultStatusEnum.SUCCESS.getCode())
                .repayStatus(RepayStatusEnum.PROCESSING.getCode())
//                .reasonCode()
                .reasonMsg(repayQueryResponse.getReasonMsg())
                .build();
    }

    private Response buildFailResponse(RepayQueryResponse repayQueryResponse) {
        return SkzxRepayQueryResponse.builder()
                .userId(repayQueryResponse.getUserId())
                .repayApplyNo(repayQueryResponse.getRepaymentId())
                .partnerRepayNo(repayQueryResponse.getRepaymentId())
                .result(ResultStatusEnum.SUCCESS.getCode())
                .repayStatus(RepayStatusEnum.FAIL.getCode())
                .reasonCode(ReasonCodeEnum.REJECT.getCode())
                .reasonMsg(repayQueryResponse.getReasonMsg())
                .build();
    }

    private Response buildSuccessResponse(RepayQueryResponse repayQueryResponse, OrderInfoResp orderInfoResp,String orderNo) {

        if(Objects.isNull(orderInfoResp)){
            orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
        }

        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get("serviceDataLendOrder");
        Integer prinAmt = 0;
        Integer intAmt = 0;
        Integer ointAmt = 0;
        Integer lateFeeAmt = 0;
        Integer feeAmt = 0;
        Integer guaranteeAmt = 0;
        Integer otherAmt = 0;

        for (StagePlanVo stagePlanVo : repayQueryResponse.getRepayApplyResultResp().getRepayDetailList()) {
            if (DeductStatus.DEDUCT_SUCCESS.equals(stagePlanVo.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(stagePlanVo.getDeductStatus())) {
                prinAmt += stagePlanVo.getPrinciple();
                intAmt += stagePlanVo.getFee();
                ointAmt += stagePlanVo.getInterest();
                lateFeeAmt += stagePlanVo.getLateFee();
                feeAmt += stagePlanVo.getEarlySettleFee();
                guaranteeAmt += stagePlanVo.getWarrantyFee();
                otherAmt += stagePlanVo.getAmcFee();
            }
        }

        return SkzxRepayQueryResponse.builder()
                .userId(repayQueryResponse.getUserId())
                .repayApplyNo(repayQueryResponse.getRepaymentId())
                .partnerRepayNo(repayQueryResponse.getRepaymentId())
                .result(ResultStatusEnum.SUCCESS.getCode())
                .repayStatus(repayQueryResponse.getRepayApplyResultResp().getRepayAmount() > repayQueryResponse.getRepayApplyResultResp().getSuccessAmount() ?
                        RepayStatusEnum.PART_SUCCESS.getCode() : RepayStatusEnum.SUCCESS.getCode())
                .dealTime(DateUtil.convert2Str(new Date(repayQueryResponse.getResultTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                .totalAmtDue(NumberUtil.fen2Yuan(repayQueryResponse.getRepayApplyResultResp().getRepayAmount()))
                .totalAmt(NumberUtil.fen2Yuan(repayQueryResponse.getRepayApplyResultResp().getSuccessAmount()))
                .prinAmt(NumberUtil.fen2Yuan(prinAmt))
                .intAmt(NumberUtil.fen2Yuan(intAmt))
                .ointAmt(NumberUtil.fen2Yuan(ointAmt))
                .feeAmt(NumberUtil.fen2Yuan(feeAmt))
                .lateFeeAmt(NumberUtil.fen2Yuan(lateFeeAmt))
                .guaranteeAmt(NumberUtil.fen2Yuan(guaranteeAmt))
                .otherAmt(NumberUtil.fen2Yuan(otherAmt))
                .loanInfo(skzxRepayPlanService.buildLoanInfoSync(lendOrder, orderInfoResp))
                .planInfoList(skzxRepayPlanService.buildPlanInfoList(orderInfoResp))
                .build();

    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        SkzxRepayQueryRequest skzxRepayQueryRequest = (SkzxRepayQueryRequest) HttpReqContextLocal.getArgs().get("skzxRepayQueryRequest");
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return SkzxRepayQueryResponse.builder()
                        .userId(skzxRepayQueryRequest.getUserId())
                        .repayApplyNo(skzxRepayQueryRequest.getRepayApplyNo())
                        .partnerRepayNo(skzxRepayQueryRequest.getRepayApplyNo())
                        .result(ResultStatusEnum.LOSS.getCode())
                        .repayStatus(RepayStatusEnum.FAIL.getCode())
                        .reasonCode(ReasonCodeEnum.FAIL.getCode())
                        .reasonMsg(throwable.getMessage())
                        .build();
            } else {
                return SkzxRepayQueryResponse.builder()
                        .userId(skzxRepayQueryRequest.getUserId())
                        .repayApplyNo(skzxRepayQueryRequest.getRepayApplyNo())
                        .partnerRepayNo(skzxRepayQueryRequest.getRepayApplyNo())
                        .result(ResultStatusEnum.SUCCESS.getCode())
                        .repayStatus(RepayStatusEnum.FAIL.getCode())
                        .reasonCode(ReasonCodeEnum.FAIL.getCode())
                        .reasonMsg(throwable.getMessage())
                        .build();
            }
        }

        return SkzxRepayQueryResponse.builder()
                .userId(skzxRepayQueryRequest.getUserId())
                .repayApplyNo(skzxRepayQueryRequest.getRepayApplyNo())
                .partnerRepayNo(skzxRepayQueryRequest.getRepayApplyNo())
                .result(ResultStatusEnum.SUCCESS.getCode())
                .repayStatus(RepayStatusEnum.FAIL.getCode())
                .reasonCode(ReasonCodeEnum.FAIL.getCode())
                .reasonMsg(throwable.getMessage())
                .build();
    }
}
