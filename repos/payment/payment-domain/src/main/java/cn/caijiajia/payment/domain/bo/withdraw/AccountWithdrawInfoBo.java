package cn.caijiajia.payment.domain.bo.withdraw;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.AccountRole;
import lombok.*;

import java.util.Date;

/**
 * 账户提现
 *
 * @author: wuqingwu
 * @create: 2025/05/22 14:26
 */

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountWithdrawInfoBo {

    /**
     * 上游传过来交易流水号
     */
    private String bizSerial;
    /**
     * 提现账户号，在payment_trans表中存uid字段
     */
    private String accountId;
    /**
     * 提现账户名称，在payment_trans表中存name字段
     */
    private String accountName;
    /**
     * 渠道账户号
     */
    private String channelAccountNo;

    /**
     * 渠道会员号
     */
    private String channelMemberNo;
    /**
     * 收款卡号
     */
    private String cardNo;
    /**
     * 收款卡号账户名称
     */
    private String cardName;

    /**
     * 开户行名称
     */
    private String bankName;

    /**
     * 开户行行号
     */
    private String bankBranchCode;
    /**
     * 交易金额
     */
    private Integer amount;
    /**
     * 上游传过来的交易渠道
     */
    private String transactionChannelSource;
}
