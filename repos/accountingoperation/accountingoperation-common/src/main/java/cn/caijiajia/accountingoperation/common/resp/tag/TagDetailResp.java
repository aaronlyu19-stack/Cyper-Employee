package cn.caijiajia.accountingoperation.common.resp.tag;

import cn.caijiajia.accountingoperation.common.bo.tag.TagPropertyBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * date 2019/12/18
 * time 下午6:26
 *
 * @author lilongsheng
 */
@ApiModel("资产标签明细查询响应参数")
@Data
@NoArgsConstructor
@Getter
@Setter
public class TagDetailResp {

    @ApiModelProperty("资产标签明细")
    List<TagPropertyBo> tagPropertyBos;

    @ApiModelProperty("总共条数")
    private Long totalSize;

    @ApiModelProperty("备注")
    private String absr;

    @ApiModelProperty("踢退原因")
    private String rejectReason;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("表组")
    private String tagGroup;

    @ApiModelProperty("标签生效时间 yyyy-MM-dd HH:mm:ss")
    private String effectiveTime;

    @ApiModelProperty("是否同步到docking")
    private int syncDocking;

    private Integer detailToalCount;

    private Long batchTotalAmount;

}
