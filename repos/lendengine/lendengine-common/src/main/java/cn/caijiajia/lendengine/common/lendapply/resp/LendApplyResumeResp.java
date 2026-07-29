package cn.caijiajia.lendengine.common.lendapply.resp;

import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author limingliang
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款申请继续处理响应")
public class LendApplyResumeResp extends LendengineBaseResp {

    @ApiModelProperty(value = "借款订单号")
    private String stageOrderNo;

    @ApiModelProperty(value = "借款申请状态")
    private String applyStatus;

    @ApiModelProperty(value = "借款申请状态描述")
    private String applyStatusDesc;

    @ApiModelProperty(value = "放款记录状态")
    private String recordStatus;

    @ApiModelProperty(value = "放款记录状态描述")
    private String recordStatusDesc;
}
