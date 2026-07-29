package cn.caijiajia.fundcore.bo.credit;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author MJC
 * @create 2021/8/13
 * @desc 轻资产 利率
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LightAssetRateVo {

    @ApiModelProperty("当前利率")
    private String currentRate;

    @ApiModelProperty("上次利率")
    private String previousRate;
    
}
