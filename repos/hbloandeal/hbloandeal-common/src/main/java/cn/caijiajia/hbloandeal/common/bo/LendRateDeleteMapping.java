package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 删除利率映射
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateDeleteMapping {

    @ApiModelProperty("日利率百分号")
    private String dayPercentDelete;

    @ApiModelProperty("期利率百分号")
    private String stagePercentDelete;

    @ApiModelProperty("年利率百分号")
    private String yearPercentDelete;

    @ApiModelProperty("日利率千分号")
    private String dayThousandDelete;

    @ApiModelProperty("期利率千分号")
    private String stageThousandDelete;

    @ApiModelProperty("年利率千分号")
    private String yearThousandDelete;

    @ApiModelProperty("日利率小数点")
    private String dayNumberDelete;

    @ApiModelProperty("期利率小数点")
    private String stageNumberDelete;

    @ApiModelProperty("年利率小数点")
    private String yearNumberDelete;

    @ApiModelProperty("日利率千元文案")
    private String dayThousandMessageDelete;

    @ApiModelProperty("日利率万元文案")
    private String dayTenThousandMessageDelete;

    @ApiModelProperty("日利率文案")
    private String dayMessageDelete;

}
