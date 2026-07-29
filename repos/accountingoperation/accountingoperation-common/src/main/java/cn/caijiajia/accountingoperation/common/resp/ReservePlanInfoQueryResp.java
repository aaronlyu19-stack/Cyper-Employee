package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReservePlanInfoQueryResp {

    @ApiModelProperty("预约号")
    private String reserveNo;
    @ApiModelProperty("预约的分期信息")
    private List<ReservePlanInfoDto> reservePlanInfoList;
}

