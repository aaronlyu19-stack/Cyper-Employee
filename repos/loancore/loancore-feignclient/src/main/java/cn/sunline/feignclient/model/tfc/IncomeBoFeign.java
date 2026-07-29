package cn.sunline.feignclient.model.tfc;


import java.util.Date;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 扣款入账明细
 * @Date:Create：in 2020/4/24 16:45
 */
public class IncomeBoFeign {

    /**
     *  入账流水号
     */
    @NotBlank(message = "入账流水号不能为空")
    @JsonProperty
    private String extBizOrderId;

    /**
     * 入账金额
     */
    @NotNull(message="入账金额不能为空")
    @JsonProperty
    private Integer amount;

    /**
     * 还款渠道
     */
    @NotBlank(message = "还款渠道不能为空")
    @JsonProperty
    private String channel;

    /**
     * 入账顺序
     */
    @NotNull(message="入账顺序不能为空")
    @DecimalMin(value="0", inclusive=false, message="入账顺序必须大于0")
    @JsonProperty
    private Integer incomeNo;

    /**
     * 入账明细
     */
    @NotNull(message="入账明细不能为空")
    @JsonProperty
    @Valid
    private List<IncomeOrderTrialFeign> incomeOrderTrialList;

    /**
     * 资方入账时间
     */
    @ApiModelProperty("资方入账时间")
    @JsonProperty
    private Date dockingIncomeDate;

    public String getExtBizOrderId() {
        return extBizOrderId;
    }

    public Integer getIncomeNo() {
        return incomeNo;
    }

    public void setIncomeNo(Integer incomeNo) {
        this.incomeNo = incomeNo;
    }

    public void setExtBizOrderId(String extBizOrderId) {
        this.extBizOrderId = extBizOrderId;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public List<IncomeOrderTrialFeign> getIncomeOrderTrialList() {
        return incomeOrderTrialList;
    }

    public void setIncomeOrderTrialList(List<IncomeOrderTrialFeign> incomeOrderTrialList) {
        this.incomeOrderTrialList = incomeOrderTrialList;
    }

    public Date getDockingIncomeDate() {
        return dockingIncomeDate;
    }

    public void setDockingIncomeDate(Date dockingIncomeDate) {
        this.dockingIncomeDate = dockingIncomeDate;
    }
}
