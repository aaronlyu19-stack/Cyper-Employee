package cn.caijiajia.accountingoperation.common.resp;


import cn.caijiajia.accountingoperation.common.dto.OfflineRepayPlanInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanInfoQueryByUserResp {

    @ApiModelProperty("用户名")
    private String userName;
    @ApiModelProperty("手机号")
    private String phoneNum;
    @ApiModelProperty("客户号")
    private String customerNo;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("分期信息")
    List<OfflineRepayPlanInfoDto> planInfoDtos;

}
