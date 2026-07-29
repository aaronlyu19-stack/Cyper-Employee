package cn.caijiajia.lendengine.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 黄昊
 * @date 2024/6/18 2:58 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductInfo {
    @ApiModelProperty("产品组")
    private String productGroupCd;

    @ApiModelProperty("产品")
    private String productCd;

    @ApiModelProperty("子产品")
    private String productSubCd;
}
