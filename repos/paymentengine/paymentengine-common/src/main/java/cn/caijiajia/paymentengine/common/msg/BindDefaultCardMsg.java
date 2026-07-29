package cn.caijiajia.paymentengine.common.msg;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * @description: 设置默认卡成功消息
 * @author: wuqingwu
 * @create: 2022/08/18 16:06
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BindDefaultCardMsg {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("银行卡ID,cardId")
    private String cardId;

    @ApiModelProperty("资金方")
    private BankEnum assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("所属渠道")
    private Function cardChannel;

    @ApiModelProperty("业务类型，默认BALANCE_TRANSFER")
    private BusinessTypeEnum busiType;

}
