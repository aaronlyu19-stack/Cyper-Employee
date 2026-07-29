package cn.caijiajia.feecalculator.domain.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanTrialLightAssetBo {

    @ApiModelProperty("请求流水号")
    private String reqSerial;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("用户年化定价(资方返回)")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("借款本金;")
    @Min(value = 0, message = "本金不能小于0")
    private Integer principal;

    @ApiModelProperty("借款日期")
    private Date lendDate;

    @ApiModelProperty("放款银行;试算放款银行")
    private String bank;

    @ApiModelProperty("放款银行;资产id")
    private String assetId;

    @ApiModelProperty("总期数")
    private Integer totalStage;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum
     */
    @ApiModelProperty("借款试算场景")
    private String lendTrialScene;

    @ApiModelProperty("利率描述")
    private String feeRateDsp;

    //资金模式
    @ApiModelProperty(value = "资金模式")
    private String loanFundMode;

}
