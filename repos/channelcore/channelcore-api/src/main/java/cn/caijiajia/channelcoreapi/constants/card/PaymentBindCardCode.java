package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author 黄士民
 * @date 2025/1/22 21:30
 */
@Getter
@AllArgsConstructor
public enum PaymentBindCardCode {

    /**
     * 银行卡绑定申请成功
     */
    BIND_CARD_TRY_SUCCESS(108000000),
    /**
     * 银行卡绑定申请失败-该卡已绑定，不需要再次发送验证码进行验证
     */
    BIND_CARD_TRY_BOUND(108030006)

    ;

    /**
     * 接口返回码
     */
    private final Integer hbCode;

    /**
     * payment绑卡成功
     * @param hbCode
     * @return
     */
    public static boolean paymentBindCardSuccess(Integer hbCode) {
        return BIND_CARD_TRY_SUCCESS.getHbCode().equals(hbCode) || BIND_CARD_TRY_BOUND.getHbCode().equals(hbCode);
    }
}
