package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 借款利率管理返回
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateManageResp {

    @ApiModelProperty("借款协议-利率信息")
    private RateInfo rateInfo;

    @ApiModelProperty("借款利率新返回")
    private LendRateResp lendRateResp;

}
