package cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2;

import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 还款明细
 *
 * @author wangtaotao
 */
@ApiModel(value = "还款入账明细")
public class IncomeDetail {

    /**
     * 入账顺序
     */
    @ApiModelProperty("入账顺序")
    @NotNull(message = "入账顺序不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "入账顺序必须大于0")
    @JsonProperty
    private Integer incomeNo;
    /**
     * 入账流水号
     */
    @ApiModelProperty("入账流水号")
    @NotBlank(message = "入账流水号不能为空")
    @JsonProperty
    private String extBizOrderId;
    /**
     * 还款渠道
     */
    @ApiModelProperty("还款渠道")
    @NotBlank(message = "还款渠道不能为空")
    @JsonProperty
    private String channel;
    /**
     * 抵扣成分列表
     */
    @ApiModelProperty("抵扣成分列表")
    @NotNull(message = "抵扣成分列表不能为空")
    @JsonProperty
    private List<ComponentsEnum> trialComponents;

    @ApiModelProperty("扣款方式")
    @JsonProperty
    private String deductType;
    /**
     * 抵扣子成分列表
     */
    @ApiModelProperty("抵扣子成分列表")
    @JsonProperty
    private List<SubComponentsEnum> trialSubComponents;
    /**
     * 入账金额
     */
    @ApiModelProperty("入账金额")
    @NotNull(message = "入账金额不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "入账金额必须大于0")
    @JsonProperty
    private Integer repayAmount;
    /**
     * 资方入账时间
     */
    @ApiModelProperty("资方入账时间")
    @JsonProperty
    private Date dockingIncomeDate;

    public Integer getIncomeNo() {
        return incomeNo;
    }

    public void setIncomeNo(Integer incomeNo) {
        this.incomeNo = incomeNo;
    }

    public String getExtBizOrderId() {
        return extBizOrderId;
    }

    public void setExtBizOrderId(String extBizOrderId) {
        this.extBizOrderId = extBizOrderId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public Integer getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(Integer repayAmount) {
        this.repayAmount = repayAmount;
    }

    public List<ComponentsEnum> getTrialComponents() {
        return trialComponents;
    }

    public void setTrialComponents(List<ComponentsEnum> trialComponents) {
        this.trialComponents = trialComponents;
    }

    public Date getDockingIncomeDate() {
        return dockingIncomeDate;
    }

    public void setDockingIncomeDate(Date dockingIncomeDate) {
        this.dockingIncomeDate = dockingIncomeDate;
    }

    public List<SubComponentsEnum> getTrialSubComponents() {
        return trialSubComponents;
    }

    public void setTrialSubComponents(List<SubComponentsEnum> trialSubComponents) {
        this.trialSubComponents = trialSubComponents;
    }

    public String getDeductType() {
        return deductType;
    }

    public void setDeductType(String deductType) {
        this.deductType = deductType;
    }
}