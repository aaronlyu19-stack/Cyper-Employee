package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("借款流程耗时记录")
public class LendCostTimingRecord {

    @ApiModelProperty("用户唯一编码")
    private String uid;

    @ApiModelProperty("业务主键")
    private String bizId;

    @ApiModelProperty("父业务主键")
    private String parentBizId;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("设备id")
    private String cjjId;

    @ApiModelProperty("设备类型")
    private String osType;

    @ApiModelProperty("内部版本号")
    private String innerVersion;

    @ApiModelProperty("借款离线包版本号")
    private String borrowVersion;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("轻重类型")
    private String accountType;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("借款场景")
    private String lendScene;

    @ApiModelProperty("借款步骤")
    private String lendStep;

    @ApiModelProperty("节点名称")
    private String nodeName;

    @ApiModelProperty("节点层级")
    private String level;

    @ApiModelProperty("耗时")
    private String interval;

    @ApiModelProperty("创建时间")
    private String createdAt;

    @ApiModelProperty("更新时间")
    private String updatedAt;
}
