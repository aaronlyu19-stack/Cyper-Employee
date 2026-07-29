package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 对客返回利率映射
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateMappingResp {

    @ApiModelProperty("正常利率表单")
    private LendRateMapping lendRateMapping;

    @ApiModelProperty("删除利率表单")
    private LendRateDeleteMapping lendRateDeleteMapping;

}
