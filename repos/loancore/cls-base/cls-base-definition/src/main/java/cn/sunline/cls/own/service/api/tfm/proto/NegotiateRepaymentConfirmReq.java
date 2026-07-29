package cn.sunline.cls.own.service.api.tfm.proto;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 10:37
 */
@ApiModel("协商还款确认请求")
public class NegotiateRepaymentConfirmReq extends LockReqInfo {

    private static final long serialVersionUID = 5483937971297098005L;

    @ApiModelProperty("申请流水号")
    @JsonProperty
    @NotNull(message = "申请流水号不能为空")
    private String bizSerial;

    @ApiModelProperty("协商还款时间")
    @JsonProperty
    @NotNull(message = "协商还款时间不能为空")
    private Date negotiateDate;

    @ApiModelProperty("协商还款调账明细")
    @JsonProperty
    private List<NegotiateRepaymentAdjustInfo> negotiateRepaymentAdjustInfoList;

    @ApiModelProperty("协商还款计划")
    @JsonProperty
    @NotEmpty(message = "协商还款计划不能为空")
    private List<NegotiateStagePlan> negotiateStagePlanList;

    @ApiModel("协商还款调账明细")
    public static class NegotiateRepaymentAdjustInfo {

        @ApiModelProperty("分期计划号")
        @JsonProperty
        private String stagePlanNo;

        @ApiModelProperty("期数")
        @JsonProperty
        private Integer stageNo;

        @ApiModelProperty("本金调整")
        @JsonProperty
        private Integer principalAdjust;

        @ApiModelProperty("利息调整")
        @JsonProperty
        private Integer interestAdjust;

        @ApiModelProperty("罚息调整")
        @JsonProperty
        private Integer penAdjust;

        @ApiModelProperty("担保费调整")
        @JsonProperty
        private Integer guaranteeAdjust;

        @ApiModelProperty("担保费1调整")
        @JsonProperty
        private Integer guaranteeInAdjust;

        @ApiModelProperty("担保费2调整")
        @JsonProperty
        private Integer guaranteeOutAdjust;


        public String getStagePlanNo() {
            return stagePlanNo;
        }

        public void setStagePlanNo(String stagePlanNo) {
            this.stagePlanNo = stagePlanNo;
        }

        public Integer getStageNo() {
            return stageNo;
        }

        public void setStageNo(Integer stageNo) {
            this.stageNo = stageNo;
        }

        public Integer getPrincipalAdjust() {
            return principalAdjust;
        }

        public void setPrincipalAdjust(Integer principalAdjust) {
            this.principalAdjust = principalAdjust;
        }

        public Integer getInterestAdjust() {
            return interestAdjust;
        }

        public void setInterestAdjust(Integer interestAdjust) {
            this.interestAdjust = interestAdjust;
        }

        public Integer getPenAdjust() {
            return penAdjust;
        }

        public void setPenAdjust(Integer penAdjust) {
            this.penAdjust = penAdjust;
        }

        public Integer getGuaranteeAdjust() {
            return guaranteeAdjust;
        }

        public void setGuaranteeAdjust(Integer guaranteeAdjust) {
            this.guaranteeAdjust = guaranteeAdjust;
        }

        public Integer getGuaranteeInAdjust() {
            return guaranteeInAdjust;
        }

        public void setGuaranteeInAdjust(Integer guaranteeInAdjust) {
            this.guaranteeInAdjust = guaranteeInAdjust;
        }

        public Integer getGuaranteeOutAdjust() {
            return guaranteeOutAdjust;
        }

        public void setGuaranteeOutAdjust(Integer guaranteeOutAdjust) {
            this.guaranteeOutAdjust = guaranteeOutAdjust;
        }


    }

    @ApiModel("协商还款计划")
    public static class NegotiateStagePlan {

        @ApiModelProperty("期数")
        @JsonProperty
        private Integer stageNo;

        @ApiModelProperty("应还总金额")
        @JsonProperty
        private Integer amount;

        @ApiModelProperty("剩余待还总金额")
        @JsonProperty
        private Integer leftAmount;

        @ApiModelProperty("已还总金额")
        @JsonProperty
        private Integer paidAmount;

        @ApiModelProperty("应还款日")
        @JsonProperty
        private Date repaymentDate;

        public Integer getStageNo() {
            return stageNo;
        }

        public void setStageNo(Integer stageNo) {
            this.stageNo = stageNo;
        }

        public Integer getAmount() {
            return amount;
        }

        public void setAmount(Integer amount) {
            this.amount = amount;
        }

        public Integer getLeftAmount() {
            return leftAmount;
        }

        public void setLeftAmount(Integer leftAmount) {
            this.leftAmount = leftAmount;
        }

        public Integer getPaidAmount() {
            return paidAmount;
        }

        public void setPaidAmount(Integer paidAmount) {
            this.paidAmount = paidAmount;
        }

        public Date getRepaymentDate() {
            return repaymentDate;
        }

        public void setRepaymentDate(Date repaymentDate) {
            this.repaymentDate = repaymentDate;
        }
    }

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

    public Date getNegotiateDate() {
        return negotiateDate;
    }

    public void setNegotiateDate(Date negotiateDate) {
        this.negotiateDate = negotiateDate;
    }

    public List<NegotiateRepaymentAdjustInfo> getNegotiateRepaymentAdjustInfoList() {
        return negotiateRepaymentAdjustInfoList;
    }

    public void setNegotiateRepaymentAdjustInfoList(List<NegotiateRepaymentAdjustInfo> negotiateRepaymentAdjustInfoList) {
        this.negotiateRepaymentAdjustInfoList = negotiateRepaymentAdjustInfoList;
    }

    public List<NegotiateStagePlan> getNegotiateStagePlanList() {
        return negotiateStagePlanList;
    }

    public void setNegotiateStagePlanList(List<NegotiateStagePlan> negotiateStagePlanList) {
        this.negotiateStagePlanList = negotiateStagePlanList;
    }
}