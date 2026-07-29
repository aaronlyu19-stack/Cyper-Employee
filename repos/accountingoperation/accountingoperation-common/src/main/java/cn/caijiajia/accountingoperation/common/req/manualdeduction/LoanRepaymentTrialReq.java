package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * <p>Packaged the request parameters for the interface:
 * "cn.caijiajia.loan.controller.RepaymentController#repayInfoTrial"
 * in "loan" system. This app execute the "Manual Deduct"
 * logical by called the "loan" system interface, so need
 * to do the parameters data format transfer.</p>
 *
 * <p>The original request parameters entity class could be
 * found in the: "cn.caijiajia.loan.common.req.repay.RepayTrialReq"
 * class in "loan" system.</p>
 *
 * @author Gintoki-97
 * @version 2019-02-22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = Constants.Service.REPAYMENT_TRIAL_REQUEST_LOAN)
public class LoanRepaymentTrialReq {

    /*
     * API document message
     */
    private static final String API_MSG_UID = "用户 ID";
    private static final String API_MSG_STAGE_PLAN_NO_LIST = "分期计划列表";
    private static final String API_MSG_INTEREST = "提前结清剩余利息";
    private static final String API_MSG_EARLY_SETTLE_FEE = "提前结清手续费";
    private static final String API_MSG_EARLY_SETTLE_FLAG = "是否提前结清，true-是";

    @ApiModelProperty(API_MSG_UID)
    private String uid;

    @ApiModelProperty(API_MSG_STAGE_PLAN_NO_LIST)
    private List<String> stagePlanNoList;

    @ApiModelProperty(API_MSG_INTEREST)
    private Integer leftEarlySettleFee;

    @ApiModelProperty(API_MSG_EARLY_SETTLE_FEE)
    private Integer earlySettleFee;

    @ApiModelProperty(API_MSG_EARLY_SETTLE_FLAG)
    private Boolean earlySettle;

}