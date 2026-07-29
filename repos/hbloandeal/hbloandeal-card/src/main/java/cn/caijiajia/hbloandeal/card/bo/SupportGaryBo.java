package cn.caijiajia.hbloandeal.card.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/11/12 4:51 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportGaryBo {

    @ApiModelProperty("银行")
    private String bank;

    @ApiModelProperty("资产包")
    private String assetId;
}
