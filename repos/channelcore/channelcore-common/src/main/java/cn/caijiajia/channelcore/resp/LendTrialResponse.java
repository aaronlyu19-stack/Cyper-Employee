package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.vo.TrialStageOrderVO;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class LendTrialResponse extends BaseResp {

    @ApiModelProperty("请求流水号")
    private String reqSerial;

    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("总订单信息")
    @JsonProperty
    private TrialStageOrderVO trialStageOrderVO;

}
