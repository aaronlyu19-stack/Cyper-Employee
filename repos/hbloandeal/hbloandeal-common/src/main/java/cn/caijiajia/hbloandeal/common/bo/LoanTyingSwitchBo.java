package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/11/4 11:39 AM
 * @description: todo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoanTyingSwitchBo {

    @ApiModelProperty("借款第四步是否搭售")
    private Boolean sureLendTying;
}
