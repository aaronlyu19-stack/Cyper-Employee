package cn.caijiajia.payment.bo.baifubao;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PayResultEnum {

    PAY_SUCCESS(1, "支付成功"),
    PAY_WAIT(2, "等待支付"),
    PAY_FAILED(5, "支付失败"),
    REFUND_SUCCESS(3, "退款成功");


    private int code;
    private String desc;

    public static TransResultStatus getTransStatusByCode(int code) {
        if (PAY_SUCCESS.code == code) {
            return TransResultStatus.SUCCESS;
        }
        if (PAY_FAILED.code == code) {
            return TransResultStatus.FAILED;
        }
        return TransResultStatus.UNKNOWN;
    }
}
