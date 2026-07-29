package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 发送vcode短信枚举
 *
 * @author 黄士民
 * @date 2025/1/26 15:41
 */
@Getter
@AllArgsConstructor
public enum VcodeTemplateEnum {

    /**
     * 注册
     */
    REGISTER(10),
    RESET_LOGIN_PWD(11),
    MODIFY_PAY_PWD(12),
    BIND_DEBIT(13),
    LEND(14),
    REPAYMENT(15),
    COMMON(4),
    CASH_LEND(25),
    CREDIT_TRANSACTION_LEND(21),
    STAGE_STORE_LEND(24),
    PROCESS_MONITOR(25);

    private Integer templateId;
}
