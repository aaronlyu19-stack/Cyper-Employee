package cn.caijiajia.hbloandeal.common.bo;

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
 * @date 2021/10/25 5:38 下午
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportBankBo {

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("银行logoUrl")
    private String logoUrl;

    @ApiModelProperty("银行客服电话")
    private String phone;


}
