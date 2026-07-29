package cn.caijiajia.hbloandeal.bo.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 支持银行信息对象
 *
 * @author sjh
 * @date 2022/2/8 2:04 PM
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardSupportedBankBo {
    @ApiModelProperty("优先级")
    private Integer bankOrder;
    @ApiModelProperty("图标地址")
    private String iconUrl;
    @ApiModelProperty("银行卡类型")
    private String cardType;
    @ApiModelProperty("度小满命名的银行编号")
    private String bankCode;
    @ApiModelProperty("银行客服电话")
    private String phone;
    @ApiModelProperty("银行名称")
    private String bankName;
}
