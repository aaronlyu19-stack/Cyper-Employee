package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.AccountRole;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.req.paging.BasePagingReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 查询账户列表请求
 *
 * @author: wuqingwu
 * @create: 2025/04/29 14:53
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "查询账户列表请求")
public class QueryAccountListReq extends BasePagingReq {

    /**
     * 账户主体
     */
    @ApiModelProperty("账户主体")
    private String accountSubject;

    /**
     * 账户名称
     */
    @ApiModelProperty("账户名称")
    private String accountName;

    /**
     * 账户角色
     */
    @ApiModelProperty("账户角色")
    private AccountRole accountRole;

    /**
     * 账户状态
     */
    @ApiModelProperty("账户状态")
    @NotEmpty(message = "账户状态不能为空")
    private List<AccountStatus> accountStatusList;

    /**
     * 账户启禁用标识
     */
    @ApiModelProperty("账户启禁用标识")
    private String accountEnabled;
}
