package cn.caijiajia.accountingoperation.common.resp.ares;

import cn.caijiajia.accountingoperation.common.dto.AresQueryChargeDetailDto;
import cn.caijiajia.accountingoperation.common.resp.BasePagingResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 挂销账明细查询响应
 *
 * @author: wuqingwu
 * @create: 2025/09/19 15:46
 */
@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class AresQueryChargeDetailsResp extends BasePagingResp {
    @ApiModelProperty(value = "挂销账明细")
    private List<AresQueryChargeDetailDto> chargeDetails;
}
