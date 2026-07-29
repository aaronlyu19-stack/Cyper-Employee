package cn.caijiajia.hbloandeal.lend.v2.continuelend;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author: 黄昊
 * @date: 2025/12/4 11:33 AM
 * @description: 连续借款请求参数
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContinueLendReq {

    @ApiModelProperty("本地连续借款关联的主借款流程的loanLifeToken")
    @NotBlank(message = "parentLoanLifeToken is not blank")
    private String parentLoanLifeToken;

    @ApiModelProperty("关联本次连续借款主流程提交的借款资方")
    @NotBlank(message = "currentSubmitAssetBank is not blank")
    private String currentSubmitAssetBank;

    @ApiModelProperty("用户账户类型")
    @NotBlank(message = "accountType is not blank")
    private String accountType;

}
