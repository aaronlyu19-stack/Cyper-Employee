package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.loanutil.enums.BankEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 查询卡签约渠道请求
 * @description: 查询卡签约渠道请求
 * @author: wuqingwu
 * @create: 2024/10/11 16:38
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractChannelReq {

    @ApiModelProperty("用户标识")
    @NotBlank(message = "用户标识不能为空")
    private String uid;

    @ApiModelProperty("银行卡号")
    @NotBlank(message = "银行卡号不能为空")
    private String cardNo;

    @ApiModelProperty("资金方")
    private BankEnum assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

}
