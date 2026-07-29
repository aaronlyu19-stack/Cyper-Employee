package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.Indicator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 账户打款验证请求
 *
 * @author: wuqingwu
 * @create: 2025/04/29 14:33
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户打款验证请求")
public class AccountVerifyReq {

    /**
     * 账户编号
     */
    @ApiModelProperty("账户编号")
    @NotBlank(message = "账户编号不能为空")
    private String accountId;

    /**
     * 打款金额
     */
    @ApiModelProperty("打款金额")
    @NotNull(message = "打款金额不能为空")
    private Integer amount;


    /**
     * 金额验证标识 Y -开户，N- 修改
     */
    @ApiModelProperty("开户时金额验证标识,默认Y，修改账户是金额验证为N")
    @NotNull(message = "金额验证标识不能为空")
    private Indicator openFlag = Indicator.Y;

}
