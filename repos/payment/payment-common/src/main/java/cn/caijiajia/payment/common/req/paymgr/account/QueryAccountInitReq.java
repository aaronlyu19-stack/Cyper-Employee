package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.AccountStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 账户列表页初始化信息
 *
 * @author: wuqingwu
 * @create: 2025/05/16 14:10
 */

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryAccountInitReq {

    /**
     * 开户主体
     */
    @ApiModelProperty("开户主体")
    private String accountSubject;

    /**
     * 渠道账户号
     */
    @ApiModelProperty("渠道账户号")
    private String channelAccountNo;

    /**
     * 账户状态
     */
    @ApiModelProperty("账户状态")
    @NotEmpty(message = "账户状态不能为空")
    private List<AccountStatus> accountStatusList;
}
