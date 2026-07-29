package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/12/12 16:01
 */
@Getter
@Setter
public class PlanInfo {

    @ApiModelProperty("期数")
    private Integer stageNo;

    @ApiModelProperty("分期计划号")
    private String stagePlanNo;

    @ApiModelProperty("到期日")
    private Date pmtDueDate;

    @ApiModelProperty("逾期状态")
    private String planOverDueStage;


}
