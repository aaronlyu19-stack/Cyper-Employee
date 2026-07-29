package cn.caijiajia.hbloandeal.common.req.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5借款试算参数
 *
 * @author hh～～
 * @date 2022/2/23 下午5:47
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendTrialReq extends H5BaseReq {

    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @ApiModelProperty("期数")
    private Integer stage;
}
