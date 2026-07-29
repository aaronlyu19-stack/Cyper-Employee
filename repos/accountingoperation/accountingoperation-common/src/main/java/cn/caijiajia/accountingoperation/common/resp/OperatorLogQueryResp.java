package cn.caijiajia.accountingoperation.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(description = "查询对账操作日志返回参数")
public class OperatorLogQueryResp {

    @ApiModelProperty("序号")
    private Long id;
    @ApiModelProperty("操作人")
    private String operator;
    @ApiModelProperty("部门信息")
    private String department;
    @ApiModelProperty("操作内容")
    private String operationContent;
    @ApiModelProperty("操作时间 格式yyyy-MM-dd HH:mm:ss")
    private String createTime;

}
