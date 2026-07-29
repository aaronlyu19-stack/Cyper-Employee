package cn.caijiajia.fundcore.bo.workorder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @ClassName SupplementReq
 * @Author huangzhida
 * @Date 2025-11-26 10:46
 * @Version 1.0
 **/
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "工单追加请求")
public class SupplementReq {
    @ApiModelProperty(value = "资方编码")
    private String channel;

    @ApiModelProperty(value = "资方工单号")
    private String channelWorkOrderNo;

    @ApiModelProperty(value = "我方工单号（与channelWorkOrderNo二选一）")
    private String workOrderNo;

    @ApiModelProperty(value = "追加内容")
    private String content;

    @ApiModelProperty(value = "资方原始文件信息")
    private String channelFileInfo;
}
