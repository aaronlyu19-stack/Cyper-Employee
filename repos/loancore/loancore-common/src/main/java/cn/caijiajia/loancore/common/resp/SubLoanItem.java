package cn.caijiajia.loancore.common.resp;

import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * <pre>
 * 借据
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/15
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("借据")
public class SubLoanItem {
    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @JsonProperty
    private String subBillNo;
    /**
     * 联合贷出资方
     */
    @ApiModelProperty(value = "资金包")
    @JsonProperty
    private String subAssetId;
    /**
     * 联合贷比例
     */
    private BigDecimal contributionRatio;
    /**
     * 是否为兜底方
     */
    private String backUp;
    /**
     * 借据类型： - 常规订单 - 联合贷主订单 - 联合贷子订单
     */
    @ApiModelProperty(value = "借据类型")
    @JsonProperty
    private LoanTypeEnum loanType;
    /**
     * 贷款本金
     */
    @ApiModelProperty(value = "贷款本金")
    @JsonProperty
    private Integer loanPrin;
    /**
     * 还款计划列表
     */
    @ApiModelProperty("子还款计划列表")
    @JsonProperty
    private List<SubTermItem> subTermList;
}
