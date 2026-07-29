package cn.caijiajia.payment.service.creditcardrepay.bo.common;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2019-01-15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserRegisterOutput extends UserBaseOutput {

    /**
     * 支付渠道会员号
     */
    private String channelUserId;
}
