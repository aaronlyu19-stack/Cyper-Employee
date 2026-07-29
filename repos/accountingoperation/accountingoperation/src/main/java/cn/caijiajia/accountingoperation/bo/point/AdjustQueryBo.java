package cn.caijiajia.accountingoperation.bo.point;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-12 11:09 上午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdjustQueryBo {

    @ApiModelProperty("经办开始日期")
    private Date operatorDateStart;

    @ApiModelProperty("经办结束日期")
    private Date operatorDateEnd;

    @ApiModelProperty("经办人员")
    private String operatorName;

    @ApiModelProperty("任务编号")
    private String taskNo;

    @ApiModelProperty("任务状态")
    private List<String> taskStatus;

    @ApiModelProperty("当前页,不传默认为1")
    private Integer pageNum = 1;

    @ApiModelProperty("当前页显示的条数,不传默认为10")
    private Integer pageSize = 10;

}
