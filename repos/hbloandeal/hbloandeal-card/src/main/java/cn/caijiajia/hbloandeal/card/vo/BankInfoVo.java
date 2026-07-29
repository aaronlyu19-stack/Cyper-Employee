package cn.caijiajia.hbloandeal.card.vo;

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
 * @date 2021/10/29 4:27 下午
 */


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankInfoVo {

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("银行logoUrl")
    private String bankLogoUrl;

    @ApiModelProperty("银行卡类型")
    private String bankType;
}
