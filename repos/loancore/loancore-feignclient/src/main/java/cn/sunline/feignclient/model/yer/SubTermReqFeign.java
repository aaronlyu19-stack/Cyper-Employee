package cn.sunline.feignclient.model.yer;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class SubTermReqFeign {


    /**
     * 联合贷子分期号
     */
    @ApiModelProperty(value = "联合贷子分期号")
    @JsonProperty
    @NotBlank(message = "联合贷子分期号[subTermId]不能为空")
    private String subTermId;



    /**
     * 期数
     */
    @ApiModelProperty("期数")
    @JsonProperty
    @NotNull(message = "当前期数[termNo]不能为空")
    private Integer termNo;

    /**
     * 应还本金
     */
    @ApiModelProperty("原始应还本金")
    @NotNull(message = "原始应还本金[origSchdPrin]不能为空")
    @JsonProperty
    private Integer origSchdPrin;

    /**
     * 应还利息
     */
    @ApiModelProperty("原始应还利息")
    @NotNull(message = "原始应还利息[origSchdInt]不能为空")
    @JsonProperty
    private Integer origSchdInt;

    /**
     * 应还担保费
     */
    @ApiModelProperty("原始应还担保费")
    @JsonProperty
    private Integer origSchdGuarFee;

    /**
     * 应还罚息
     */
    @ApiModelProperty("原始应还罚息")
    @JsonProperty
    private Integer origSchdPen;


    /**
     * 应还提前结清手续费
     */
    @ApiModelProperty("原始应还提前结清手续费")
    @JsonProperty
    private Integer origSchdPreFee;


    public Integer getTermNo() {
        return termNo;
    }

    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
    }

    public Integer getOrigSchdPrin() {
        return origSchdPrin;
    }

    public void setOrigSchdPrin(Integer origSchdPrin) {
        this.origSchdPrin = origSchdPrin;
    }

    public Integer getOrigSchdInt() {
        return origSchdInt;
    }

    public void setOrigSchdInt(Integer origSchdInt) {
        this.origSchdInt = origSchdInt;
    }

    public Integer getOrigSchdGuarFee() {
        return origSchdGuarFee;
    }

    public void setOrigSchdGuarFee(Integer origSchdGuarFee) {
        this.origSchdGuarFee = origSchdGuarFee;
    }

    public Integer getOrigSchdPen() {
        return origSchdPen;
    }

    public void setOrigSchdPen(Integer origSchdPen) {
        this.origSchdPen = origSchdPen;
    }

    public Integer getOrigSchdPreFee() {
        return origSchdPreFee;
    }

    public void setOrigSchdPreFee(Integer origSchdPreFee) {
        this.origSchdPreFee = origSchdPreFee;
    }

    public String getSubTermId() {
        return subTermId;
    }

    public void setSubTermId(String subTermId) {
        this.subTermId = subTermId;
    }
}
