package cn.caijiajia.payment.common.configuration.entity.merchpay;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-04-26
 */
@Data
public class InnerConfigComponent {

    /**
     * 数禾用于提现账号
     */
    private String withdrawSourceAccountNo;

    /**
     * 提现账号「测试环境账户充值源也用此字段」
     */
    private String withdrawTargetAccountNo;
}
