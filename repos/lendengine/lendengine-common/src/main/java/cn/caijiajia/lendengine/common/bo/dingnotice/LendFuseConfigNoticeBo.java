package cn.caijiajia.lendengine.common.bo.dingnotice;

import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.lendengine.common.bo.dingnotice
 * @BelongsProject: lendengine
 * @Description：资金熔断管理 钉钉通知
 * @date 2023-11-09 15:36
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendFuseConfigNoticeBo {

    @ApiModelProperty(value = "预约时间段")
    private List<LendFuseConfigReq.DatePeriod> reserveTimes;

    @ApiModelProperty(value = "冷静期")
    private Integer freezeTime;

    private String assetId;

    private String fuseStatus;

    private String holdStatus;

    private String releaseLimitTotal;

    private Integer releaseOrderTotal;
}
