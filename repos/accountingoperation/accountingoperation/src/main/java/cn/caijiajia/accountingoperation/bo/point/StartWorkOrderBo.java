package cn.caijiajia.accountingoperation.bo.point;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-11 7:51 下午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StartWorkOrderBo {

    @ApiModelProperty("活动code")
    private String activityCode;

    @ApiModelProperty("调整方向: UP、DOWN")
    private String adjustDirection;

    @ApiModelProperty("上传用户文件的批次号")
    private String workOrderNo;

    @ApiModelProperty("上传证明返回的文件地址")
    private List<String> annexPaths;;

    @ApiModelProperty("调整原因")
    private String adjustReason;
}
