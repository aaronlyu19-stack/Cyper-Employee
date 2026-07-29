package cn.caijiajia.loancore.common.resp;

import cn.caijiajia.loancore.common.type.Indicator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 还款入账订单
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/15
 */
@Getter
@Setter
@ApiModel("还款入账订单")
@Accessors(chain = true)
public class JointRepayIncomeLoanDetail {

    /**
     * 借据号
     */
    @ApiModelProperty("借据号")
    @JsonProperty
    private String subBillNo;
    /**
     * 联合贷出资方
     */
    @ApiModelProperty("联合贷出资方")
    @JsonProperty
    private String subAssetId;
    /**
     * 是否兜底方
     */
    @ApiModelProperty("是否兜底方")
    @JsonProperty
    private Indicator backup;
    /**
     * 还款总金额
     */
    @ApiModelProperty("还款总金额")
    @JsonProperty
    private Integer repayAmount;
    /**
     * 还款本金
     */
    @ApiModelProperty("还款本金")
    @JsonProperty
    private Integer repayPrincipal;
    /**
     * 还款利息
     */
    @ApiModelProperty("还款利息")
    @JsonProperty
    private Integer repayInterest;
    /**
     * 还款担保费
     */
    @ApiModelProperty("还款担保费")
    @JsonProperty
    private Integer repayGuaranteeFee;
    /**
     * 还款罚息
     */
    @ApiModelProperty("还款罚息")
    @JsonProperty
    private Integer repayPen;
    /**
     * 还款提前结清手续费
     */
    @ApiModelProperty("还款提前结清手续费")
    @JsonProperty
    private Integer repayPreFee;
    /**
     * 入账还款计划列表
     */
    @ApiModelProperty("联合贷子分期入账还款计划列表")
    @JsonProperty
    private List<JointRepayIncomeTermDetail> repayIncomeTermList;

}
