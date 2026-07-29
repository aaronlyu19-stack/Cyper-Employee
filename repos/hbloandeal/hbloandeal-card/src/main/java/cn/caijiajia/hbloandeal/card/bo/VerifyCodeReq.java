package cn.caijiajia.hbloandeal.card.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 储蓄卡验证动码请求
 *
 * @author sjh
 * @date 2022/1/12 2:56 PM
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyCodeReq extends BankInfoReq {
    /**
     * 动码 token<br/>
     * NOT NULL
     */
    @NotBlank(message = "seqNo 不能为空")
    private String seqNo;
    /**
     * 动码<br/>
     * NOT NULL
     */
    @NotBlank(message = "vcode 不能为空")
    private String vcode;


    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;
}

