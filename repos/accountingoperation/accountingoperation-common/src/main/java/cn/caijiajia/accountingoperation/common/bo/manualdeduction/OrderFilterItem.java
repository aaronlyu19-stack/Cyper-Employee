package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 当前类包含的字段，用于过滤已查询出的订单列表，只保留符合
 * 这些字段要求的订单。
 *
 * @author Gintoki-97
 * @version 2019-03-06
 */
@Data
public class OrderFilterItem {

    private static final String API_MSG_EXCEED_STATUS = "逾期状态";
    private static final String API_MSG_TRIAL_DATE = "试算日期";
    private static final String API_MSG_BILL_DATE = "账单日期";
    private static final String API_MSG_CALC_TYPE = "计算类型（REPAY: 应还欠款试算，过滤 trialDate；REST: 剩余欠款试算，不过滤 trialDate；）";
    private static final String API_MSG_BUSINESS_TYPE = "业务类型";

    // Filter the stage order
    @ApiModelProperty(API_MSG_EXCEED_STATUS)
    private String exceedStatus;

    // Filter the stage plan
    @ApiModelProperty(API_MSG_TRIAL_DATE)
    private String trialDate;

    /*
     * ~ Filter the stage plan with trialDate:
     *   If the cal type is REPAY, need to filter the trialDate field
     *   If the cal type is REST, needn't filter the trialDate field
     */
    @ApiModelProperty(API_MSG_CALC_TYPE)
    private String calType;

    @ApiModelProperty(API_MSG_BILL_DATE)
    private String billDate;

    @ApiModelProperty(API_MSG_BUSINESS_TYPE)
    private String businessType;
}
