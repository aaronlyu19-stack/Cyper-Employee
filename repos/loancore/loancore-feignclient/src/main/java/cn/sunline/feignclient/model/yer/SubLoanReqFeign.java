package cn.sunline.feignclient.model.yer;

import cn.sunline.common.enums.Indicator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public class SubLoanReqFeign {

    /**
     * 联合贷出资方
     */
    @ApiModelProperty(value = "联合贷子订单号")
    @JsonProperty
    @NotBlank(message = "联合贷子订单号[subBillNo]不能为空")
    private String subBillNo;

    /**
     * 联合贷出资方
     */
    @ApiModelProperty(value = "联合贷出资方")
    @JsonProperty
    @NotBlank(message = "联合贷出资方[subBank]不能为空")
    private String subBank;

    /**
     * 联合贷资金包
     */
    @ApiModelProperty(value = "联合贷资金包")
    @JsonProperty
    @NotBlank(message = "联合贷资金包[subAssetId]不能为空")
    private String subAssetId;

    /**
     * 子借据贷款本金
     */
    @ApiModelProperty(value = "子借据贷款本金")
    @JsonProperty
    @NotNull(message = "子借据贷款本金[loanPrin]不能为空")
    private Integer loanPrin;

    /**
     * 是否牵头行，Y:是：N:否
     */
    @ApiModelProperty(value = "是否牵头行")
    @JsonProperty
    @NotNull(message = "是否牵头行[leadBank]不能为空")
    private Indicator leadBank;

    /**
     * 联合贷子资方资金成本
     */
    @ApiModelProperty(value = "联合贷子资方资金成本")
    @JsonProperty
    @Digits(integer=12, fraction=8)
    private BigDecimal subFundInterestRate;


    /**
     * 联合贷子资方出资比例
     */
    @ApiModelProperty(value = "联合贷子资方出资比例")
    @JsonProperty
    @Digits(integer=12, fraction=8)
    @NotNull(message = "联合贷子资方出资比例[loanRatio]不能为空")
    private BigDecimal loanRatio;

    /**
     * 还款计划列表
     */
    @Valid
    @ApiModelProperty("子还款计划列表")
    @JsonProperty
    @NotNull(message = "子还款计划列表[subTermList]不能为空")
    private List<SubTermReqFeign> subTermList;

    public String getSubBank() {
        return subBank;
    }

    public void setSubBank(String subBank) {
        this.subBank = subBank;
    }

    public String getSubAssetId() {
        return subAssetId;
    }

    public void setSubAssetId(String subAssetId) {
        this.subAssetId = subAssetId;
    }

    public Integer getLoanPrin() {
        return loanPrin;
    }

    public void setLoanPrin(Integer loanPrin) {
        this.loanPrin = loanPrin;
    }

    public Indicator getLeadBank() {
        return leadBank;
    }

    public void setLeadBank(Indicator leadBank) {
        this.leadBank = leadBank;
    }

    public BigDecimal getSubFundInterestRate() {
        return subFundInterestRate;
    }

    public void setSubFundInterestRate(BigDecimal subFundInterestRate) {
        this.subFundInterestRate = subFundInterestRate;
    }

    public BigDecimal getLoanRatio() {
        return loanRatio;
    }

    public void setLoanRatio(BigDecimal loanRatio) {
        this.loanRatio = loanRatio;
    }

    public List<SubTermReqFeign> getSubTermList() {
        return subTermList;
    }

    public void setSubTermList(List<SubTermReqFeign> subTermList) {
        this.subTermList = subTermList;
    }

    public String getSubBillNo() {
        return subBillNo;
    }

    public void setSubBillNo(String subBillNo) {
        this.subBillNo = subBillNo;
    }
}
