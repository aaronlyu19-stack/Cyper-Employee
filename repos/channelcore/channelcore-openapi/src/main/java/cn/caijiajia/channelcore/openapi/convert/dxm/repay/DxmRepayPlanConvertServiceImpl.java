package cn.caijiajia.channelcore.openapi.convert.dxm.repay;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmOrderStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmPlanStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
public class DxmRepayPlanConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.REPAY_PLAN;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        List<DxmRepayPlanResponse.RepaymentPlanInfo> repayPlanInfos = Lists.newArrayList();

        Integer repaymentTotalAmount = 0;
        Integer repaidTotalAmount = 0;
        Date loanEndDate = new Date();
        Date overDueDate = null;
        for (OrderPlanResp e : orderInfoResp.getPlans()) {
            repaymentTotalAmount += e.getAmount();
            repaidTotalAmount += e.getAmount() - e.getLeftAmount();
            if (orderInfoResp.getTotalStage() == e.getStageNo()) {
                loanEndDate = e.getRepaymentDate();
            }
            if (!"M0".equals(e.getExceedStatus()) &&
                    Objects.isNull(e.getRepaidAt()) &&
                    (Objects.isNull(overDueDate) || e.getRepaymentDate().before(overDueDate))) {
                overDueDate = e.getRepaymentDate();
            }
            DxmRepayPlanResponse.RepaymentPlanInfo repayPlanInfo = DxmRepayPlanResponse.RepaymentPlanInfo.builder()
                    .period(e.getStageNo())
                    .status(convertPlanStatus(e))
                    .dueDate(DateUtil.convert2Str(e.getRepaymentDate(), DateUtil.STANDARD_DATE_FORMAT))
                    .clearDate(Objects.nonNull(e.getRepaidAt()) ? DateUtil.convert2Str(e.getRepaidAt(), DateUtil.STANDARD_DATE_FORMAT) : null)
                    .totalAmount(e.getAmount().longValue())
                    .principalAmount(e.getPrincipal().longValue())
                    .interestAmount(e.getFee().longValue())
                    .penaltyAmount(e.getInterest().longValue())
                    .overdueAmount(e.getLateFee().longValue())
                    .violateAmount(e.getPrepaymentFee().longValue())
                    .serviceAmount(e.getWarrantyFee().longValue())
                    .repaidTotalAmount((long) (e.getAmount() - e.getLeftAmount()))
                    .repaidPrincipalAmount((long) (e.getPrincipal() - e.getLeftPrincipal()))
                    .repaidInterestAmount((long) (e.getFee() - e.getLeftFee()))
                    .repaidPenaltyAmount((long) (e.getInterest() - e.getLeftInterest()))
                    .repaidOverdueAmount((long) (e.getLateFee() - e.getLeftLateFee()))
                    .repaidViolateAmount((long) (e.getPrepaymentFee() - e.getLeftPrepaymentFee()))
                    .repaidServiceAmount((long) (e.getWarrantyFee() - e.getLeftWarrantyFee()))
                    .build();
            repayPlanInfos.add(repayPlanInfo);
        }

        DxmRepayPlanResponse dxmRepayPlanResponse = DxmRepayPlanResponse.builder()
                .repaymentTotalAmount(Long.valueOf(repaymentTotalAmount))
                .loanStatus(convertOrderStatus(orderInfoResp, repaidTotalAmount))
                .clearDate(Objects.nonNull(orderInfoResp.getSettleDate()) ? DateUtil.convert2Str(orderInfoResp.getSettleDate(), DateUtil.STANDARD_DATE_FORMAT) : null)
                .loanStartDate(DateUtil.convert2Str(orderInfoResp.getFirstInterestDate(), DateUtil.STANDARD_DATE_FORMAT))
                .loanEndDate(DateUtil.convert2Str(loanEndDate, DateUtil.STANDARD_DATE_FORMAT))
                .overDueDays(orderInfoResp.getExceedDay())
                .overDueDate(Objects.nonNull(overDueDate) ? DateUtil.convert2Str(overDueDate, DateUtil.STANDARD_DATE_FORMAT) : null)
                .repaymentPlanList(repayPlanInfos)
                .build();
        return super.success(dxmRepayPlanResponse);
    }

    private Integer convertOrderStatus(OrderInfoResp orderInfoResp, Integer repaidTotalAmount) {
        StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(orderInfoResp.getLendStatus());
        switch (stageOrderStatus) {
            case PAY_OFF:
                return DxmOrderStatus.PAY_OFF.getCode();
            default:
                if (repaidTotalAmount > 0) {
                    return DxmOrderStatus.PART_REPAY.getCode();
                } else {
                    return DxmOrderStatus.NORMAL.getCode();
                }
        }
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
        String errorCode = "";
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
