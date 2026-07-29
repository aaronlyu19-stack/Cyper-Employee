package cn.caijiajia.payment.common.req.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 同步账户最新余额请求
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "同步账户最新余额请求")
public class SyncAccountBalanceInfoReq {

    /**
     * 账户编号
     */
    @ApiModelProperty("账户号")
    @NotBlank(message = "账户号不能为空")
    private String accountNo;

     /**
      * 操作人
      */
    @ApiModelProperty("操作人")
    private String operator;

}
