package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 鉴权方式
 *
 * @author wuxiaoxing
 * @date 2024/7/4 17:49
 */
@Getter
@AllArgsConstructor
public enum HtjrVerifyType {
    FACE_CHECK("活体"),
    ID_CARD_OCR("身份证OCR"),
    PWD("OPPO支付密码验证"),
    SMS("合作方验短"),
    BASICINFO_FILL("基础信息填写"),
    AGREEMENT("征信授权"),
    AGREEMENT_COMMON("通用征信授权"),
    SMS_BANK_CARD("二次绑卡验短"),
    PASS("直接发起借款、还款"),
    REFUSE("不允许借款、还款"),
    VERIFY("鉴权后后可借款、还款"),
    ;
    private String desc;
}
