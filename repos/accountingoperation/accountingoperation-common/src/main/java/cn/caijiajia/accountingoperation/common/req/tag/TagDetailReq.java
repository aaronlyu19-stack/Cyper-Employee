package cn.caijiajia.accountingoperation.common.req.tag;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * date 2019/12/18
 * time 下午6:22
 *
 * @author lilongsheng
 */
@ApiModel("资产标签明细查询入参")
@Data
@NoArgsConstructor
@Getter
@Setter
public class TagDetailReq {
    @ApiModelProperty("工单号")
    @NotBlank
    private String workOrderNo;

    @ApiModelProperty("标所属组")
    private String tagGroup;

    @ApiModelProperty("标类型")
    private String tagType;

    @ApiModelProperty("明细状态(初始：INIT,失败：FAILED)")
    private String detailStatus;

    @ApiModelProperty("页大小")
    private Integer pageSize;

    @ApiModelProperty("当前页数")
    private Integer currentPage;
}
