package cn.caijiajia.accountingoperation.common.req.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author maxinyu
 * @description:
 * @date 2023-09-13 15:45
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("分期标签")
public class LoanTagBatchDetailReq {
    @NotBlank(message = "stageOrderNo不能够为空")
    private String stageOrderNo;
    @NotBlank(message = "stagePlanNo不能够为空")
    private String stagePlanNo;
    @NotNull(message = "stagePlan不能够为空")
    private Integer stagePlan;
    @NotNull(message = "tagType不能够为空")
    private TagTypeEnum tagType;
    @NotNull(message = "tagTime不能够为空")
    private Date tagTime;
    @ApiModelProperty("扩展字段，JSON字符串")
    private String tagContent;
}
