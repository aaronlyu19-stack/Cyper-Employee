package cn.caijiajia.fundcore.bo.credit;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author MJC
 * @create 2021/8/13
 * @desc 轻资产 额度
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LightAssetLimitVo {

    @ApiModelProperty("当前额度")
    private String currentLimit;

    @ApiModelProperty("上次额度")
    private String previousLimit;
    
}
