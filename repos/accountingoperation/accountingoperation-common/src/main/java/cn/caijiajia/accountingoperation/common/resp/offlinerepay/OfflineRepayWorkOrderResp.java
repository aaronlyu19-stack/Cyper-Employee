package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import cn.caijiajia.accountingoperation.common.dto.OfflineRepayWorkOrderWithBLOBsDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * Date:2019/1/9
 * Time:上午11:53
 *
 * @author:lilongsheng
 */

@ApiModel("查询所有工单响应")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class OfflineRepayWorkOrderResp {
    @ApiModelProperty("获取所有工单详情")
    List<OfflineRepayWorkOrderWithBLOBsDto> repayWorkOrderWithBLOBsDtos;
}
