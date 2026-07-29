package cn.caijiajia.payment.common.req.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 修改账户
 *
 * @author: wuqingwu
 * @create: 2025/08/25 14:00
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "修改账户请求")
public class ModifyAccountReq {

    /**
     * 账户编号
     */
    @ApiModelProperty("账户编号")
    @NotBlank(message = "账户编号不能为空")
    private String accountId;

    @ApiModelProperty("账户名称")
    @NotBlank(message = "账户名称不能为空")
    private String accountName;

    // 对公账户名称
    @ApiModelProperty("对公账户名称")
    @NotBlank(message = "对公账户名称不能为空")
    private String corporateAccountName;

    // 对公账户银行卡号
    @ApiModelProperty("对公账户银行卡号")
    @NotBlank(message = "对公账户银行卡号不能为空")
    private String corporateAccountCardNo;

    // 开户行名称
    @ApiModelProperty("开户行名称")
    @NotBlank(message = "开户行名称不能为空")
    private String bankName;

    // 开户行行号
    @ApiModelProperty("开户行行号")
    @NotBlank(message = "开户行行号不能为空")
    private String bankBranchCode;

    //备注
    @ApiModelProperty("备注")
    @NotBlank(message = "备注不能为空")
    private String remark;

    //操作人
    @ApiModelProperty("操作人")
    @NotBlank(message = "操作人不能为空")
    private String operator;
}
