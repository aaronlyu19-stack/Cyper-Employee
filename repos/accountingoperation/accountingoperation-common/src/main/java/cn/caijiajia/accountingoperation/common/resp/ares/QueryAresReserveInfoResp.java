package cn.caijiajia.accountingoperation.common.resp.ares;

import cn.caijiajia.accountingoperation.common.dto.OfflineReserveInfoDto;
import cn.caijiajia.accountingoperation.common.req.ares.QueryAresReserveInfoReq;
import cn.caijiajia.accountingoperation.common.resp.BasePagingResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 贷后预约信息查询响应
 *
 * @author: wuqingwu
 * @create: 2025/09/19 15:15
 */
@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class QueryAresReserveInfoResp extends BasePagingResp {

    @ApiModelProperty("预约信息")
    private List<OfflineReserveInfoDto> reserveInfoDtoList;
}
