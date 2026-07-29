package cn.caijiajia.accountingoperation.bo.point;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-12 10:50 上午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryDetailBo {

    @ApiModelProperty("姓名")
    private String name;
    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("调整值")
    private Integer point;

    @ApiModelProperty("调整方向")
    private String adjustDirection;

    @ApiModelProperty("调整结果")
    private String status;

    @ApiModelProperty("失败原因")
    private String errorMsg;

}
