package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.Indicator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 启停用账户
 *
 * @author: wuqingwu
 * @create: 2025/08/20 14:38
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "申请开户请求")
public class EnabledAccountReq {

    /**
     * 账户编号
     */
    @ApiModelProperty("账户编号")
    @NotBlank(message = "账户编号不能为空")
    private String accountId;

    /**
     * 启停用标识
     */
    @ApiModelProperty("启停用标识，Y-启用，N-停用")
    @NotNull(message = "启停用标识不能为空")
    private Indicator enabledFlag;
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @NotBlank(message = "备注不能为空")
    private String remark;
    /**
     * 操作人
     */
    @ApiModelProperty("操作人")
    @NotBlank(message = "操作人不能为空")
    private String operator;

}
