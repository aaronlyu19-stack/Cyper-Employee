package cn.caijiajia.paymentengine.common.vo;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/15 13:54
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultCardVo {

    @ApiModelProperty("渠道")
    private Function cardChannel;

    @ApiModelProperty("业务类型")
    private BusinessTypeEnum busiType;

    @ApiModelProperty("资方")
    private BankEnum assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("发卡行")
    private String cardBankName;

    @ApiModelProperty("卡号")
    private String cardNo;

    @ApiModelProperty("银行卡ID")
    private String cardId;
}
