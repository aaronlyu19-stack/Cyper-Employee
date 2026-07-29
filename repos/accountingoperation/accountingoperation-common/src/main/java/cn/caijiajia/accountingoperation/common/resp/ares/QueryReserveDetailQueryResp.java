package cn.caijiajia.accountingoperation.common.resp.ares;

import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 预约详情查询
 *
 * @author: wuqingwu
 * @create: 2025/09/19 15:17
 */
@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class QueryReserveDetailQueryResp extends BaseResp{
    @ApiModelProperty("预约号")
    private String reserveNo;
    @ApiModelProperty("预约的分期信息")
    private List<ReservePlanInfoDto> reservePlanInfoList;
}
