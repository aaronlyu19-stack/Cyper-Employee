package cn.caijiajia.fundcore.bo.fundcorebo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "线下还款请求报文")
public class OfflineRepay {

    @ApiModelProperty(value = "资方名称")
    private String bank;

    @ApiModelProperty(value = "用户ID")
    private String uid;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "期次列表")
    private List<Integer> stageList;
}
