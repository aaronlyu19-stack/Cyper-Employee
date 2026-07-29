package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * h5借款职业信息bo
 *
 * @author hh～～
 * @date 2022/3/28 2:42 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendUserUseProfessionBo {

    @ApiModelProperty("借款职业/用途信息key")
    private Map<String, String> key;

    @ApiModelProperty("描述信息")
    private String label;

    @ApiModelProperty("是否默认选中")
    private boolean selected = false;

    @ApiModelProperty("code")
    private String code;

}
