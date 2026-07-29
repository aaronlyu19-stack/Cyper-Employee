package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/9 16:14
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankInfoQueryReq {

    @NotBlank(message = "bankQueryType 不能为空")
    @ApiModelProperty("查询类型,参考:cn.caijiajia.paymentengine.common.enums.BankTypeEnum")
    public String bankType;

    @ApiModelProperty("资金方,参考:cn.caijiajia.loanutil.enums.BankEnum")
    public String assetBank;

    @ApiModelProperty("资金包")
    public String assetId;
}
