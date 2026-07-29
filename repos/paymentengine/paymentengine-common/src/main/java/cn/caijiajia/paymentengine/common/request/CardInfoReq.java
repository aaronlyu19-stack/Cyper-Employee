package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/06 18:56
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardInfoReq{

    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("所属渠道")
    @NotNull(message = "所属渠道不能为空")
    private Function cardChannel;

    @ApiModelProperty("业务类型")
    @NotNull(message = "业务类型不能为空")
    private BusinessTypeEnum busiType;

    @ApiModelProperty("资方")
    private BankEnum assetBank;

    @ApiModelProperty("资金包")
    private String assetId;
}
