package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Name: cn.caijiajia.lendengine.common.bo<br>
 * Date: 2020-07-17<br>
 * Time: 11:03<br>
 *
 * @author zhangzhiwei
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LendFuseConfigBo {
    @ApiModelProperty(value = "主键id")
    private Integer id;

    @ApiModelProperty(value = "资方名称")
    private String assetBankName;

    @ApiModelProperty(value = "assetId")
    private String assetProductId;

    @ApiModelProperty(value = "熔断类型")
    private String fuseType;

    @ApiModelProperty(value = "ho熔断账开关")
    private String fuseStatus;

    @ApiModelProperty(value = "hold类型-自动或者预约")
    private String source;

    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "更新时间")
    private Date updatedAt;

    @ApiModelProperty(value = "冷静期")
    private Integer freezeTime;

    private Date observeStartTime;

    private Date observeEndTime;

    @ApiModelProperty(value = "预约时间")
    private List<Map<String, LendFuseConfigReq.DatePeriod>> reserveTimes;
}
