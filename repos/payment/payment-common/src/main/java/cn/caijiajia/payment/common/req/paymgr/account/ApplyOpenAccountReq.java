package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.AccountCategory;
import cn.caijiajia.payment.common.enums.AccountRole;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 申请开户请求对象
 *
 * @author: wuqingwu
 * @create: 2025/04/29 14:00
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "申请开户请求")
public class ApplyOpenAccountReq {

    /**
     * 开户主体
     */
    @ApiModelProperty("开户主体")
    @NotBlank(message = "开户主体不能为空")
    private String accountSubject;

    /**
     * 账户名称
     */
    @ApiModelProperty("账户名称")
    @NotBlank(message = "账户名称不能为空")
    private String accountName;

    /**
     * 账户角色
     */
    @ApiModelProperty("账户角色")
    @NotNull(message = "账户不能为空")
    private AccountRole accountRole;

    /**
     * 账户渠道
     */
    @ApiModelProperty("账户渠道")
    @NotNull(message = "账户渠道不能为空")
    private PayChannelEnum accountChannel;

    /**
     * 开户备注
     */
    @ApiModelProperty("开户备注")
    @NotBlank(message = "开户备注不能为空")
    private String remark;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    @NotBlank(message = "创建人不能为空")
    private String createdBy;

    /**
     * 主账户编号,二次开户时使用
     */
    @ApiModelProperty("主账户编号,二次开户时使用")
    private String mainAccountId;
}
