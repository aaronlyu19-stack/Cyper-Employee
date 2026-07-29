package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "还款计划")
public class AssetBank {

    @ApiModelProperty(value = "资方")
    private String assetBank;

    @ApiModelProperty(value = "资金包")
    private String assetProductId;

    @ApiModelProperty(value = "借款用途")
    private List<LendPurpose> lendPurpose;

    @ApiModelProperty(value = "可用额度")
    private Integer availableLimit;

    @ApiModelProperty(value = "借款金额")
    private Integer lendAmount;

    @ApiModelProperty(value = "问卷")
    private List<LendQuestion> loanQuestions;  //问卷

    @ApiModelProperty(value = "公告")
    private String announcement;    //公告

    @ApiModelProperty(value = "资方大字段")
    private String bankLoanPageText;

    @ApiModelProperty(value = "费用类型")
    private String feeType;
    @ApiModelProperty(value = "费率")
    private BigDecimal feeRate;

    /**
     * 月手续费率(不带固定费率券)
     */
    @ApiModelProperty(value = "月手续费率(不带固定费率券)")
    private BigDecimal originFeeRate;

    /**
     * 资方分期计息方式，枚举类CalculationMethodEnum
     */
    @ApiModelProperty(value = "资方分期计息方式，枚举类CalculationMethodEnum")
    private String calcMethod;

}
