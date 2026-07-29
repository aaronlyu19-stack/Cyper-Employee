package cn.caijiajia.feecalculator.common.v2.req.loan;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 轻资产借款试算
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoanTrialLightReq {

    @ApiModelProperty("请求流水号;")
    private String reqSerial;

    @ApiModelProperty("uid")
    @NotEmpty(message = "uid 不能够为空")
    private String uid;

    @ApiModelProperty("借款本金;")
    @NotNull(message = "借款本金principal 不能够为空")
    @Min(value = 0, message = "本金不能小于0")
    private Integer principal;

    @ApiModelProperty("借款日期")
    @NotNull(message = "借款日期lendDate 不允许为空")
    private Date lendDate;

    @ApiModelProperty("放款银行;试算放款银行")
    @NotNull(message = "放款银行bank 不允许为空")
    private String bank;

    @ApiModelProperty("放款银行;资产id")
    @NotNull(message = "放款银行assetId 不允许为空")
    private String assetId;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum
     */
    @ApiModelProperty("借款试算场景")
    private String lendTrialScene;

    @ApiModelProperty("总期数")
    @NotNull(message = "totalStage 不能够为空")
    private Integer totalStage;

}