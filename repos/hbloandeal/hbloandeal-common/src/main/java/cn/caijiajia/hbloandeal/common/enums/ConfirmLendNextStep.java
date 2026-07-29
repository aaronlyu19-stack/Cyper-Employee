package cn.caijiajia.hbloandeal.common.enums;

import lombok.Getter;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: 借款第四步动作
 * @date:2020/2/26
 **/
public enum ConfirmLendNextStep {
    FACE("人脸"),
    FACE_PASSWORD("人脸和交易密码"),
    TRADE_PASSWORD("交易密码"),
    FAST_TRADE("快捷交易"),
    CONFIRM_TOOLTIP("弹窗提示"),
    CONFIRM_RESULT("借款结果页"),
    SUBMIT_CONFIRM("借款确认提交"),
    LIGHT_CONFIRM_TOOLTIP("轻资产流程弹窗提示"),
    LEND_V2_OLD_LOGIC("借款2.0逻辑"),
    VCODE("动码"),
    ASY_CARD_RESULT("异步绑卡查询"),
    SUBMIT_CONFIRM_TOAST_TOOLTIP("借款确认提交toast"),
    ;

    @Getter
    private String caption;

    ConfirmLendNextStep(String caption) {
        this.caption = caption;
    }
}
