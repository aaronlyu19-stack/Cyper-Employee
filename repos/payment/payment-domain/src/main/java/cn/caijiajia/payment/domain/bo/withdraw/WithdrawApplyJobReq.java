package cn.caijiajia.payment.domain.bo.withdraw;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.AccountRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 提现申请
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WithdrawApplyJobReq {

    /**
     * 支付渠道
     */
    @NotNull(message = "payChannel 不能为空")
    private PayChannelEnum payChannel;

    /**
     * 交易日
     */
    private Date transDate;

    /**
     * 需要提现的账户类型
     */
    private List<AccountRole> accountRoles;

}
