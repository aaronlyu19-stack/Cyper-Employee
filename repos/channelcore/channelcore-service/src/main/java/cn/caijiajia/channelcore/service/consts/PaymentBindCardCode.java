package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * payment 绑卡接口响应码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/9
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
    BIND_CARD_TRY_BOUND(108030006),
    /**
     * 绑卡异常-系统异常
     */
    BIND_CARD_SYSTEM_ERROR(108030003)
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

    /**
     * payment绑卡系统异常
     * @param hbCode 接口返回码
     * @return true:系统异常
     */
    public static boolean paymentBindCardSystemError(Integer hbCode) {
        return BIND_CARD_SYSTEM_ERROR.getHbCode().equals(hbCode);
    }
}
