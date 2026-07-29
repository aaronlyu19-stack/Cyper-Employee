package cn.caijiajia.accountingoperation.common.resp.ares;

import cn.caijiajia.accountingoperation.common.dto.OfflineRepayPlanInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 查询订单明细响应
 *
 * @author: wuqingwu
 * @create: 2025/09/19 14:10
 */
@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class QueryOrderInfoResp extends BaseResp{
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
