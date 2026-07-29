package cn.caijiajia.channelcore.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@Getter
@Setter
public class SubStageOrderInfo  {

    @ApiModelProperty("子订单号")
    private String subOrderNo;

    @ApiModelProperty("子资金包")
    @JsonProperty
    private String subAssetId;

    @ApiModelProperty("放款比例")
    @JsonProperty
    private BigDecimal contributionRatio;

    @ApiModelProperty("兜底资方")
    @JsonProperty
    private Boolean backUp;

    @ApiModelProperty("出资本金")
    @JsonProperty
    private Integer principle;
}
