package cn.caijiajia.channelcore.openapi.convert.dxm.repay;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmPlanStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRepayTrialResponse;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
public class DxmRepayTrialConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

    @Autowired
    private DxmRepayService dxmRepayService;

    @Override
    public String scene() {
        return RouteKey.REPAY_TRIAL;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepayTrialRequest repayTrialRequest = (RepayTrialRequest) requestBody;
        String periodNos = dxmRepayService.getRepayPeriodNos(req, repayTrialRequest.getThirdOrderNo(), SystemConstant.DXM_ROUTENAME);
        repayTrialRequest.setPeriodNos(periodNos);
        return repayTrialRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepayTrialResponse repayTrialResponse = (RepayTrialResponse) responseBody;
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceDataOrderPlan");

        List<DxmRepayTrialResponse.RepaymentPlanInfo> repaymentPlanList = Lists.newArrayList();

        for (RepayTrialResp.StageRepayTrial stageRepayTrial : repayTrialResponse.getPlanRepayTrialList()) {
            OrderPlanResp orderPlanResp = orderInfoResp.getPlans().stream()
                    .filter(e -> Objects.equals(e.getStageNo(), stageRepayTrial.getStageNo()))
                    .findFirst()
                    .orElse(null);
            assert orderPlanResp != null;
            DxmRepayTrialResponse.RepaymentPlanInfo repaymentPlanInfo = DxmRepayTrialResponse.RepaymentPlanInfo.builder()
                    .period(stageRepayTrial.getStageNo())
                    .status(convertPlanStatus(orderPlanResp))
                    .dueDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(), DateUtil.STANDARD_DATE_FORMAT))
                    .totalAmount(stageRepayTrial.getPlanRepayAmount().longValue())
                    .principalAmount(stageRepayTrial.getPrincipal().longValue())
                    .interestAmount(stageRepayTrial.getFee().longValue())
                    .penaltyAmount(stageRepayTrial.getInterest().longValue())
                    .overdueAmount(stageRepayTrial.getLateFee().longValue())
                    .violateAmount(stageRepayTrial.getEarlySettleFee().longValue())
                    .serviceAmount(stageRepayTrial.getWarrantyFee().longValue())
                    .repaidTotalAmount((long) (orderPlanResp.getAmount() - orderPlanResp.getLeftAmount()))
                    .repaidPrincipalAmount((long) (orderPlanResp.getPrincipal() - orderPlanResp.getLeftPrincipal()))
                    .repaidInterestAmount((long) (orderPlanResp.getFee() - orderPlanResp.getLeftFee()))
                    .repaidPenaltyAmount((long) (orderPlanResp.getInterest() - orderPlanResp.getLeftInterest()))
                    .repaidOverdueAmount((long) (orderPlanResp.getLateFee() - orderPlanResp.getLeftLateFee()))
                    .repaidViolateAmount((long) (orderPlanResp.getPrepaymentFee() - orderPlanResp.getLeftPrepaymentFee()))
                    .repaidServiceAmount((long) (orderPlanResp.getWarrantyFee() - orderPlanResp.getLeftWarrantyFee()))
                    .build();
            repaymentPlanList.add(repaymentPlanInfo);
        }

        DxmRepayTrialResponse dxmRepayTrialResponse = DxmRepayTrialResponse.builder()
                .accountDate(DateUtil.convert2Str(orderInfoResp.getFirstInterestDate(), DateUtil.STANDARD_DATE_FORMAT))
                .confirmDate(DateUtil.convert2Str(orderInfoResp.getFirstInterestDate(), DateUtil.STANDARD_DATE_FORMAT))
                .principalAmount((long) orderInfoResp.getPrincipal())
                .periods(orderInfoResp.getTotalStage())
                .realPrincipalAmount((long) repayTrialResponse.getPrincipal())
                .realInterestAmount((long) repayTrialResponse.getFee())
                .realPenaltyAmount((long) repayTrialResponse.getInterest())
                .realOverdueFeeAmount((long) repayTrialResponse.getLateFee())
                .realViolateFeeAmount((long) repayTrialResponse.getPrepaymentFee())
                .realServiceFeeAmount((long) repayTrialResponse.getWarrantyFee())
                .realFeesAmount((long) (repayTrialResponse.getAmount() - repayTrialResponse.getPrincipal()))
                .realRepaymentAmount((long) repayTrialResponse.getAmount())
                .accruedInterestDays((long) DateUtil.getDiffDays(orderInfoResp.getFirstInterestDate(), new Date()))
                .repaymentPlanList(repaymentPlanList)
                .build();

        return super.success(dxmRepayTrialResponse);
    }

    private Integer convertPlanStatus(OrderPlanResp planResp) {
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(planResp.getLendStatus());
        switch (stagePlanStatus) {
            case PAY_OFF:
                return DxmPlanStatus.PAY_OFF.getCode();
            default:
                if (!"M0".equals(planResp.getExceedStatus())) {
                    return DxmPlanStatus.OVERDUE.getCode();
                } else {
                    return DxmPlanStatus.NORMAL.getCode();
                }
        }
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        String errorCode = null;
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
        }
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        if (ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30001;
        }
        if (ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode().equals(errorCode) ||
                ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30008;
        }
        if (ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30002;
        }
        if (ChannelBusinessErrorEnum.REPEAT_REPAY.getCode().equals(errorCode) ||
                ChannelBusinessErrorEnum.REPAY_STATUS_ERROR.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30004;
        }
        //还款交易中状态转换
        resCode = super.convertPayingStatus(resCode,errorMessage);
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        return super.error(resCode, errorMessage);
    }


    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}
