package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WaitingTimeInfo {
    @ApiModelProperty("借款结果页等待时间")
    private Integer resultWaitingTime;

    @ApiModelProperty("借款结果页开始请求时间")
    private Integer resultReqStartTime;

    @ApiModelProperty("借款结果页请求间隔时间")
    private Integer resultReqIntervalTime;

}
