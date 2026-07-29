package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import lombok.*;

/**
 * 开户流程上下文
 *
 * @author: wuqingwu
 * @create: 2025/05/13 13:49
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OpenAccountContext {

    private String bizSerial;
    private String accountId;
    private AccountDetailDo accountDetailDo;

    /**
     * 商户号
     */
    private String merchantId;

    /**
     * 开户渠道
     */
    protected ThirdPartyChannel thirdPartyChannel;
}
