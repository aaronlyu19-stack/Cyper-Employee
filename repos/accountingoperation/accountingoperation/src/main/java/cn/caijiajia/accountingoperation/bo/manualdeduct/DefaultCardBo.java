package cn.caijiajia.accountingoperation.bo.manualdeduct;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 默认卡BO
 * @author: xiajiyun
 * @createDate: 2022-04-11 5:26 下午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DefaultCardBo {

    @ApiModelProperty("卡号")
    private String cardNo;

    @ApiModelProperty("银行卡ID")
    private String cardId;

}
