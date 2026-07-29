package cn.caijiajia.channelcore.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 试算订单信息
 */
@Getter
@Setter
public class TrialSubOrderVO {

    @ApiModelProperty("子订单信息")
    @JsonProperty
    private SubStageOrderInfo subStageOrderInfo;

    @ApiModelProperty("分期列表")
    @JsonProperty
    private List<TrialStagePlanVO> trialStagePlanVOList;
}
