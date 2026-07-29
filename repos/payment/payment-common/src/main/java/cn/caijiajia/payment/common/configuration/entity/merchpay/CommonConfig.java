package cn.caijiajia.payment.common.configuration.entity.merchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-04-26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonConfig {

    /**
     * 收款账号
     */
    private String merchPayTargetAccountNo;

    /**
     * 收款账户名
     */
    private String merchPayTargetAccountName;

    /**
     * 收款账号银行代码「通联」
     */
    private String merchPayTargetAccountBankCode;

    /**
     * 收款账号支付行号，可为空「通联」
     */
    private String merchPayTargetAccountUnionBank;

    /**
     * 数禾用于提现账号
     */
    private String withdrawSourceAccountNo;

    /**
     * 提现账号「测试环境账户充值源也用此字段」
     */
    private String withdrawTargetAccountNo;

    /**
     * 用途
     */
    private String purpose;
}
