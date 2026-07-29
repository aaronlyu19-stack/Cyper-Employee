package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/04/06 10:17
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BindDefaultCardReq {
    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("银行卡ID,cardId")
    @NotBlank(message = "cardId不能为空")
    private String cardId;

    @ApiModelProperty("交易类型")
    @NotNull(message = "交易类型不能为空")
    private TransTypeEnum transType;

    @ApiModelProperty("资金方")
    private BankEnum assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("所属渠道")
    private Function cardChannel;

    @ApiModelProperty("业务类型，默认BALANCE_TRANSFER")
    private BusinessTypeEnum busiType;

    @ApiModelProperty("请求来源")
    @NotBlank(message = "请求来源不能为空")
    private String requestSource;

    public void initialize(){
        this.setCardChannel(TradeUtils.nvl(this.getCardChannel(), Function.BALANCE_TRANSFER));
        this.setBusiType(TradeUtils.nvl(this.getBusiType(), BusinessTypeEnum.BALANCE_TRANSFER));
    }
}
