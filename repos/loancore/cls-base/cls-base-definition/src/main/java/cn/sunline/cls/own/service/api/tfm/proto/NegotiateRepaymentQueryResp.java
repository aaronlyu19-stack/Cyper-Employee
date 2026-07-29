package cn.sunline.cls.own.service.api.tfm.proto;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNegotiateItem;
import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 17:38
 */
@ApiModel("协商还款记录查询响应")
public class NegotiateRepaymentQueryResp extends RespInfo {

    private static final long serialVersionUID = 7748408989774014682L;

    @ApiModelProperty("接口响应码")
    @JsonProperty
    private String code;

    @ApiModelProperty("接口响应说明")
    @JsonProperty
    private String msg;

    @ApiModelProperty("协商还款记录明细")
    @JsonProperty
    private List<NegotiateRecord> negotiateRecordList;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public List<NegotiateRecord> getNegotiateRecordList() {
        return negotiateRecordList;
    }

    public void setNegotiateRecordList(List<NegotiateRecord> negotiateRecordList) {
        this.negotiateRecordList = negotiateRecordList;
    }

    @ApiModel("协商还款记录明细")
    public static class NegotiateRecord {
        @ApiModelProperty("业务流水号")
        @JsonProperty
        private String bizSerial;

        @ApiModelProperty("用户id")
        @JsonProperty
        private String uid;

        @ApiModelProperty("订单号")
        @JsonProperty
        private String orderNo;

        @ApiModelProperty("协商金额")
        @JsonProperty
        private Integer negotiateAmount;

        @ApiModelProperty("协商期数")
        @JsonProperty
        private Integer negotiateStage;

        @ApiModelProperty("协商状态")
        @JsonProperty
        private String negotiateStatus;

        @ApiModelProperty("描述")
        @JsonProperty
        private String desc;

        @ApiModelProperty("首次还款时间")
        @JsonProperty
        private Date firstRepaymentDate;

        @ApiModelProperty("协商还款时间")
        @JsonProperty
        private Date negotiateDate;

        @ApiModelProperty("协商还款失效时间")
        @JsonProperty
        private Date negotiateInvalidDate;

        @ApiModelProperty("协商还款调账明细")
        @JsonProperty
        private List<NegotiateAdjustInfo> negotiateAdjustInfoList;

        @ApiModelProperty(value = "协商还款分期计划")
        @JsonProperty
        private List<LoanTermNegotiateItem> negotiateStagePlanList;


        public String getBizSerial() {
            return bizSerial;
        }

        public void setBizSerial(String bizSerial) {
            this.bizSerial = bizSerial;
        }

        public String getUid() {
            return uid;
        }

        public void setUid(String uid) {
            this.uid = uid;
        }

        public String getOrderNo() {
            return orderNo;
        }

        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }

        public Integer getNegotiateAmount() {
            return negotiateAmount;
        }

        public void setNegotiateAmount(Integer negotiateAmount) {
            this.negotiateAmount = negotiateAmount;
        }

        public Integer getNegotiateStage() {
            return negotiateStage;
        }

        public void setNegotiateStage(Integer negotiateStage) {
            this.negotiateStage = negotiateStage;
        }

        public String getNegotiateStatus() {
            return negotiateStatus;
        }

        public void setNegotiateStatus(String negotiateStatus) {
            this.negotiateStatus = negotiateStatus;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

        public Date getFirstRepaymentDate() {
            return firstRepaymentDate;
        }

        public void setFirstRepaymentDate(Date firstRepaymentDate) {
            this.firstRepaymentDate = firstRepaymentDate;
        }

        public Date getNegotiateDate() {
            return negotiateDate;
        }

        public void setNegotiateDate(Date negotiateDate) {
            this.negotiateDate = negotiateDate;
        }

        public Date getNegotiateInvalidDate() {
            return negotiateInvalidDate;
        }

        public void setNegotiateInvalidDate(Date negotiateInvalidDate) {
            this.negotiateInvalidDate = negotiateInvalidDate;
        }

        public List<NegotiateAdjustInfo> getNegotiateAdjustInfoList() {
            return negotiateAdjustInfoList;
        }

        public void setNegotiateAdjustInfoList(List<NegotiateAdjustInfo> negotiateAdjustInfoList) {
            this.negotiateAdjustInfoList = negotiateAdjustInfoList;
        }

        public List<LoanTermNegotiateItem> getNegotiateStagePlanList() {
            return negotiateStagePlanList;
        }

        public void setNegotiateStagePlanList(List<LoanTermNegotiateItem> negotiateStagePlanList) {
            this.negotiateStagePlanList = negotiateStagePlanList;
        }
    }

    @ApiModel("协商还款调账明细")
    public static class NegotiateAdjustInfo {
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
}
