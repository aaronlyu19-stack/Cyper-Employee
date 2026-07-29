package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.hbloandeal.common.bo.RepayDetailBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Created by Terry on 2019/9/30.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentInfoDto {

    @ApiModelProperty("标题")
    private String repayDetailKey;

    @ApiModelProperty("公告")
    private String repayDetailNotice;

    @ApiModelProperty("权益减免息费金额")
    private Integer totalEquityReliefFee;

    /**
     * 有权益时
     * 进行权益试算，那么该字段返回的是风险定价试算对应的首期应还金额
     * 进行非权益试算，那么该字段返回的是权益利率试算对应的首期应还金额
     */
    @ApiModelProperty("原始首期应还金额")
    private Integer originalFirstStageRepayAmt;


    /**
     * 有权益时
     * 进行权益试算，那么该字段返回的是风险定价试算对应的年化利率
     * 进行非权益试算，那么该字段返回的是权益利率试算对应的年化利率
     * 如果用了券，取反算的，如果没有用券取正算的
     */
    @ApiModelProperty("原始实际综合年化成本")
    private String originalAnnualFeeRate;

    @ApiModelProperty("当前实际综合年化成本")
    private String currentAnnualFeeRate;

    @ApiModelProperty("还款计划列表")
    private List<RepayDetailBo.RepayPlanInfo> plans;

    @ApiModelProperty("其他还款费项信息")
    private RepayDetailBo.OtherRepayInfo otherRepayInfo;

    @ApiModelProperty("还款信息列表")
    private List<RepayDetailBo.RepaymentInfo> repaymentInfoList;

    @ApiModelProperty("是否使用免息券")
    private Boolean useInterestFree = false;

    @ApiModelProperty("首期还款信息")
    private String firstMonthRepayInfo;

    @ApiModelProperty("预借款-最高还款计划列表")
    private List<RepayDetailBo.RepayPlanInfo> highestPlans;

    @ApiModelProperty("预借款-头部最高标题")
    private String highestTitle;

    @ApiModelProperty("预借款-头部最低标题")
    private String lowestTitle;

    @ApiModelProperty("预借款-还款方式连接符")
    private String connectorText;

    @ApiModelProperty("其他费用tab名称")
    private String otherFeeTabName;

    @ApiModelProperty("主tab名称")
    private String mainTabName;
}
